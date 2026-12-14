package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.world.CookeryCompletion;
import dev.cfood.cantonesedelight.world.CookbookStudy;

import dev.cfood.cantonesedelight.world.LoadedChunks;
import dev.cfood.cantonesedelight.block.ClayPotBlock;
import dev.cfood.cantonesedelight.block.ClayPotBlock.Stage;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.*;

/** Pure world interaction: deliberately not a Container or fluid/capability provider. */
public final class ClayPotBlockEntity extends KitchenBlockEntity {
    public static final TagKey<Item> COOKING_INGREDIENTS=TagKey.create(Registries.ITEM,ResourceLocation.parse("cantonesedelight:cooking_ingredients"));
    private final List<ItemStack> inputs=new ArrayList<>(),remainders=new ArrayList<>();
    private Stage stage=Stage.IDLE;
    private int water,progress,duration,servings;
    private boolean crispy,repairReadyState;
    private int batchTotal, alreadyServed;
    private boolean checkReadyOnLoad;

    // Loading can precede setLevel. Validate before the first tick, collection OR break.
    private void checkReadyLimit() {
        if (!checkReadyOnLoad || level == null || level.isClientSide) return;
        checkReadyOnLoad = false;
        int limit = batchTotal;
        if (recipeId != null) {
            var saved = level.getRecipeManager().byKey(recipeId);
            if (saved.isPresent() && saved.get().value() instanceof dev.cfood.cantonesedelight.recipe.ClayPotRecipe recipe
                    && ItemStack.isSameItemSameComponents(recipe.result(), result)) {
                limit = limit == 0 ? recipe.servings() : Math.min(limit, recipe.servings());
                crispy &= recipe.crispyRice();
            }
        }
        // Legacy batch with neither a snapshot nor a verifiable recipe: retain one physical result.
        if (limit == 0) {
            limit = 1;
            crispy = false;
            dev.cfood.cantonesedelight.CantoneseDelight.LOGGER.warn("Unverified clay pot batch at {}", worldPosition);
        }
        int remaining = Math.min(servings, Math.max(0, limit - alreadyServed));
        if (remaining != servings || result.getCount() != 1) {
            dev.cfood.cantonesedelight.CantoneseDelight.LOGGER.warn("Clamped clay pot servings at {} from {} to {}", worldPosition, servings, remaining);
        }
        servings = remaining;
        batchTotal = limit;
        alreadyServed = limit - remaining;
        if (remaining == 0) cancelUnverifiedServing();
        else result.setCount(1);
        changed();
    }
    private ResourceLocation recipeId;
    private java.util.UUID cook;
    private ItemStack result=ItemStack.EMPTY;
    public ClayPotBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.CLAY_POT.get(),pos,state);}
    public Stage stage(){return stage;}
    public int water(){return water;}
    public int progress(){return progress;}
    public int duration(){return duration;}
    public int servings(){return servings;}
    public ResourceLocation recipeId(){return recipeId;}
    public List<ItemStack> ingredients(){return inputs.stream().map(ItemStack::copy).toList();}
    /** Read-only views for optional display integrations; never expose live stacks. */
    public ItemStack displayResult(){return result.copy();}
    public boolean crispy(){return crispy;}
    public static boolean accepts(ItemStack stack){return !stack.isEmpty()&&(stack.has(DataComponents.FOOD)||stack.is(COOKING_INGREDIENTS));}
    public boolean heated(){var below=worldPosition.below();if(level==null||!LoadedChunks.contains(level,below))return false;var s=level.getBlockState(below);return SteamerBlockEntity.heatSource(s)&&(!s.hasProperty(BlockStateProperties.LIT)||s.getValue(BlockStateProperties.LIT));}
    public void interact(Player player,InteractionHand hand){
        if(level==null||level.isClientSide||isRemoved()||player.isSpectator()||hand!=InteractionHand.MAIN_HAND)return;
        checkReadyLimit();
        var held=player.getItemInHand(hand);
        if(stage==Stage.READY||stage==Stage.CRISPY_RICE_READY){
            if(!held.isEmpty())return;
            ItemStack serving;
            if(stage==Stage.CRISPY_RICE_READY){
                serving=new ItemStack(ModItems.CRISPY_RICE.get());resetBatch();
            }else{
                if(!validReady()){cancelUnverifiedServing();changed();return;}
                serving=result.copy();
                alreadyServed++;
                if(--servings==0){
                    if(crispy){stage=Stage.CRISPY_RICE_READY;result=ItemStack.EMPTY;}
                    else resetBatch();
                }
            }
            boolean crust = serving.is(ModItems.CRISPY_RICE.get());
            changed();give(player,serving);
            if (crust) CookeryCompletion.award(player, "crispy_rice_essence", "has_crispy_rice");
            else CookeryCompletion.award(player, "clay_pot_served");
            if (level instanceof net.minecraft.server.level.ServerLevel server)
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,worldPosition.getX()+.5,
                    worldPosition.getY()+.52,worldPosition.getZ()+.5,3,.09,.02,.09,.009);
            return;
        }
        if(stage!=Stage.IDLE){
            if(held.isEmpty()){
                if(stage==Stage.PAUSED)player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.cantonesedelight.clay_pot.no_heat"),true);
                else if(stage==Stage.COOKING)player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.cantonesedelight.clay_pot.cooking"),true);
            }
            return;
        }
        if(held.isEmpty()){
            if(player.isShiftKeyDown()&&!inputs.isEmpty()){give(player,inputs.removeLast());cook=null;changed();}
            else if(!inputs.isEmpty()&&!heated())player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.cantonesedelight.clay_pot.no_heat"),true);
            return;
        }
        int charge=SteamerWater.charge(held);
        if(charge>0){
            if(water==3)return;
            boolean bucket=held.is(Items.WATER_BUCKET);water=bucket?3:water+1;if(!inputs.isEmpty())cook=player.getUUID();held.shrink(1);give(player,new ItemStack(bucket?Items.BUCKET:Items.GLASS_BOTTLE));changed();sound(bucket?SoundEvents.BUCKET_EMPTY:SoundEvents.BOTTLE_EMPTY);return;
        }
        if(inputs.size()>=8||!accepts(held))return;
        inputs.add(held.split(1));cook=player.getUUID();changed();sound(SoundEvents.ITEM_PICKUP);
        if(!heated())player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.cantonesedelight.clay_pot.no_heat"),true);
    }
    private void give(Player p,ItemStack stack){if(!p.getInventory().add(stack))p.drop(stack,false);}
    private void sound(SoundEvent sound){level.playSound(null,worldPosition,sound,SoundSource.BLOCKS,.45F,1F);}
    private RecipeInput input(){return new RecipeInput(){public int size(){return inputs.size();}public ItemStack getItem(int i){return inputs.get(i);}};}
    private Object lastRecipes;
    private boolean triedInputs;
    private boolean verifyLoadedRecipe;

    private boolean matchesSavedBatch(){
        var holder=level.getRecipeManager().byKey(recipeId);
        if(holder.isEmpty()||!(holder.get().value() instanceof dev.cfood.cantonesedelight.recipe.ClayPotRecipe recipe))return false;
        return recipe.matches(input(),level)&&recipe.cookingTime()==duration&&recipe.servings()==servings
            &&recipe.crispyRice()==crispy&&ItemStack.matches(recipe.result(),result);
    }
    private void invalidateMatch(){triedInputs=false;lastRecipes=null;}
    private boolean start(){
        if(inputs.isEmpty())return false;
        var generation=level.getRecipeManager().getRecipes();
        if(triedInputs&&lastRecipes==generation)return false;
        triedInputs=true;lastRecipes=generation;
        var matches=level.getRecipeManager().getAllRecipesFor(ModRecipes.CLAY_POT_COOKING.get()).stream().filter(h->h.value().matches(input(),level)).limit(2).toList();
        if(matches.size()!=1||water<matches.getFirst().value().water())return false;
        var holder=matches.getFirst();var r=holder.value();water-=r.water();recipeId=holder.id();progress=0;duration=r.cookingTime();result=r.result().copy();servings=batchTotal=r.servings();alreadyServed=0;crispy=r.crispyRice();remainders.clear();for(var s:inputs){var remainder=SteamerWater.remainder(s);if(!remainder.isEmpty())remainders.add(remainder);}stage=Stage.COOKING;return true;
    }
    public static void tick(Level level,BlockPos pos,BlockState state,ClayPotBlockEntity pot){
        if(level.isClientSide)return;
        pot.checkReadyLimit();
        if(pot.verifyLoadedRecipe){
            pot.verifyLoadedRecipe=false;
            if(!pot.matchesSavedBatch()){pot.cancelUnverifiedServing();pot.changed();return;}
            pot.setChanged();
        }
        if(pot.repairReadyState){pot.repairReadyState=false;pot.changed();}
        if(pot.stage==Stage.IDLE&&pot.inputs.isEmpty())return;
        boolean heat=pot.heated();
        if(pot.stage==Stage.IDLE){if(!heat||!pot.start())return;}
        if(pot.stage!=Stage.COOKING&&pot.stage!=Stage.PAUSED)return;
        if(!heat){if(pot.stage!=Stage.PAUSED){pot.stage=Stage.PAUSED;pot.changed();}return;}
        if (state.getValue(ClayPotBlock.STAGE) != Stage.COOKING) {
            pot.stage=Stage.COOKING;
            pot.changed();
        }
        if(++pot.progress>=pot.duration){
            // State and remainder queue are cleared before emitting, so reload cannot run completion twice.
            var returns=new ArrayList<>(pot.remainders);pot.remainders.clear();pot.inputs.clear();pot.stage=Stage.READY;pot.changed();
            CookbookStudy.finish(level, pot.cook, pot.result);
            pot.cook=null;returns.forEach(pot::drop);
        }else pot.setChanged();
    }
    private void changed(){invalidateMatch();setChanged();if(level!=null&&!level.isClientSide&&getBlockState().getValue(ClayPotBlock.STAGE)!=stage)level.setBlock(worldPosition,getBlockState().setValue(ClayPotBlock.STAGE,stage),3);}
    private boolean validReady(){return servings>0&&!result.isEmpty()&&inputs.isEmpty();}
    private void cancelUnverifiedServing(){
        // Inputs are physical items. A contradictory result or remainder is only a prediction.
        cook=null;stage=Stage.IDLE;remainders.clear();result=ItemStack.EMPTY;recipeId=null;progress=duration=servings=batchTotal=alreadyServed=0;checkReadyOnLoad=false;crispy=false;
    }
    private void resetBatch(){cook=null;inputs.clear();remainders.clear();stage=Stage.IDLE;result=ItemStack.EMPTY;recipeId=null;progress=duration=servings=batchTotal=alreadyServed=0;checkReadyOnLoad=false;crispy=false;}
    private void drop(ItemStack stack){
        if(stack.isEmpty())return;
        BlockPos target=worldPosition;
        // Keep returns outside the hot column without loading neighboring chunks.
        for(var direction:Direction.Plane.HORIZONTAL){var p=worldPosition.relative(direction);if(LoadedChunks.contains(level,p)&&level.isEmptyBlock(p)&&level.getFluidState(p).isEmpty()&&!SteamerBlockEntity.heatSource(level.getBlockState(p.below()))){target=p;break;}}
        var e=new net.minecraft.world.entity.item.ItemEntity(level,target.getX()+.5,target.getY()+.8,target.getZ()+.5,stack.copy());e.setDeltaMovement(0,.05,0);e.setDefaultPickUpDelay();level.addFreshEntity(e);
    }
    public void dropContents(){
        checkReadyLimit();
        if(stage==Stage.READY&&!validReady())cancelUnverifiedServing();
        if(stage==Stage.IDLE||stage==Stage.COOKING||stage==Stage.PAUSED)inputs.forEach(this::drop);
        else if(stage==Stage.READY){for(int i=0;i<servings;i++)drop(result);if(crispy)drop(new ItemStack(ModItems.CRISPY_RICE.get()));}
        else if(stage==Stage.CRISPY_RICE_READY)drop(new ItemStack(ModItems.CRISPY_RICE.get()));
        resetBatch();water=0;setChanged();
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);
        if(cook!=null)tag.putUUID("Cook",cook);
        var in=new ListTag();inputs.forEach(s->in.add(s.save(lookup)));tag.put("Inputs",in);if(!verifyLoadedRecipe&&(stage==Stage.COOKING||stage==Stage.PAUSED))tag.put("LockedInputs",in.copy());var re=new ListTag();remainders.forEach(s->re.add(s.save(lookup)));tag.put("Remainders",re);
        if (batchTotal > 0) {
            tag.putInt("BatchTotal", batchTotal);
            tag.putInt("AlreadyServed", alreadyServed);
        }
        tag.putString("Stage",stage.getSerializedName());tag.putInt("Water",water);tag.putInt("Progress",progress);tag.putInt("Duration",duration);tag.putInt("Servings",servings);tag.putBoolean("Crispy",crispy);if(recipeId!=null)tag.putString("Recipe",recipeId.toString());if(!result.isEmpty())tag.put("Result",result.save(lookup));
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);
        cook=tag.hasUUID("Cook")?tag.getUUID("Cook"):null;
        inputs.clear();remainders.clear();for(var t:tag.getList("Inputs",Tag.TAG_COMPOUND))ItemStack.parse(lookup,t).ifPresent(inputs::add);for(var t:tag.getList("Remainders",Tag.TAG_COMPOUND))ItemStack.parse(lookup,t).ifPresent(remainders::add);
        try{stage=Stage.valueOf(tag.getString("Stage").toUpperCase(Locale.ROOT));}catch(IllegalArgumentException e){stage=Stage.IDLE;}water=Math.clamp(tag.getInt("Water"),0,3);duration=Math.max(0,tag.getInt("Duration"));progress=Math.clamp(tag.getInt("Progress"),0,duration);servings=Math.clamp(tag.getInt("Servings"),0,64);crispy=tag.getBoolean("Crispy");recipeId=ResourceLocation.tryParse(tag.getString("Recipe"));result=ItemStack.parseOptional(lookup,tag.getCompound("Result"));
        invalidateMatch();
        boolean active=stage==Stage.COOKING||stage==Stage.PAUSED;
        batchTotal = tag.contains("BatchTotal",Tag.TAG_INT) ? tag.getInt("BatchTotal") : 0;
        if (batchTotal < 1 || batchTotal > 64) batchTotal = 0;
        alreadyServed = tag.contains("AlreadyServed",Tag.TAG_INT) ? Math.clamp(tag.getInt("AlreadyServed"),0,64) : 0;
        if (stage == Stage.READY && !tag.contains("Servings",Tag.TAG_INT)) servings = 0;
        checkReadyOnLoad = stage == Stage.READY;
        var expected=inputs.stream().map(SteamerWater::remainder).filter(stack->!stack.isEmpty()).toList();
        boolean valid=tag.contains("Duration",Tag.TAG_INT)&&tag.contains("Progress",Tag.TAG_INT)
            &&tag.getInt("Progress")>=0&&tag.getInt("Progress")<duration
            &&tag.contains("Servings",Tag.TAG_INT)&&tag.getInt("Servings")==servings&&servings>0&&result.getCount()==1
            &&!tag.getString("Recipe").isBlank()&&recipeId!=null&&!inputs.isEmpty()&&inputs.size()<=8
            &&inputs.stream().allMatch(stack->stack.getCount()==1)&&tag.contains("Remainders",Tag.TAG_LIST)
            &&expected.size()==remainders.size();
        for(int i=0;valid&&i<expected.size();i++)valid=ItemStack.matches(expected.get(i),remainders.get(i));
        if (active && batchTotal > 0) valid &= servings == batchTotal && alreadyServed == 0;
        if(tag.contains("LockedInputs"))valid&=Objects.equals(tag.get("Inputs"),tag.get("LockedInputs"));
        repairReadyState=(active&&!valid)||(stage==Stage.READY&&!validReady())
            ||(stage==Stage.CRISPY_RICE_READY&&(!inputs.isEmpty()||!crispy||servings!=0||!result.isEmpty()));
        verifyLoadedRecipe=active&&valid&&(!tag.contains("LockedInputs")||batchTotal==0);
        if(repairReadyState)cancelUnverifiedServing();
    }

    @Override public int comparatorOutput() {
        return stage == Stage.READY ? Math.clamp(servings, 0, 15) : 0;
    }
}
