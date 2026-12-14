package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.world.CookbookStudy;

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
public final class RoastingOvenBlockEntity extends KitchenBlockEntity implements WorldlyContainer,MenuProvider {
    private final NonNullList<ItemStack> items=NonNullList.withSize(7,ItemStack.EMPTY);
    private final int[] progress=new int[3],duration=new int[3];
    private int burnTime,totalBurnTime;
    private final net.minecraft.resources.ResourceLocation[] laneRecipes=new net.minecraft.resources.ResourceLocation[3];
    private final ItemStack[] laneInputs={ItemStack.EMPTY,ItemStack.EMPTY,ItemStack.EMPTY};
    private final RoastingRecipe[] cachedRecipes=new RoastingRecipe[3];
    private final ItemStack[] checkedInputs={ItemStack.EMPTY,ItemStack.EMPTY,ItemStack.EMPTY};
    private Object generation;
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
    public ItemStack displayItem(int lane){
        if(lane<0||lane>=3)return ItemStack.EMPTY;
        return !items.get(lane).isEmpty()?items.get(lane):items.get(lane+3);
    }
    /** Read-only view for optional display integrations: finished output, or the recipe result for the current input. */
    public ItemStack displayResult(int lane){
        if(lane<0||lane>=3)return ItemStack.EMPTY;
        if(!items.get(lane+3).isEmpty())return items.get(lane+3).copy();
        var recipe=cachedRecipes[lane];
        if(recipe==null&&level!=null&&!items.get(lane).isEmpty()){
            var holder=match(level,items.get(lane));
            if(holder!=null)recipe=holder.value();
        }
        return recipe==null||items.get(lane).isEmpty()?ItemStack.EMPTY:recipe.result().copy();
    }
    private void sync(){
        if(level!=null&&!level.isClientSide)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);
    }
    private static net.minecraft.world.item.crafting.RecipeHolder<RoastingRecipe> match(Level level,ItemStack stack){
        if(level==null||stack.isEmpty())return null;
        var input=new SingleRecipeInput(stack);
        var matches=level.getRecipeManager().getAllRecipesFor(ModRecipes.ROASTING.get()).stream().filter(h->h.value().matches(input,level)).limit(2).toList();
        return matches.size()==1?matches.getFirst():null;
    }
    public static RoastingRecipe recipe(Level level,ItemStack stack){var match=match(level,stack);return match==null?null:match.value();}
    private RoastingRecipe resolve(int i){
        var stack=items.get(i);
        if(stack.getCount()!=1){if(duration[i]!=0||laneRecipes[i]!=null)reset(i);return null;}
        if(!ItemStack.matches(stack,checkedInputs[i])){
            var holder=match(level,stack);
            var id=holder==null?null:holder.id();int time=holder==null?0:holder.value().cookingTime();
            if(!java.util.Objects.equals(id,laneRecipes[i])||!ItemStack.matches(stack,laneInputs[i])||duration[i]!=time){
                progress[i]=0;duration[i]=time;laneRecipes[i]=id;laneInputs[i]=id==null?ItemStack.EMPTY:stack.copy();setChanged();
            }
            checkedInputs[i]=stack.copy();cachedRecipes[i]=holder==null?null:holder.value();
        }
        return items.get(i+3).isEmpty()?cachedRecipes[i]:null;
    }
    private boolean ignite(){
        var fuel=items.get(6);int ticks=RoastingFuel.duration(fuel);if(ticks==0)return false;
        var leftover=RoastingFuel.fuelRemainder(fuel);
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
        var nextGeneration=level.getRecipeManager().getRecipes();
        if(oven.generation!=nextGeneration){oven.generation=nextGeneration;java.util.Arrays.fill(oven.checkedInputs,ItemStack.EMPTY);}
        var recipes=new RoastingRecipe[3];boolean work=false;
        for(int i=0;i<3;i++){recipes[i]=oven.resolve(i);work|=recipes[i]!=null;}
        boolean advanced=work&&(oven.burnTime>0||oven.ignite());
        if(advanced){
            oven.burnTime--;
            boolean completed=false;
            for(int i=0;i<3;i++)if(recipes[i]!=null&&++oven.progress[i]>=oven.duration[i]){
                oven.items.set(i,ItemStack.EMPTY);oven.items.set(i+3,recipes[i].result().copy());
                CookbookStudy.finish(level, oven.cooks[i], oven.items.get(i+3));
                oven.reset(i);recipes[i]=null;completed=true;
            }
            oven.setChanged();
            if(completed)oven.sync();
        }
        boolean lit=advanced&&oven.burnTime>0&&(recipes[0]!=null||recipes[1]!=null||recipes[2]!=null);
        if(state.getValue(RoastingOvenBlock.LIT)!=lit)level.setBlock(pos,state.setValue(RoastingOvenBlock.LIT,lit),3);
    }
    @Override public int getContainerSize(){return 7;}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    private final java.util.UUID[] cooks = new java.util.UUID[3];
    public void placedBy(int slot, java.util.UUID player) {
        if (slot >= 0 && slot < 3 && !items.get(slot).isEmpty()) {
            cooks[slot] = player;
            setChanged();
        }
    }
    private void reset(int slot){if(slot<3){cooks[slot]=null;progress[slot]=duration[slot]=0;laneRecipes[slot]=null;laneInputs[slot]=checkedInputs[slot]=ItemStack.EMPTY;cachedRecipes[slot]=null;}setChanged();}
    @Override public ItemStack removeItem(int slot,int count){var removed=ContainerHelper.removeItem(items,slot,count);if(!removed.isEmpty()){reset(slot);if(slot<6)sync();}return removed;}
    @Override public ItemStack removeItemNoUpdate(int slot){var removed=ContainerHelper.takeItem(items,slot);if(!removed.isEmpty()){reset(slot);if(slot<6)sync();}return removed;}
    @Override public void setItem(int slot,ItemStack stack){
        if(!stack.isEmpty()){
            if(slot<6&&stack.getCount()>1)return;
            if(slot>=3&&slot<6&&(!ItemStack.isSameItemSameComponents(stack,items.get(slot))||stack.getCount()>items.get(slot).getCount()))return;
            if((slot<3||slot==6)&&!canPlaceItem(slot,stack))return;
        }
        if(items.get(slot)!=stack)reset(slot);
        items.set(slot,stack);setChanged();if(slot<6)sync();
    }
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return slot<3?recipe(level,stack)!=null:slot==6&&RoastingFuel.duration(stack)>0;}
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player);}
    @Override public void clearContent(){java.util.Arrays.fill(cooks,null);items.clear();java.util.Arrays.fill(progress,0);java.util.Arrays.fill(duration,0);setChanged();sync();}
    @Override public int[] getSlotsForFace(Direction face){return new int[0];}
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction face){return false;}
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction face){return false;}
    public void dropContents(){Containers.dropContents(level,worldPosition,items);clearContent();burnTime=totalBurnTime=0;}
    @Override public Component getDisplayName(){return Component.translatable("block.cantonesedelight.roasting_oven");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return new RoastingOvenMenu(id,inventory,this,data);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);
        for(int i=0;i<3;i++)if(cooks[i]!=null)tag.putUUID("Cook"+i,cooks[i]);
        ContainerHelper.saveAllItems(tag,items,lookup);
        for(int i=0;i<3;i++)if(laneRecipes[i]!=null){tag.putString("Recipe"+i,laneRecipes[i].toString());tag.put("Input"+i,laneInputs[i].save(lookup));}
        tag.putIntArray("Progress",progress);tag.putIntArray("Duration",duration);tag.putInt("BurnTime",burnTime);tag.putInt("TotalBurnTime",totalBurnTime);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);
        for(int i=0;i<3;i++)cooks[i]=tag.hasUUID("Cook"+i)?tag.getUUID("Cook"+i):null;
        items.clear();ContainerHelper.loadAllItems(tag,items,lookup);
        int[] p=tag.getIntArray("Progress"),d=tag.getIntArray("Duration");
        for(int i=0;i<3;i++){duration[i]=d.length>i?Math.max(0,d[i]):0;progress[i]=p.length>i?Math.clamp(p[i],0,duration[i]):0;}
        generation=null;
        for(int i=0;i<3;i++){
            laneRecipes[i]=tag.getString("Recipe"+i).isBlank()?null:net.minecraft.resources.ResourceLocation.tryParse(tag.getString("Recipe"+i));
            laneInputs[i]=ItemStack.parseOptional(lookup,tag.getCompound("Input"+i));
            if(laneRecipes[i]==null||laneInputs[i].getCount()!=1||!ItemStack.matches(laneInputs[i],items.get(i))
                ||i>=p.length||p[i]<0||p[i]>=duration[i]){progress[i]=duration[i]=0;laneRecipes[i]=null;laneInputs[i]=ItemStack.EMPTY;}
        }
        burnTime=Math.max(0,tag.getInt("BurnTime"));totalBurnTime=Math.max(burnTime,tag.getInt("TotalBurnTime"));
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){
        var tag=new CompoundTag();
        ContainerHelper.saveAllItems(tag,items,true,lookup);
        return tag;
    }
    @Override public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket(){
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override public int comparatorOutput() {
        int output = 0;
        for (int i = 3; i < 6; i++) if (!items.get(i).isEmpty()) output += 5;
        return output;
    }

    @Override protected boolean reportsAbove() {
        return true;
    }
}
