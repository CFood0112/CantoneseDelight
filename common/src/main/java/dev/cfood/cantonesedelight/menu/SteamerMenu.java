package dev.cfood.cantonesedelight.menu;

import dev.cfood.cantonesedelight.world.CookeryCompletion;
import dev.cfood.cantonesedelight.world.LoadedChunks;
import dev.cfood.cantonesedelight.world.CookbookStudy;
import dev.cfood.cantonesedelight.registry.ModRecipes;
import dev.cfood.cantonesedelight.recipe.SteamingRecipe;
import net.minecraft.server.level.ServerPlayer;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.*;

/** Fixed topology for the lifetime of one menu. Structural changes invalidate and close it. */
public final class SteamerMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;
    private final Level level;
    private final BlockPos rootPos;
    private final List<SteamerBlockEntity.Layer> layers;
    private final int count,revision;
    private boolean clickActive,moved;
    public SteamerMenu(int id,Inventory inventory,FriendlyByteBuf buf){this(id,inventory,buf.readBlockPos(),buf.readVarInt());}
    private SteamerMenu(int id,Inventory inventory,BlockPos pos,int count){this(id,inventory,pos,count,new SimpleContainer(checked(count)*7+1),new SimpleContainerData(count*5+2),List.of());}
    public SteamerMenu(int id,Inventory inventory,SteamerBlockEntity root){
        this(id,inventory,root.getBlockPos(),root.layers().size(),new TowerInventory(root,root.layers()),new TowerData(root,root.layers()),root.layers());
    }
    private static int checked(int count){if(count<1||count>3)throw new IllegalArgumentException("Steamer tower must have1..3 layers");return count;}
    private SteamerMenu(int id,Inventory inventory,BlockPos pos,int count,Container container,ContainerData data,List<SteamerBlockEntity.Layer> layers){
        super(ModMenus.STEAMER.get(),id);this.count=checked(count);this.level=inventory.player.level();this.rootPos=pos;this.layers=layers;this.container=container;this.data=data;
        revision=layers.isEmpty()?0:layers.getFirst().owner().topologyRevision();
        checkContainerSize(container,count*7+1);checkContainerDataCount(data,count*5+2);
        for(int layer=0;layer<count;layer++)for(int i=0;i<7;i++){
            final int l=layer,slot=i;
            addSlot(new Slot(container,layer*7+i,i<6?8+18*i:152,26+30*layer){
                @Override public void set(ItemStack stack) {
                    super.set(stack);
                    if (slot < 6 && !layers.isEmpty() && !stack.isEmpty() && getItem() == stack)
                        layers.get(l).placedBy(inventory.player.getUUID());
                }
                @Override public int getMaxStackSize(){return 1;}
                @Override public int getMaxStackSize(ItemStack stack){return 1;}
                @Override public boolean mayPlace(ItemStack stack){return slot<6&&!locked(l);}
                @Override public boolean mayPickup(Player p){return slot==6||!locked(l);}
                @Override public void onTake(Player player, ItemStack taken) {
                    super.onTake(player, taken);
                    if (slot == 6 && CookbookStudy.index(taken) >= 0)
                        CookeryCompletion.award(player, "cantonese_steam", "has_steamed_dish");
                }
            });
        }
        addSlot(new Slot(container,count*7,8,waterY()){
            @Override public int getMaxStackSize(){return 1;}
            @Override public int getMaxStackSize(ItemStack stack){return 1;}
            @Override public boolean mayPlace(ItemStack stack){return SteamerWater.charge(stack)>0;}
        });
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,9+row*9+col,8+18*col,waterY()+38+18*row));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+18*col,waterY()+96));addDataSlots(data);
    }
    public int layerCount(){return count;}
    public BlockPos rootPos(){return rootPos;}
    public int waterY(){return 26+30*count;}
    public int machineSlots(){return count*7+1;}
    private int counter(int low){return (data.get(low)&65535)|((data.get(low+1)&65535)<<16);}
    public int progress(int layer){return counter(layer*5);}
    public int duration(int layer){return counter(layer*5+2);}
    public boolean locked(int layer){return data.get(layer*5+4)!=0;}
    public int waterStatus(){return data.get(count*5+1);}
    public int water(){return data.get(count*5);}
    public int progressPixels(int layer){return duration(layer)>0?Math.clamp((long)progress(layer)*24/duration(layer),0,24):0;}
    public int waterPixels(){return Math.clamp((long)water()*132/SteamerWater.CAPACITY,0,132);}
    public boolean topologyValid(){
        if(level.isClientSide)return true;
        return LoadedChunks.contains(level,rootPos)&&level.getBlockEntity(rootPos) instanceof SteamerBlockEntity be
            &&be==layers.getFirst().owner()&&!be.isRemoved()&&be.layers().size()==count&&be.topologyRevision()==revision;
    }
    public static void closeChanged(Level level){
        if(level.isClientSide)return;
        for(var player:level.players())if(player instanceof net.minecraft.server.level.ServerPlayer sp&&sp.containerMenu instanceof SteamerMenu m&&!m.topologyValid())sp.closeContainer();
    }
    @Override public boolean stillValid(Player player){return player.level()==level&&(level.isClientSide||layers.getFirst().owner().getLevel()==player.level()&&topologyValid()&&player.distanceToSqr(rootPos.getX()+.5,rootPos.getY()+.5,rootPos.getZ()+.5)<=64);}
    // Plan the entire transfer before touching either inventory. Never trust client slot numbers.
    public int[] plan(SteamingRecipe recipe) {
        int[] remaining = new int[36];
        for (int i=0; i<36; i++) remaining[i]=getSlot(machineSlots()+i).getItem().getCount();
        int[] sources = new int[recipe.ingredients().size()];
        for (int n=0; n<sources.length; n++) {
            int slot=0;
            while (slot<36 && (remaining[slot]==0 ||
                    !recipe.ingredients().get(n).test(getSlot(machineSlots()+slot).getItem()))) slot++;
            if (slot==36) return null;
            remaining[slot]--;
            sources[n]=machineSlots()+slot;
        }
        return sources;
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer sp) || player.containerMenu != this || player.isSpectator()
                || !stillValid(player) || !getCarried().isEmpty() || !CookbookStudy.mayFill(sp,id)) return false;
        var recipes=level.getRecipeManager().getAllRecipesFor(ModRecipes.STEAMING.get()).stream()
            .filter(h -> CookbookStudy.index(h.value().result())==id).limit(2).toList();
        if (recipes.size()!=1) return false;
        int[] sources=plan(recipes.getFirst().value());
        if (sources==null) return false;
        for (int source : sources) if (!getSlot(source).mayPickup(player)) return false;
        tray: for (int layer=0; layer<count; layer++) {
            if (layers.get(layer).locked()) continue;
            int start=layer*7;
            for (int i=0; i<7; i++) if (getSlot(start+i).hasItem()) continue tray;
            for (int i=0; i<sources.length; i++) {
                var source=getSlot(sources[i]);
                getSlot(start+i).setByPlayer(source.remove(1));
                source.setChanged();
            }
            broadcastChanges();
            return true;
        }
        return false;
    }

    @Override public void clicked(int slot,int button,ClickType type,Player player){
        if(!stillValid(player))return;clickActive=true;moved=false;try{super.clicked(slot,button,type,player);}finally{clickActive=false;moved=false;}
    }
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(!stillValid(player)||index<0||index>=slots.size())return ItemStack.EMPTY;
        var slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        var stack=slot.getItem();var original=stack.copy();int machine=machineSlots();
        if(index<machine){if(!moveItemStackTo(stack,machine,machine+36,true))return ItemStack.EMPTY;}
        else{
            if(clickActive&&moved)return ItemStack.EMPTY;int target=-1;int charge=SteamerWater.charge(stack);
            if(charge>0&&water()<=SteamerWater.CAPACITY-charge&&!getSlot(count*7).hasItem())target=count*7;
            if(target<0)for(int i=0;i<count*7;i++)if(i%7<6&&!getSlot(i).hasItem()&&getSlot(i).mayPlace(stack)){target=i;break;}
            if(target<0)return ItemStack.EMPTY;getSlot(target).setByPlayer(stack.split(1));moved=true;
        }
        if(stack.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();slot.onTake(player,original);return original;
    }
    private record TowerData(SteamerBlockEntity root,List<SteamerBlockEntity.Layer> layers) implements ContainerData {
        public int getCount(){return layers.size()*5+2;}
        public int get(int index){
            if(index==layers.size()*5+1)return root.waterStatus();
            if(index==layers.size()*5)return root.water();var layer=layers.get(index/5);int part=index%5;
            if(part==4)return layer.locked()?1:0;int value=part<2?layer.progress():layer.duration();return (value>>>((part%2)*16))&65535;
        }
        public void set(int index,int value){}
    }
    private record TowerInventory(SteamerBlockEntity root,List<SteamerBlockEntity.Layer> layers) implements Container {
        private SteamerBlockEntity.Layer layer(int slot){return slot==layers.size()*7?layers.getFirst():layers.get(slot/7);}
        private int local(int slot){return slot==layers.size()*7?7:slot%7;}
        public int getContainerSize(){return layers.size()*7+1;}
        public boolean isEmpty(){for(int i=0;i<getContainerSize();i++)if(!getItem(i).isEmpty())return false;return true;}
        public ItemStack getItem(int slot){return layer(slot).getItem(local(slot));}
        public ItemStack removeItem(int slot,int n){return layer(slot).removeItem(local(slot),n);}
        public ItemStack removeItemNoUpdate(int slot){return layer(slot).removeItemNoUpdate(local(slot));}
        public void setItem(int slot,ItemStack stack){layer(slot).setItem(local(slot),stack);}
        public boolean canPlaceItem(int slot,ItemStack stack){return layer(slot).canPlaceItem(local(slot),stack);}
        public void setChanged(){root.setChanged();}
        public boolean stillValid(Player p){return Container.stillValidBlockEntity(root,p);}
        public void clearContent(){for(int i=0;i<getContainerSize();i++)removeItemNoUpdate(i);}
    }
}
