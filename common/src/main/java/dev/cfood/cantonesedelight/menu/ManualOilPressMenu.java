package dev.cfood.cantonesedelight.menu;

import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import dev.cfood.cantonesedelight.registry.ModMenus;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;

public final class ManualOilPressMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;
    public ManualOilPressMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(4),new SimpleContainerData(3));}
    public ManualOilPressMenu(int id,Inventory inventory,Container container,ContainerData data){
        super(ModMenus.OIL_PRESS.get(),id);checkContainerSize(container,4);checkContainerDataCount(data,3);this.container=container;this.data=data;
        for(int i=0;i<4;i++){
            final int slot=i;
            addSlot(new Slot(container,i,new int[]{26,52,116,142}[i],35){
                @Override public boolean mayPlace(ItemStack stack){return !isProcessing()&&(slot==0?ManualOilPressBlockEntity.isOilSource(stack):slot==1&&stack.is(Items.GLASS_BOTTLE));}
                @Override public boolean mayPickup(Player player){return slot>=2||!isProcessing();}
            });
        }
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,col+row*9+9,8+col*18,84+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+col*18,142));
        addDataSlots(data);
    }
    public boolean isProcessing(){return data.get(2)!=0;}
    public boolean outputBlocked(){return isProcessing() && data.get(1)>0 && data.get(0)>=data.get(1);}
    public int progressPixels(){return data.get(1)>0?Math.clamp((long)data.get(0)*24/data.get(1),0,24):0;}
    @Override public boolean stillValid(Player player){return (!(container instanceof net.minecraft.world.level.block.entity.BlockEntity be)||player.level()==be.getLevel())&&container.stillValid(player);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        var slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        var stack=slot.getItem();var original=stack.copy();
        // Vanilla's merge pass can merge into an occupied slot before consulting mayPlace.
        if(index>=4&&isProcessing()&&(ManualOilPressBlockEntity.isOilSource(stack)||stack.is(Items.GLASS_BOTTLE)))return ItemStack.EMPTY;
        if(index<4){if(!moveItemStackTo(stack,4,40,true))return ItemStack.EMPTY;}
        else if(ManualOilPressBlockEntity.isOilSource(stack)){if(!moveItemStackTo(stack,0,1,false))return ItemStack.EMPTY;}
        else if(stack.is(Items.GLASS_BOTTLE)){if(!moveItemStackTo(stack,1,2,false))return ItemStack.EMPTY;}
        else if(index<31){if(!moveItemStackTo(stack,31,40,false))return ItemStack.EMPTY;}
        else if(!moveItemStackTo(stack,4,31,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        slot.onTake(player,stack);return original;
    }
}
