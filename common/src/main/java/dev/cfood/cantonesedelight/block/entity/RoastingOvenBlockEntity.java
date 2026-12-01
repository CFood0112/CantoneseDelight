package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.block.RoastingOvenBlock;
import dev.cfood.cantonesedelight.menu.RoastingOvenMenu;
import dev.cfood.cantonesedelight.recipe.*;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Three independent single-item lanes, one shared fire, deliberately no sided automation. */
public final class RoastingOvenBlockEntity extends BlockEntity implements WorldlyContainer,MenuProvider {
    private final NonNullList<ItemStack> items=NonNullList.withSize(7,ItemStack.EMPTY);
    private final int[] progress=new int[3],duration=new int[3];
    private int burnTime,totalBurnTime;
    // Container packets carry signed shorts. Split full-width counters into unsigned halves.
    public final ContainerData data=new ContainerData(){
        public int getCount(){return 16;}
        public int get(int index){int n=index/2;int value=n<3?progress[n]:n<6?duration[n-3]:n==6?burnTime:totalBurnTime;return (value>>>(index%2*16))&65535;}
        public void set(int index,int value){}
    };
    public RoastingOvenBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.ROASTING_OVEN.get(),pos,state);}
    public int progress(int lane){return progress[lane];}
    public int duration(int lane){return duration[lane];}
    public int burnTime(){return burnTime;}
    public int totalBurnTime(){return totalBurnTime;}
    public static RoastingRecipe recipe(Level level,ItemStack stack){
        if(level==null||stack.isEmpty())return null;
        var matches=level.getRecipeManager().getAllRecipesFor(ModRecipes.ROASTING.get()).stream().filter(h->h.value().matches(new SingleRecipeInput(stack),level)).limit(2).toList();
        return matches.size()==1?matches.getFirst().value():null;
    }
    private RoastingRecipe eligible(int lane){return items.get(lane).getCount()==1&&items.get(lane+3).isEmpty()?recipe(level,items.get(lane)):null;}
    private boolean ignite(){
        var fuel=items.get(6);int ticks=RoastingFuel.duration(fuel);if(ticks==0)return false;
        var leftover=RoastingFuel.remainder(fuel);
        // A stackable custom fuel must not lose a container when the single fuel slot cannot hold it.
        if(fuel.getCount()>1&&!leftover.isEmpty())return false;
        fuel.shrink(1);if(fuel.isEmpty())items.set(6,leftover);
        burnTime=totalBurnTime=ticks;return true;
    }
    public static void tick(Level level,BlockPos pos,BlockState state,RoastingOvenBlockEntity oven){
        if(level.isClientSide)return;
        if(!RoastingOvenBlock.ensureStructure(level,pos,state)){
            if(state.getValue(RoastingOvenBlock.LIT))level.setBlock(pos,state.setValue(RoastingOvenBlock.LIT,false),3);
            return;
        }
        var recipes=new RoastingRecipe[3];boolean work=false;
        for(int i=0;i<3;i++){
            recipes[i]=oven.eligible(i);work|=recipes[i]!=null;
            if(oven.items.get(i).isEmpty()){oven.progress[i]=oven.duration[i]=0;}
            else if(recipes[i]!=null){
                if(oven.duration[i]!=0&&oven.duration[i]!=recipes[i].cookingTime())oven.progress[i]=0;
                oven.duration[i]=recipes[i].cookingTime();
            }
        }
        boolean advanced=work&&(oven.burnTime>0||oven.ignite());
        if(advanced){
            oven.burnTime--;
            for(int i=0;i<3;i++)if(recipes[i]!=null&&++oven.progress[i]>=oven.duration[i]){
                oven.items.set(i,ItemStack.EMPTY);oven.items.set(i+3,recipes[i].result().copy());oven.progress[i]=oven.duration[i]=0;
            }
            oven.setChanged();
        }
        boolean lit=advanced&&oven.burnTime>0&&(oven.eligible(0)!=null||oven.eligible(1)!=null||oven.eligible(2)!=null);
        if(state.getValue(RoastingOvenBlock.LIT)!=lit)level.setBlock(pos,state.setValue(RoastingOvenBlock.LIT,lit),3);
    }
    @Override public int getContainerSize(){return 7;}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    private void reset(int slot){if(slot<3){progress[slot]=duration[slot]=0;}setChanged();}
    @Override public ItemStack removeItem(int slot,int count){var removed=ContainerHelper.removeItem(items,slot,count);if(!removed.isEmpty())reset(slot);return removed;}
    @Override public ItemStack removeItemNoUpdate(int slot){var removed=ContainerHelper.takeItem(items,slot);if(!removed.isEmpty())reset(slot);return removed;}
    @Override public void setItem(int slot,ItemStack stack){
        if(!stack.isEmpty()){
            if(slot<6&&stack.getCount()>1)return;
            if(slot>=3&&slot<6&&(!ItemStack.isSameItemSameComponents(stack,items.get(slot))||stack.getCount()>items.get(slot).getCount()))return;
            if((slot<3||slot==6)&&!canPlaceItem(slot,stack))return;
        }
        if(items.get(slot)!=stack)reset(slot);
        items.set(slot,stack);setChanged();
    }
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return slot<3?recipe(level,stack)!=null:slot==6&&RoastingFuel.duration(stack)>0;}
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player);}
    @Override public void clearContent(){items.clear();java.util.Arrays.fill(progress,0);java.util.Arrays.fill(duration,0);setChanged();}
    @Override public int[] getSlotsForFace(Direction face){return new int[0];}
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction face){return false;}
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction face){return false;}
    public void dropContents(){Containers.dropContents(level,worldPosition,items);clearContent();burnTime=totalBurnTime=0;}
    @Override public Component getDisplayName(){return Component.translatable("block.cantonesedelight.roasting_oven");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return new RoastingOvenMenu(id,inventory,this,data);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);
        tag.putIntArray("Progress",progress);tag.putIntArray("Duration",duration);tag.putInt("BurnTime",burnTime);tag.putInt("TotalBurnTime",totalBurnTime);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);
        int[] p=tag.getIntArray("Progress"),d=tag.getIntArray("Duration");
        for(int i=0;i<3;i++){duration[i]=d.length>i?Math.max(0,d[i]):0;progress[i]=p.length>i?Math.clamp(p[i],0,duration[i]):0;}
        burnTime=Math.max(0,tag.getInt("BurnTime"));totalBurnTime=Math.max(burnTime,tag.getInt("TotalBurnTime"));
    }
}
