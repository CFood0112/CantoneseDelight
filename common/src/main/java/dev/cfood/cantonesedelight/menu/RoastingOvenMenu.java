package dev.cfood.cantonesedelight.menu;

import dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity;
import dev.cfood.cantonesedelight.recipe.RoastingFuel;
import dev.cfood.cantonesedelight.registry.ModMenus;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class RoastingOvenMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;
    private boolean clickActive,blankMoved;
    public RoastingOvenMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(7),new SimpleContainerData(16));}
    public RoastingOvenMenu(int id,Inventory inventory,Container container,ContainerData data){
        super(ModMenus.ROASTING_OVEN.get(),id);checkContainerSize(container,7);checkContainerDataCount(data,16);this.container=container;this.data=data;
        for(int i=0;i<6;i++){
            final int n=i;
            addSlot(new Slot(container,i,i<3?44:116,31+i%3*24){
                @Override public void set(ItemStack stack) {
                    super.set(stack);
                    if (n < 3 && !stack.isEmpty() && container instanceof RoastingOvenBlockEntity oven && getItem() == stack)
                        oven.placedBy(n, inventory.player.getUUID());
                }
                @Override public int getMaxStackSize(){return 1;}
                @Override public int getMaxStackSize(ItemStack stack){return 1;}
                @Override public boolean mayPlace(ItemStack stack){return n<3&&RoastingOvenBlockEntity.recipe(inventory.player.level(),stack)!=null;}
            });
        }
        addSlot(new Slot(container,6,8,79){@Override public boolean mayPlace(ItemStack stack){return RoastingFuel.duration(stack)>0;}});
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,col+row*9+9,8+18*col,124+18*row));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+18*col,182));
        addDataSlots(data);
    }
    public int counter(int index){return (data.get(index*2)&65535)|((data.get(index*2+1)&65535)<<16);}
    public int progress(int lane){return counter(lane);}
    public int duration(int lane){return counter(lane+3);}
    public int progressPixels(int lane){return duration(lane)>0?Math.clamp((long)progress(lane)*24/duration(lane),0,24):0;}
    public int fuelPixels(){return counter(7)>0?Math.clamp((long)counter(6)*14/counter(7),0,14):0;}
    @Override public boolean stillValid(Player player){return (!(container instanceof net.minecraft.world.level.block.entity.BlockEntity be)||player.level()==be.getLevel())&&container.stillValid(player);}
    @Override public void clicked(int slot,int button,ClickType type,Player player){
        // Vanilla repeats quickMoveStack while the original stack still matches. One physical click moves one blank.
        clickActive=true;blankMoved=false;
        try{super.clicked(slot,button,type,player);}finally{clickActive=false;blankMoved=false;}
    }
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        var slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        var stack=slot.getItem();var original=stack.copy();
        if(index<7){if(!moveItemStackTo(stack,7,43,true))return ItemStack.EMPTY;}
        else if(RoastingOvenBlockEntity.recipe(player.level(),stack)!=null){
            if(clickActive&&blankMoved)return ItemStack.EMPTY;
            int target=-1;for(int i=0;i<3;i++)if(!slots.get(i).hasItem()){target=i;break;}
            if(target<0)return ItemStack.EMPTY;
            slots.get(target).setByPlayer(stack.split(1));blankMoved=true;
        }else if(RoastingFuel.duration(stack)>0){if(!moveItemStackTo(stack,6,7,false))return ItemStack.EMPTY;}
        else if(index<34){if(!moveItemStackTo(stack,34,43,false))return ItemStack.EMPTY;}
        else if(!moveItemStackTo(stack,7,34,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
        if(original.getCount()==stack.getCount())return ItemStack.EMPTY;
        // Extraction by the merge pass mutates an input stack directly, so reset that lane through its container.
        if(index<3&&stack.isEmpty())container.setItem(index,ItemStack.EMPTY);
        slot.onTake(player,stack);return original;
    }
}
