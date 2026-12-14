package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.world.CookeryCompletion;
import dev.cfood.cantonesedelight.block.FermentationCrockBlock;
import dev.cfood.cantonesedelight.block.FermentationCrockBlock.Stage;
import dev.cfood.cantonesedelight.recipe.FermentingRecipe;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

public final class FermentationCrockBlockEntity extends KitchenBlockEntity {
    private static final TagKey<Item> COOKING_INGREDIENTS=TagKey.create(Registries.ITEM,ResourceLocation.parse("cantonesedelight:cooking_ingredients"));
    private final List<ItemStack> inputs=new ArrayList<>();
    private int water,remaining,duration;
    public int duration(){return duration;}
    private ItemStack result=ItemStack.EMPTY;
    private boolean repairState,verifyLoadedRecipe;
    private Stage stage=Stage.OPEN;
    public FermentationCrockBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.CROCK.get(),pos,state);}
    public int remainingTicks(){return remaining;}
    public int waterCharge(){return water;}
    public Stage stage(){return stage;}
    public List<ItemStack> ingredients(){return inputs.stream().map(ItemStack::copy).toList();}
    public ItemStack pendingResult(){return result.copy();}
    private List<FermentingRecipe> recipes(){return level.getRecipeManager().getAllRecipesFor(ModRecipes.FERMENTING.get()).stream().map(h->h.value()).toList();}
    public void interact(Player player,InteractionHand hand){
        if(level==null||level.isClientSide||player.isSpectator()||isRemoved()||hand!=InteractionHand.MAIN_HAND)return;
        ItemStack held=player.getItemInHand(hand);
        if(stage==Stage.READY){
            if(result.is(ModItems.SOY_SAUCE.get())) {
                if(!held.is(Items.GLASS_BOTTLE)){message(player,"bottle");return;}
                held.shrink(1);give(player,result.copyWithCount(1));result.shrink(1);
            } else if(held.isEmpty()) {
                int count=Math.min(4,result.getCount());give(player,result.copyWithCount(count));result.shrink(count);
            } else return;
            CookeryCompletion.award(player, "first_ferment");
            if(result.isEmpty()){
                result=ItemStack.EMPTY;duration=0;stage=Stage.OPEN;
                if (level instanceof net.minecraft.server.level.ServerLevel server)
                    server.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,worldPosition.getX()+.5,
                        worldPosition.getY()+.83,worldPosition.getZ()+.5,2,.075,.01,.075,.005);
            }
            changed();return;
        }
        if(stage==Stage.SEALED){
            if(held.isEmpty() && player.isShiftKeyDown()) {
                // Water is retained as a resource; its empty container was returned on insertion.
                stage=Stage.OPEN;duration=remaining=0;result=ItemStack.EMPTY;
                var returned=new ArrayList<>(inputs);inputs.clear();returned.forEach(s->give(player,s));changed();
            } else message(player,"sneak_cancel");
            return;
        }
        if(held.isEmpty()) {
            if(player.isShiftKeyDown()) {
                if(!inputs.isEmpty()){give(player,inputs.removeLast());changed();}
            } else {
                var matches=recipes().stream().filter(r->r.complete(inputs,water)).toList();
                if(matches.size()!=1){
                    if(!inputs.isEmpty())message(player,"cannot_seal");
                    return;
                }
                var recipe=matches.getFirst();result=recipe.result().copy();remaining=duration=recipe.time();stage=Stage.SEALED;changed();
            }
            return;
        }
        // A water charge can be recovered into a supplied empty bottle before sealing.
        if(held.is(Items.GLASS_BOTTLE)&&water>0){held.shrink(1);water--;give(player,PotionContents.createItemStack(Items.POTION,Potions.WATER));changed();return;}
        boolean waterBottle=held.is(Items.POTION)&&held.getOrDefault(DataComponents.POTION_CONTENTS,PotionContents.EMPTY).is(Potions.WATER);
        if(waterBottle||held.is(Items.WATER_BUCKET)) {
            if(water!=0)return;
            Item remainder=waterBottle?Items.GLASS_BOTTLE:Items.BUCKET;
            held.shrink(1);water=1;give(player,new ItemStack(remainder));changed();return;
        }
        // Preparation is classified broadly, independently of any fermentation recipe.
        if(!held.has(DataComponents.FOOD)&&!held.is(COOKING_INGREDIENTS))return;
        if(inputs.size()>=8)return; // Admission only: never truncate legacy saved inputs.
        inputs.add(held.split(1));changed();
    }
    private void message(Player player,String key){player.displayClientMessage(Component.translatable("message.cantonesedelight.crock."+key),true);}
    private void give(Player player,ItemStack stack){if(!player.getInventory().add(stack))player.drop(stack,false);}
    private void changed(){
        setChanged();
        if(level!=null&&getBlockState().getValue(FermentationCrockBlock.STAGE)!=stage)
            level.setBlock(worldPosition,getBlockState().setValue(FermentationCrockBlock.STAGE,stage),3);
    }
    public static void tick(Level level,BlockPos pos,BlockState state,FermentationCrockBlockEntity crock){
        if(level.isClientSide)return;
        if(crock.verifyLoadedRecipe){
            crock.verifyLoadedRecipe=false;
            boolean proven=crock.stage==Stage.SEALED&&crock.recipes().stream().anyMatch(r->r.complete(crock.inputs,crock.water)
                &&r.time()>=crock.remaining&&ItemStack.matches(r.result(),crock.result));
            if(crock.stage==Stage.SEALED&&!proven){crock.stage=Stage.OPEN;crock.remaining=0;crock.result=ItemStack.EMPTY;}
            crock.changed();
        }
        if(crock.repairState){crock.repairState=false;crock.changed();}
        if(crock.stage!=Stage.SEALED)return;
        // Older sealed batches only saved the remaining time. Never change their deadline.
        if (crock.duration < crock.remaining) {
            crock.duration = crock.recipes().stream()
                .filter(r -> r.complete(crock.inputs,crock.water) && r.time() >= crock.remaining
                    && ItemStack.matches(r.result(),crock.result))
                .mapToInt(r -> r.time()).findFirst().orElse(crock.remaining);
        }
        // Only the normal server BE ticker calls this; never consult game/day/wall time.
        if(crock.remaining>0)crock.remaining--;
        if(crock.remaining==0){crock.inputs.clear();crock.water=0;crock.stage=Stage.READY;crock.changed();}
        else crock.setChanged();
    }
    public void dropContents(){
        if(stage==Stage.READY&&result.is(ModItems.SOY_SAUCE.get()))return; // Unbottled liquid has no free glass containers.
        if(stage==Stage.READY)Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,result);
        else for(var input:inputs)Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,input);
        inputs.clear();result=ItemStack.EMPTY;
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);
        var list=new ListTag();for(var input:inputs)list.add(input.save(lookup));tag.put("Inputs",list);if(!verifyLoadedRecipe&&stage==Stage.SEALED)tag.put("SealedInputs",list.copy());
        tag.putInt("Water",water);tag.putInt("RemainingTicks",remaining);tag.putInt("Duration",duration);tag.putString("Stage",stage.getSerializedName());
        if(!result.isEmpty())tag.put("Result",result.save(lookup));
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);inputs.clear();
        for(var entry:tag.getList("Inputs",Tag.TAG_COMPOUND))ItemStack.parse(lookup,entry).ifPresent(inputs::add);
        water=Math.clamp(tag.getInt("Water"),0,1);remaining=Math.max(0,tag.getInt("RemainingTicks"));duration=tag.getInt("Duration");
        try{stage=Stage.valueOf(tag.getString("Stage").toUpperCase(Locale.ROOT));}catch(IllegalArgumentException e){stage=Stage.OPEN;}
        result=tag.contains("Result",Tag.TAG_COMPOUND)?ItemStack.parseOptional(lookup,tag.getCompound("Result")):ItemStack.EMPTY;
        repairState=stage==Stage.SEALED&&(!tag.contains("RemainingTicks",Tag.TAG_INT)||remaining<=0||result.isEmpty()
            ||!tag.contains("Water",Tag.TAG_INT)||tag.getInt("Water")!=water||inputs.isEmpty()||inputs.size()>8
            ||inputs.stream().anyMatch(stack->stack.getCount()!=1)
            ||(tag.contains("SealedInputs")&&!Objects.equals(tag.get("Inputs"),tag.get("SealedInputs"))))
            ||stage==Stage.READY&&(result.isEmpty()||!inputs.isEmpty());
        verifyLoadedRecipe=stage==Stage.SEALED&&!repairState&&!tag.contains("SealedInputs");
        if(repairState){stage=Stage.OPEN;result=ItemStack.EMPTY;remaining=0;}
    }

    @Override public int comparatorOutput() {
        if (stage == Stage.READY) return 15;
        return stage == Stage.SEALED ? progressSignal(duration - remaining, duration) : 0;
    }
}
