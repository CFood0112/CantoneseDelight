package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.block.ManualOilPressBlock;
import dev.cfood.cantonesedelight.menu.ManualOilPressMenu;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Four visible slots; the consumed batch is held separately until atomic dual-output settlement. */
public final class ManualOilPressBlockEntity extends KitchenBlockEntity implements WorldlyContainer,MenuProvider {
    public static final int MAX_BOTTLES_PER_PRESS=5;
    private final NonNullList<ItemStack> items=NonNullList.withSize(4,ItemStack.EMPTY);
    private ItemStack batchSource=ItemStack.EMPTY,batchBottle=ItemStack.EMPTY,oil=ItemStack.EMPTY,meal=ItemStack.EMPTY;
    private int progress,duration;
    private boolean processing;
    // Transient visual samples only. Never saved and never used for processing or settlement.
    private float previousHandleHeight=1,handleHeight=1;
    private boolean visualInitialized;
    public float handleHeight(float partialTick){return processing?net.minecraft.util.Mth.lerp(Math.clamp(partialTick,0F,1F),previousHandleHeight,handleHeight):1F;}
    public static void clientTick(Level level,BlockPos pos,BlockState state,ManualOilPressBlockEntity press){
        if(press.processing&&press.visualInitialized&&press.progress<press.duration)press.progress++;
        if (press.processing && press.progress < press.duration && press.progress % 12 == 0) {
            var front = state.getValue(ManualOilPressBlock.FACING);
            level.addParticle(new net.minecraft.core.particles.DustParticleOptions(
                new org.joml.Vector3f(1F,.69F,.11F),.43F),
                pos.getX()+.5+.31*front.getStepX(),pos.getY()+.19,pos.getZ()+.5+.31*front.getStepZ(),
                .01*front.getStepX(),-.035,.01*front.getStepZ());
        }
        float target=press.processing&&press.duration>0?(float)press.progress/press.duration:1F;
        press.previousHandleHeight=press.visualInitialized?press.handleHeight:target;
        press.handleHeight=target;press.visualInitialized=true;
    }
    public final ContainerData data=new ContainerData(){
        public int get(int index){return switch(index){case 0->progress;case 1->duration;case 2->processing?1:0;default->0;};}
        public void set(int index,int value){} // Server-owned; client uses SimpleContainerData.
        public int getCount(){return 3;}
    };
    public ManualOilPressBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.OIL_PRESS.get(),pos,state);}
    public boolean outputBlocked() {
        return processing && progress >= duration && (!fits(2,oil) || !fits(3,meal));
    }

    public boolean isProcessing(){return processing;}
    public int progress(){return progress;}
    public int duration(){return duration;}
    public ItemStack lockedSource(){return batchSource.copy();}
    public ItemStack lockedBottle(){return batchBottle.copy();}
    /** Read-only escrow views for optional display integrations; empty when no batch is held. */
    public ItemStack lockedOil(){return oil.copy();}
    public ItemStack lockedMeal(){return meal.copy();}
    public static boolean isOilSource(ItemStack stack){return dev.cfood.cantonesedelight.recipe.OilPressingRecipe.isOilSource(stack);}
    private boolean cannotStart(Player player) {
        if (level != null && !level.isClientSide) {
            player.displayClientMessage(Component.translatable(outputBlocked()
                ? "message.cantonesedelight.oil_press.blocked"
                : "message.cantonesedelight.oil_press.cannot_start"), true);
        }
        return false;
    }

    public boolean tryStart(Player player){
        if(level==null||level.isClientSide||processing||!batchSource.isEmpty()||!batchBottle.isEmpty()||!stillValid(player)||!isOilSource(items.get(0))||!items.get(1).is(Items.GLASS_BOTTLE))return cannotStart(player);
        var matches=level.getRecipeManager().getAllRecipesFor(ModRecipes.OIL_PRESSING.get()).stream()
            .filter(h->h.value().matches(new SingleRecipeInput(items.get(0)),level)).toList();
        if(matches.size()!=1)return cannotStart(player);
        var recipe=matches.getFirst().value();
        // V1 bottles are one-for-one. A malformed data pack cannot mint extra containers.
        if(!recipe.oil().is(ModItems.COOKING_OIL.get())||recipe.oil().getCount()!=1
            ||(!recipe.byproduct().isEmpty()&&(!items.get(0).is(ModItems.SOYBEAN.get())||!recipe.byproduct().is(ModItems.SOYBEAN_MEAL.get()))))return cannotStart(player);
        int portions=Math.min(MAX_BOTTLES_PER_PRESS,Math.min(items.get(0).getCount()/recipe.ingredientCount(),items.get(1).getCount()));
        // Reserve the largest complete batch that fits both outputs. Never consume a partial portion.
        while(portions>0&&(!fits(2,recipe.oil().copyWithCount(portions))
            ||!fits(3,recipe.byproduct().isEmpty()?ItemStack.EMPTY:recipe.byproduct().copyWithCount(recipe.byproduct().getCount()*portions))))portions--;
        if(portions==0){
            player.displayClientMessage(Component.translatable("message.cantonesedelight.oil_press.blocked"),true);
            return false;
        }
        batchSource=items.get(0).split(recipe.ingredientCount()*portions);batchBottle=items.get(1).split(portions);
        oil=recipe.oil().copyWithCount(portions);
        meal=recipe.byproduct().isEmpty()?ItemStack.EMPTY:recipe.byproduct().copyWithCount(recipe.byproduct().getCount()*portions);
        duration=recipe.time();progress=0;processing=true;
        changed();return true;
    }
    private boolean fits(int slot,ItemStack addition){
        if(addition.isEmpty())return true;
        var existing=items.get(slot);
        return existing.isEmpty()?addition.getCount()<=Math.min(getMaxStackSize(),addition.getMaxStackSize()):ItemStack.isSameItemSameComponents(existing,addition)
            &&existing.getCount()+addition.getCount()<=Math.min(getMaxStackSize(),existing.getMaxStackSize());
    }
    private void addOutput(int slot,ItemStack addition){if(addition.isEmpty())return;if(items.get(slot).isEmpty())items.set(slot,addition.copy());else items.get(slot).grow(addition.getCount());}
    public static void tick(Level level,BlockPos pos,BlockState state,ManualOilPressBlockEntity press){
        if(level.isClientSide)return;
        if(!press.processing){
            if(!press.batchSource.isEmpty()||!press.batchBottle.isEmpty()){
                var source=press.batchSource;var bottle=press.batchBottle;
                press.batchSource=press.batchBottle=ItemStack.EMPTY;
                press.refund(0,source);press.refund(1,bottle);press.changed();
            }else if(state.getValue(ManualOilPressBlock.PROCESSING))press.changed();
            return;
        }
        if(press.outputBlocked())return;
        if(press.progress<press.duration)press.progress++;
        if(press.progress>=press.duration&&press.fits(2,press.oil)&&press.fits(3,press.meal)){
            // Both capacities checked before either output changes; inputs leave escrow once only.
            press.addOutput(2,press.oil);press.addOutput(3,press.meal);
            if (!press.meal.isEmpty() && level instanceof net.minecraft.server.level.ServerLevel server) {
                var front = state.getValue(ManualOilPressBlock.FACING);
                server.sendParticles(new net.minecraft.core.particles.ItemParticleOption(
                    net.minecraft.core.particles.ParticleTypes.ITEM,press.meal.copyWithCount(1)),
                    pos.getX()+.5+.24*front.getStepX(),pos.getY()+.32,pos.getZ()+.5+.24*front.getStepZ(),
                    3,.06+.01*Math.abs(front.getStepZ()),.02,.06+.01*Math.abs(front.getStepX()),.018);
            }
            press.batchSource=press.batchBottle=press.oil=press.meal=ItemStack.EMPTY;
            press.processing=false;press.progress=press.duration=0;press.changed();
        }else {press.setChanged();if(press.progress==press.duration||press.progress%80==0)press.syncVisual();}
    }
    private void changed(){
        setChanged();
        if(level!=null&&getBlockState().getValue(ManualOilPressBlock.PROCESSING)!=processing)
            level.setBlock(worldPosition,getBlockState().setValue(ManualOilPressBlock.PROCESSING,processing),3);
        syncVisual();
    }
    private void syncVisual(){if(level!=null&&!level.isClientSide)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);}
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);}
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){
        var tag=new CompoundTag();tag.putBoolean("Processing",processing);tag.putInt("Progress",progress);tag.putInt("Duration",duration);return tag;
    }
    private void refund(int slot,ItemStack stack){
        if(stack.isEmpty())return;
        var existing=items.get(slot);
        if(canPlaceItem(slot,stack)&&(existing.isEmpty()||ItemStack.isSameItemSameComponents(existing,stack))){
            int move=Math.min(stack.getCount(),Math.min(getMaxStackSize(),stack.getMaxStackSize())-existing.getCount());
            if(move>0){
                if(existing.isEmpty())items.set(slot,stack.split(move));else{existing.grow(move);stack.shrink(move);}
            }
        }
        drop(stack);
    }
    public void dropContents(){
        for(var stack:items)drop(stack);
        drop(batchSource);drop(batchBottle);
        items.clear();batchSource=batchBottle=oil=meal=ItemStack.EMPTY;processing=false;progress=duration=0;
    }
    private void drop(ItemStack stack){if(!stack.isEmpty())Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,stack.copy());}
    @Override public int getContainerSize(){return 4;}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    @Override public ItemStack removeItem(int slot,int count){
        if(processing&&slot<2)return ItemStack.EMPTY;
        var removed=ContainerHelper.removeItem(items,slot,count);if(!removed.isEmpty())setChanged();return removed;
    }
    @Override public ItemStack removeItemNoUpdate(int slot){return processing&&slot<2?ItemStack.EMPTY:ContainerHelper.takeItem(items,slot);}
    // setItem is also the inventory snapshot restore operation. Admission belongs to the slot view.
    @Override public int[] getSlotsForFace(Direction side){return new int[]{0,1,2,3};}
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction side){return slot>=2||!processing;}
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction side){return canPlaceItem(slot,stack);}
    @Override public void setItem(int slot,ItemStack stack){
        if(processing&&slot<2)return;
        if(slot<2&&!stack.isEmpty()&&!canPlaceItem(slot,stack))return;
        items.set(slot,stack);stack.limitSize(Math.min(getMaxStackSize(),stack.getMaxStackSize()));setChanged();
    }
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return !processing&&(slot==0?isOilSource(stack):slot==1&&stack.is(Items.GLASS_BOTTLE));}
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player);}
    @Override public void clearContent(){if(!processing){items.clear();setChanged();}}
    @Override public Component getDisplayName(){return Component.translatable("block.cantonesedelight.manual_oil_press");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return new ManualOilPressMenu(id,inventory,this,data);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);
        tag.putBoolean("Processing",processing);tag.putInt("Progress",progress);tag.putInt("Duration",duration);
        if(processing)tag.putInt("MealCount",meal.getCount());
        saveStack(tag,"BatchSource",batchSource,lookup);saveStack(tag,"BatchBottle",batchBottle,lookup);saveStack(tag,"Oil",oil,lookup);saveStack(tag,"Meal",meal,lookup);
    }
    private static void saveStack(CompoundTag tag,String name,ItemStack stack,HolderLookup.Provider lookup){if(!stack.isEmpty())tag.put(name,stack.save(lookup));}
    private static ItemStack readStack(CompoundTag tag,String name,HolderLookup.Provider lookup){return ItemStack.parseOptional(lookup,tag.getCompound(name));}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        if(level!=null&&level.isClientSide){
            boolean wasProcessing=processing;
            processing=tag.getBoolean("Processing");duration=Math.clamp(tag.getInt("Duration"),0,32767);progress=Math.clamp(tag.getInt("Progress"),0,duration);
            // Join/reload starts at the server's current fraction, not at the beginning of a batch.
            if(!visualInitialized||wasProcessing!=processing){
                previousHandleHeight=handleHeight=processing&&duration>0?(float)progress/duration:1F;visualInitialized=true;
            }
            return;
        }
        super.loadAdditional(tag,lookup);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);
        processing=tag.getBoolean("Processing");duration=Math.clamp(tag.getInt("Duration"),0,32767);progress=Math.clamp(tag.getInt("Progress"),0,duration);
        batchSource=readStack(tag,"BatchSource",lookup);batchBottle=readStack(tag,"BatchBottle",lookup);oil=readStack(tag,"Oil",lookup);meal=readStack(tag,"Meal",lookup);
        int bottles=batchBottle.getCount();
        boolean valid=processing&&tag.contains("Processing",net.minecraft.nbt.Tag.TAG_BYTE)
            &&tag.contains("Duration",net.minecraft.nbt.Tag.TAG_INT)&&duration>0&&duration==tag.getInt("Duration")
            &&tag.contains("Progress",net.minecraft.nbt.Tag.TAG_INT)&&progress==tag.getInt("Progress")
            &&batchBottle.is(Items.GLASS_BOTTLE)&&bottles>0&&bottles<=MAX_BOTTLES_PER_PRESS
            &&isOilSource(batchSource)&&batchSource.getCount()>=bottles&&batchSource.getCount()%bottles==0
            &&oil.is(ModItems.COOKING_OIL.get())&&oil.getCount()==bottles
            &&(!tag.contains("MealCount")||tag.contains("MealCount",net.minecraft.nbt.Tag.TAG_INT)&&tag.getInt("MealCount")==meal.getCount())
            &&(meal.isEmpty()||batchSource.is(ModItems.SOYBEAN.get())&&meal.is(ModItems.SOYBEAN_MEAL.get())&&meal.getCount()%bottles==0);
        if(!valid){processing=false;duration=progress=0;oil=meal=ItemStack.EMPTY;}
    }

    @Override public int comparatorOutput() {
        if (processing) return progressSignal(progress, duration);
        return items.get(2).isEmpty() && items.get(3).isEmpty() ? 0 : 15;
    }
}
