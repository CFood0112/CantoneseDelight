package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.block.SteamerBlock;
import dev.cfood.cantonesedelight.menu.SteamerMenu;
import dev.cfood.cantonesedelight.recipe.SteamingRecipe;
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

/** One layer owns its batch. Only the bottom layer ticks the tower and owns water. */
public final class SteamerBlockEntity extends BlockEntity implements WorldlyContainer,MenuProvider {
    private final NonNullList<ItemStack> items=NonNullList.withSize(8,ItemStack.EMPTY);
    private final NonNullList<ItemStack> remainders=NonNullList.withSize(6,ItemStack.EMPTY);
    private ItemStack result=ItemStack.EMPTY;
    private ResourceLocation recipeId;
    private int progress,duration,water,nextLayer;
    private boolean locked;
    public SteamerBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.STEAMER.get(),pos,state);}
    public int progress(){return progress;}
    public int duration(){return duration;}
    public int water(){return water;}
    public boolean locked(){return locked;}
    public ResourceLocation recipeId(){return recipeId;}
    public static boolean isSteamer(LevelReader level,BlockPos pos){return level.hasChunkAt(pos)&&level.getBlockState(pos).is(ModBlocks.STEAMER.get());}
    public static BlockPos base(LevelReader level,BlockPos pos){var p=pos;for(int i=0;i<2&&isSteamer(level,p.below());i++)p=p.below();return p;}
    public static List<SteamerBlockEntity> tower(Level level,BlockPos root){
        var list=new ArrayList<SteamerBlockEntity>();for(int i=0;i<3;i++){var p=root.above(i);if(!isSteamer(level,p)||!(level.getBlockEntity(p) instanceof SteamerBlockEntity b))break;list.add(b);}return list;
    }
    public static boolean heatSource(BlockState state){return state.is(BlockTags.CAMPFIRES)||state.is(TagKey.create(Registries.BLOCK,ResourceLocation.parse("farmersdelight:heat_sources")));}
    public boolean heated(){
        var p=worldPosition.below();if(level==null||!level.hasChunkAt(p))return false;var state=level.getBlockState(p);
        return heatSource(state)&&(!state.hasProperty(BlockStateProperties.LIT)||state.getValue(BlockStateProperties.LIT));
    }
    public boolean canFill(ItemStack stack){int charge=SteamerWater.charge(stack);return charge>0&&water<=SteamerWater.CAPACITY-charge;}
    private void refill(){
        var source=items.get(7);if(source.getCount()!=1||!canFill(source))return;
        water+=SteamerWater.charge(source);items.set(7,SteamerWater.remainder(source));setChanged();
    }
    private RecipeInput input(){return new RecipeInput(){public int size(){return 6;}public ItemStack getItem(int i){return items.get(i);}};}
    private boolean start(){
        if(locked||!items.get(6).isEmpty())return false;
        var recipes=level.getRecipeManager().getAllRecipesFor(ModRecipes.STEAMING.get()).stream().filter(h->h.value().matches(input(),level)).limit(2).toList();if(recipes.size()!=1)return false;
        var holder=recipes.getFirst();var recipe=holder.value();recipeId=holder.id();duration=recipe.cookingTime();progress=0;result=recipe.result().copy();locked=true;
        for(int i=0;i<6;i++){
            // Detach all references acquired before the batch locked. Locked getItem() also returns copies.
            items.set(i,items.get(i).copy());remainders.set(i,SteamerWater.remainder(items.get(i)));
        }setChanged();return true;
    }
    private void advance(){
        if(++progress>=duration){
            for(int i=0;i<6;i++){
                var r=remainders.get(i);items.set(i,r.isEmpty()?ItemStack.EMPTY:r.copyWithCount(1));
                if(r.getCount()>1)Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,r.copyWithCount(r.getCount()-1));
            }
            items.set(6,result.copy());locked=false;progress=duration=0;recipeId=null;result=ItemStack.EMPTY;remainders.clear();
        }setChanged();
    }
    public static void tick(Level level,BlockPos pos,BlockState state,SteamerBlockEntity root){
        if(level.isClientSide||!base(level,pos).equals(pos))return;
        var layers=tower(level,pos);if(layers.isEmpty())return;root.refill();boolean heat=root.heated();boolean[] active=new boolean[layers.size()];
        // Round-robin only allocates the final scarce water ticks; with sufficient water every layer advances once.
        int first=root.nextLayer%layers.size();for(int j=0;j<layers.size();j++){
            int i=(first+j)%layers.size();var layer=layers.get(i);
            if(heat&&root.water>0&&layer.items.get(6).isEmpty()&&(layer.locked||layer.start())){root.water--;layer.advance();active[i]=true;root.setChanged();}
        }
        root.nextLayer=(first+1)%layers.size();
        for(int i=0;i<layers.size();i++){
            var layer=layers.get(i);boolean visible=active[i]&&layer.locked&&root.water>0&&heat;
            if(layer.getBlockState().getValue(SteamerBlock.STEAMING)!=visible)level.setBlock(layer.worldPosition,layer.getBlockState().setValue(SteamerBlock.STEAMING,visible),3);
        }
    }
    @Override public int getContainerSize(){return 8;}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return locked&&slot<6?items.get(slot).copy():items.get(slot);}
    @Override public ItemStack removeItem(int slot,int count){if(locked&&slot<6)return ItemStack.EMPTY;var s=ContainerHelper.removeItem(items,slot,count);if(!s.isEmpty())setChanged();return s;}
    @Override public ItemStack removeItemNoUpdate(int slot){if(locked&&slot<6)return ItemStack.EMPTY;var s=ContainerHelper.takeItem(items,slot);if(!s.isEmpty())setChanged();return s;}
    @Override public void setItem(int slot,ItemStack stack){
        if(locked&&slot<6)return;
        if(!stack.isEmpty()){
            if(stack.getCount()>1)return;
            if(slot==6&&(!ItemStack.isSameItemSameComponents(stack,items.get(slot))||stack.getCount()>items.get(slot).getCount()))return;
            if(slot==7&&(!base(level,worldPosition).equals(worldPosition)||SteamerWater.charge(stack)==0))return;
        }items.set(slot,stack);setChanged();
    }
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return slot<6?!locked:slot==7&&level!=null&&base(level,worldPosition).equals(worldPosition)&&SteamerWater.charge(stack)>0;}
    @Override public void clearContent(){for(int i=0;i<8;i++)if(!locked||i>=6)items.set(i,ItemStack.EMPTY);setChanged();}
    @Override public int[] getSlotsForFace(Direction face){return new int[0];}
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction face){return false;}
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction face){return false;}
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player);}
    public void dropContents(){
        Containers.dropContents(level,worldPosition,items);items.clear();remainders.clear();result=ItemStack.EMPTY;recipeId=null;locked=false;progress=duration=water=0;
    }
    @Override public Component getDisplayName(){return Component.translatable("block.cantonesedelight.steamer");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return new SteamerMenu(id,inventory,this,tower(level,worldPosition));}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("Water",water);tag.putInt("NextLayer",nextLayer);tag.putInt("Progress",progress);tag.putInt("Duration",duration);tag.putBoolean("Locked",locked);
        if(locked){tag.putString("Recipe",recipeId.toString());tag.put("Result",result.save(lookup));var returns=new CompoundTag();ContainerHelper.saveAllItems(returns,remainders,lookup);tag.put("Remainders",returns);}
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);water=Math.clamp(tag.getInt("Water"),0,SteamerWater.CAPACITY);nextLayer=Math.floorMod(tag.getInt("NextLayer"),3);
        duration=Math.max(0,tag.getInt("Duration"));progress=Math.clamp(tag.getInt("Progress"),0,duration);recipeId=ResourceLocation.tryParse(tag.getString("Recipe"));result=ItemStack.parseOptional(lookup,tag.getCompound("Result"));
        remainders.clear();ContainerHelper.loadAllItems(tag.getCompound("Remainders"),remainders,lookup);locked=tag.getBoolean("Locked")&&duration>0&&recipeId!=null&&!result.isEmpty();
        if(!locked){progress=duration=0;recipeId=null;result=ItemStack.EMPTY;remainders.clear();}
    }
}
