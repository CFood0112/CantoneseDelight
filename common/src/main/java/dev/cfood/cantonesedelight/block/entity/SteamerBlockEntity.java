package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.world.CookbookStudy;

import dev.cfood.cantonesedelight.world.LoadedChunks;
import dev.cfood.cantonesedelight.block.SteamerBlock;
import dev.cfood.cantonesedelight.menu.SteamerMenu;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.*;

/** One block owns the water reserve and all installed trays. Only the menu adapts it to Container. */
public final class SteamerBlockEntity extends KitchenBlockEntity implements MenuProvider {
    private final List<Layer> trays=List.of(new Layer(true),new Layer(false),new Layer(false));
    private int water,nextLayer;
    public SteamerBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.STEAMER.get(),pos,state);}
    public List<Layer> layers(){return trays.subList(0,getBlockState().getValue(SteamerBlock.LAYERS));}
    private int topologyRevision;
    public int topologyRevision(){return topologyRevision;}
    @Override public void setBlockState(BlockState state){
        if(state.getValue(SteamerBlock.LAYERS)!=getBlockState().getValue(SteamerBlock.LAYERS))topologyRevision++;
        super.setBlockState(state);
    }
    public int water(){return water;}

    /** Each advance of one tray consumes one unit from the shared tank. */
    public long waterNeeded() {
        long required = 0;
        for (var tray : layers()) {
            if (tray.locked) required += (long) tray.duration - tray.progress;
            else {
                var next = tray.pendingRecipe();
                if (next != null) required += next.value().cookingTime();
            }
        }
        return required;
    }

    public int waterStatus() {
        long needed = waterNeeded();
        return needed == 0 ? 0 : water >= needed ? 1 : -1;
    }
    public static boolean heatSource(BlockState state){return state.is(BlockTags.CAMPFIRES)||state.is(TagKey.create(Registries.BLOCK,ResourceLocation.parse("farmersdelight:heat_sources")));}
    public boolean heated(){
        var p=worldPosition.below();if(level==null||!LoadedChunks.contains(level,p))return false;var state=level.getBlockState(p);
        return heatSource(state)&&(!state.hasProperty(BlockStateProperties.LIT)||state.getValue(BlockStateProperties.LIT));
    }
    public boolean canFill(ItemStack stack){int charge=SteamerWater.charge(stack);return charge>0&&water<=SteamerWater.CAPACITY-charge;}
    private void refill(){
        var items=trays.getFirst().items;var source=items.get(7);if(source.getCount()!=1||!canFill(source))return;
        water+=SteamerWater.charge(source);items.set(7,SteamerWater.remainder(source));setChanged();
    }
    public final class Layer {
        // Only the first tray has the shared water-container slot.
        private final NonNullList<ItemStack> items;
        private Layer(boolean bottom){items=NonNullList.withSize(bottom?8:7,ItemStack.EMPTY);}
        private final NonNullList<ItemStack> reserved=NonNullList.withSize(6,ItemStack.EMPTY);
        private ItemStack result=ItemStack.EMPTY;
        private ResourceLocation recipeId;
        private int progress,duration;
        private boolean locked;
        private java.util.UUID cook;
        public void placedBy(java.util.UUID player) {
            if (!locked) { cook = player; setChanged(); }
        }
        public SteamerBlockEntity owner(){return SteamerBlockEntity.this;}
        public int progress(){return progress;}
        public int duration(){return duration;}
        public boolean locked(){return locked;}
        public ResourceLocation recipeId(){return recipeId;}
        /** Read-only views for optional display integrations: locked result, finished output, or pending recipe result. */
        public ItemStack displayResult(){
            if(locked)return result.copy();
            if(!items.get(6).isEmpty())return items.get(6).copy();
            var holder=pendingRecipe();
            return holder==null?ItemStack.EMPTY:holder.value().result().copy();
        }
        /** True when any ingredient slot holds an item; used only by display integrations. */
        public boolean hasIngredients(){
            for(int i=0;i<6;i++)if(!items.get(i).isEmpty())return true;
            return false;
        }
        private RecipeInput input(){return new RecipeInput(){public int size(){return 6;}public ItemStack getItem(int i){return items.get(i);}};}
        private Object matchedGeneration;
        private RecipeHolder<dev.cfood.cantonesedelight.recipe.SteamingRecipe> pending;

        // Preview a cold or dry tray without locking its inputs. A cached miss is valid
        // only for this recipe generation and this exact six-slot snapshot.
        private RecipeHolder<dev.cfood.cantonesedelight.recipe.SteamingRecipe> pendingRecipe() {
            if (locked || !items.get(6).isEmpty() || level == null) return null;
            var manager = level.getRecipeManager();
            var generation = manager.getRecipes();
            if (generation == matchedGeneration && sameInputs()) return pending;
            boolean empty = true;
            for (int i = 0; i < 6; i++) {
                reserved.set(i, items.get(i).copy());
                if (!items.get(i).isEmpty()) empty = false;
            }
            matchedGeneration = generation;
            pending = null;
            if (!empty) {
                var matches = manager.getAllRecipesFor(ModRecipes.STEAMING.get()).stream()
                    .filter(h -> h.value().matches(input(), level)).limit(2).toList();
                if (matches.size() == 1) pending = matches.getFirst();
            }
            return pending;
        }

        private boolean start(){
            var holder = pendingRecipe();
            if (holder == null) return false;
            pending = null;
            matchedGeneration = null;
            var recipe=holder.value();recipeId=holder.id();duration=recipe.cookingTime();progress=0;result=recipe.result().copy();locked=true;
            for(int i=0;i<6;i++){
                // Detach all references acquired before the batch locked. Locked getItem() also returns copies.
                items.set(i,items.get(i).copy());reserved.set(i,items.get(i).copy());
            }setChanged();return true;
        }
        private boolean sameInputs(){
            for(int i=0;i<6;i++)if(!ItemStack.matches(items.get(i),reserved.get(i)))return false;
            return true;
        }
        private void advance(){
            if(++progress>=duration){
                for(int i=0;i<6;i++){
                    var r=SteamerWater.remainder(reserved.get(i));items.set(i,r.isEmpty()?ItemStack.EMPTY:r.copyWithCount(1));
                    if(r.getCount()>1)Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,r.copyWithCount(r.getCount()-1));
                }
                items.set(6,result.copy());
                CookbookStudy.finish(level, cook, result);
                cook=null;
                locked=false;progress=duration=0;recipeId=null;result=ItemStack.EMPTY;reserved.clear();
            }setChanged();
        }
        public ItemStack getItem(int slot){return locked&&slot<6?items.get(slot).copy():items.get(slot);}
        public ItemStack removeItem(int slot,int count){if(locked&&slot<6)return ItemStack.EMPTY;var s=ContainerHelper.removeItem(items,slot,count);if(!s.isEmpty()){if(slot<6)cook=null;setChanged();}return s;}
        public ItemStack removeItemNoUpdate(int slot){if(locked&&slot<6)return ItemStack.EMPTY;var s=ContainerHelper.takeItem(items,slot);if(!s.isEmpty()){if(slot<6)cook=null;setChanged();}return s;}
        public void setItem(int slot,ItemStack stack){
            if(locked&&slot<6)return;
            if(!stack.isEmpty()){
                if(stack.getCount()>1)return;
                if(slot==6&&(!ItemStack.isSameItemSameComponents(stack,items.get(slot))||stack.getCount()>items.get(slot).getCount()))return;
                if(slot==7&&SteamerWater.charge(stack)==0)return;
            }
            if(slot<6) cook=null;
            items.set(slot,stack);setChanged();
        }
        public boolean canPlaceItem(int slot,ItemStack stack){return slot<6?!locked:slot==7&&SteamerWater.charge(stack)>0;}
        private void save(CompoundTag t,HolderLookup.Provider lookup){
            ContainerHelper.saveAllItems(t,items,lookup);
            if(cook!=null)t.putUUID("Cook",cook);
            if(!locked)return;
            t.putInt("Progress",progress);t.putInt("Duration",duration);t.putString("Recipe",recipeId.toString());
            t.put("Result",result.save(lookup));
            t.put("Reserved",ContainerHelper.saveAllItems(new CompoundTag(),reserved,lookup));
        }
        private void load(CompoundTag t,HolderLookup.Provider lookup){
            cook=t.hasUUID("Cook")?t.getUUID("Cook"):null;
            pending=null;matchedGeneration=null;items.clear();ContainerHelper.loadAllItems(t,items,lookup);
            reserved.clear();ContainerHelper.loadAllItems(t.getCompound("Reserved"),reserved,lookup);
            duration=t.getInt("Duration");progress=t.getInt("Progress");
            recipeId=t.getString("Recipe").isBlank()?null:ResourceLocation.tryParse(t.getString("Recipe"));result=ItemStack.parseOptional(lookup,t.getCompound("Result"));
            locked=duration>0&&progress>=0&&progress<duration&&recipeId!=null&&result.getCount()==1
                &&items.get(6).isEmpty()&&reserved.stream().anyMatch(stack->!stack.isEmpty());
            for(int i=0;i<6&&locked;i++)locked=items.get(i).getCount()<=1&&ItemStack.matches(items.get(i),reserved.get(i));
            if(!locked){progress=duration=0;recipeId=null;result=ItemStack.EMPTY;reserved.clear();}
        }

    }
    public static void tick(Level level,BlockPos pos,BlockState state,SteamerBlockEntity root){
        if(level.isClientSide)return;
        root.refill();
        var layers=root.layers();int count=layers.size(),first=root.nextLayer%count;
        boolean steaming=false;
        if(root.water>0&&root.heated()){
            for(int j=0;j<count&&root.water>0;j++){
                int i=(first+j)%count;var tray=layers.get(i);
                if(!tray.locked&&!tray.start())continue;
                root.water--;tray.advance();root.nextLayer=(i+1)%count;
                steaming|=tray.locked;root.setChanged();
            }
        }
        boolean visible=steaming&&root.water>0;
        if(state.getValue(SteamerBlock.STEAMING)!=visible)level.setBlock(pos,state.setValue(SteamerBlock.STEAMING,visible),3);
    }
    public void dropContents(){
        for(var tray:trays){Containers.dropContents(level,worldPosition,tray.items);tray.items.clear();}
        water=0;setChanged();
    }
    @Override public Component getDisplayName(){return Component.translatable("block.cantonesedelight.steamer");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return new SteamerMenu(id,inventory,this);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);var list=new ListTag();
        for(var tray:layers()){var entry=new CompoundTag();tray.save(entry,lookup);list.add(entry);}
        tag.put("Layers",list);tag.putInt("Water",water);tag.putInt("NextLayer",nextLayer);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);var list=tag.getList("Layers",Tag.TAG_COMPOUND);
        var layers=layers();for(int i=0;i<layers.size();i++)layers.get(i).load(list.getCompound(i),lookup);
        water=Math.clamp(tag.getInt("Water"),0,SteamerWater.CAPACITY);
        nextLayer=Math.floorMod(tag.getInt("NextLayer"),layers.size());
    }

    @Override public int comparatorOutput() {
        int sum = 0, occupied = 0;
        for (var tray : layers()) {
            if (tray.locked) sum += progressSignal(tray.progress, tray.duration);
            else if (!tray.items.get(6).isEmpty()) sum += 15;
            else continue;
            occupied++;
        }
        return occupied == 0 ? 0 : sum / occupied;
    }
}
