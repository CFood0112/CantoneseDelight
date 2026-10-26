package dev.cfood.cantonesedelight.block.entity;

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
public final class ClayPotBlockEntity extends BlockEntity {
    public static final TagKey<Item> COOKING_INGREDIENTS=TagKey.create(Registries.ITEM,ResourceLocation.parse("cantonesedelight:cooking_ingredients"));
    private final List<ItemStack> inputs=new ArrayList<>(),remainders=new ArrayList<>();
    private Stage stage=Stage.IDLE;
    private int water,progress,duration,servings;
    private boolean crispy;
    private ResourceLocation recipeId;
    private ItemStack result=ItemStack.EMPTY;
    public ClayPotBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.CLAY_POT.get(),pos,state);}
    public Stage stage(){return stage;}
    public int water(){return water;}
    public int progress(){return progress;}
    public int duration(){return duration;}
    public int servings(){return servings;}
    public ResourceLocation recipeId(){return recipeId;}
    public List<ItemStack> ingredients(){return inputs.stream().map(ItemStack::copy).toList();}
    public static boolean accepts(ItemStack stack){return !stack.isEmpty()&&(stack.has(DataComponents.FOOD)||stack.is(COOKING_INGREDIENTS));}
    public boolean heated(){var below=worldPosition.below();if(level==null||!level.hasChunkAt(below))return false;var s=level.getBlockState(below);return SteamerBlockEntity.heatSource(s)&&(!s.hasProperty(BlockStateProperties.LIT)||s.getValue(BlockStateProperties.LIT));}
    public void interact(Player player,InteractionHand hand){
        if(level==null||level.isClientSide||isRemoved()||player.isSpectator()||hand!=InteractionHand.MAIN_HAND)return;
        var held=player.getItemInHand(hand);
        if(stage==Stage.READY||stage==Stage.CRISPY_RICE_READY){
            if(!held.isEmpty())return;
            if(stage==Stage.CRISPY_RICE_READY){give(player,new ItemStack(ModItems.CRISPY_RICE.get()));resetBatch();}
            else{give(player,result.copy());if(--servings==0){if(crispy){stage=Stage.CRISPY_RICE_READY;result=ItemStack.EMPTY;}else resetBatch();}}
            changed();return;
        }
        if(stage!=Stage.IDLE)return;
        if(held.isEmpty()){
            if(player.isShiftKeyDown()&&!inputs.isEmpty()){give(player,inputs.removeLast());changed();}
            return;
        }
        int charge=SteamerWater.charge(held);
        if(charge>0){
            if(water==3)return;
            boolean bucket=held.is(Items.WATER_BUCKET);water=bucket?3:water+1;held.shrink(1);give(player,new ItemStack(bucket?Items.BUCKET:Items.GLASS_BOTTLE));changed();sound(bucket?SoundEvents.BUCKET_EMPTY:SoundEvents.BOTTLE_EMPTY);return;
        }
        if(inputs.size()>=8||!accepts(held))return;
        inputs.add(held.split(1));changed();sound(SoundEvents.ITEM_PICKUP);
    }
    private void give(Player p,ItemStack stack){if(!p.getInventory().add(stack))p.drop(stack,false);}
    private void sound(SoundEvent sound){level.playSound(null,worldPosition,sound,SoundSource.BLOCKS,.45F,1F);}
    private RecipeInput input(){return new RecipeInput(){public int size(){return inputs.size();}public ItemStack getItem(int i){return inputs.get(i);}};}
    private boolean start(){
        var matches=level.getRecipeManager().getAllRecipesFor(ModRecipes.CLAY_POT_COOKING.get()).stream().filter(h->h.value().matches(input(),level)).limit(2).toList();
        if(matches.size()!=1||water<matches.getFirst().value().water())return false;
        var holder=matches.getFirst();var r=holder.value();water-=r.water();recipeId=holder.id();progress=0;duration=r.cookingTime();result=r.result().copy();servings=r.servings();crispy=r.crispyRice();remainders.clear();for(var s:inputs){var remainder=SteamerWater.remainder(s);if(!remainder.isEmpty())remainders.add(remainder);}stage=Stage.COOKING;return true;
    }
    public static void tick(Level level,BlockPos pos,BlockState state,ClayPotBlockEntity pot){
        if(level.isClientSide)return;boolean heat=pot.heated();
        if(pot.stage==Stage.IDLE){if(!heat||!pot.start())return;}
        if(pot.stage!=Stage.COOKING&&pot.stage!=Stage.PAUSED)return;
        if(!heat){pot.stage=Stage.PAUSED;pot.changed();return;}
        pot.stage=Stage.COOKING;
        if(++pot.progress>=pot.duration){
            // State and remainder queue are cleared before emitting, so reload cannot run completion twice.
            var returns=new ArrayList<>(pot.remainders);pot.remainders.clear();pot.inputs.clear();pot.stage=Stage.READY;pot.changed();returns.forEach(pot::drop);
        }else pot.changed();
    }
    private void changed(){setChanged();if(level!=null&&!level.isClientSide&&getBlockState().getValue(ClayPotBlock.STAGE)!=stage)level.setBlock(worldPosition,getBlockState().setValue(ClayPotBlock.STAGE,stage),3);}
    private void resetBatch(){inputs.clear();remainders.clear();stage=Stage.IDLE;result=ItemStack.EMPTY;recipeId=null;progress=duration=servings=0;crispy=false;}
    private void drop(ItemStack stack){
        if(stack.isEmpty())return;
        BlockPos target=worldPosition;
        // Keep returns outside the hot column without loading neighboring chunks.
        for(var direction:Direction.Plane.HORIZONTAL){var p=worldPosition.relative(direction);if(level.hasChunkAt(p)&&level.isEmptyBlock(p)&&level.getFluidState(p).isEmpty()&&!SteamerBlockEntity.heatSource(level.getBlockState(p.below()))){target=p;break;}}
        var e=new net.minecraft.world.entity.item.ItemEntity(level,target.getX()+.5,target.getY()+.8,target.getZ()+.5,stack.copy());e.setDeltaMovement(0,.05,0);e.setDefaultPickUpDelay();level.addFreshEntity(e);
    }
    public void dropContents(){
        if(stage==Stage.IDLE||stage==Stage.COOKING||stage==Stage.PAUSED)inputs.forEach(this::drop);
        else if(stage==Stage.READY){for(int i=0;i<servings;i++)drop(result);if(crispy)drop(new ItemStack(ModItems.CRISPY_RICE.get()));}
        else if(stage==Stage.CRISPY_RICE_READY)drop(new ItemStack(ModItems.CRISPY_RICE.get()));
        resetBatch();water=0;setChanged();
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);var in=new ListTag();inputs.forEach(s->in.add(s.save(lookup)));tag.put("Inputs",in);var re=new ListTag();remainders.forEach(s->re.add(s.save(lookup)));tag.put("Remainders",re);
        tag.putString("Stage",stage.getSerializedName());tag.putInt("Water",water);tag.putInt("Progress",progress);tag.putInt("Duration",duration);tag.putInt("Servings",servings);tag.putBoolean("Crispy",crispy);if(recipeId!=null)tag.putString("Recipe",recipeId.toString());if(!result.isEmpty())tag.put("Result",result.save(lookup));
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);inputs.clear();remainders.clear();for(var t:tag.getList("Inputs",Tag.TAG_COMPOUND))ItemStack.parse(lookup,t).ifPresent(inputs::add);for(var t:tag.getList("Remainders",Tag.TAG_COMPOUND))ItemStack.parse(lookup,t).ifPresent(remainders::add);
        try{stage=Stage.valueOf(tag.getString("Stage").toUpperCase(Locale.ROOT));}catch(IllegalArgumentException e){stage=Stage.IDLE;}water=Math.clamp(tag.getInt("Water"),0,3);duration=Math.max(0,tag.getInt("Duration"));progress=Math.clamp(tag.getInt("Progress"),0,duration);servings=Math.clamp(tag.getInt("Servings"),0,64);crispy=tag.getBoolean("Crispy");recipeId=ResourceLocation.tryParse(tag.getString("Recipe"));result=ItemStack.parseOptional(lookup,tag.getCompound("Result"));
    }
}
