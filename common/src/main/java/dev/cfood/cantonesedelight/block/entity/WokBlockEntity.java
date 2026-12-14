package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.world.CookeryCompletion;
import dev.cfood.cantonesedelight.world.CookbookStudy;
import dev.cfood.cantonesedelight.world.CookeryStats;

import dev.cfood.cantonesedelight.world.LoadedChunks;
import dev.cfood.cantonesedelight.recipe.RoastingFuel;
import dev.cfood.cantonesedelight.registry.*;
import dev.cfood.cantonesedelight.block.WokBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** Server-owned Wok, preserving persisted state names and ordered ingredient storage. */
public final class WokBlockEntity extends BlockEntity {
    public enum Phase {
        IDLE, STAGE_1, STAGE_2, DONE, OVERCOOKING, BURNT;
        public String serializedName(){return name().toLowerCase(Locale.ROOT);}
        static Phase parse(String value){try{return valueOf(value.toUpperCase(Locale.ROOT));}catch(IllegalArgumentException ignored){return IDLE;}}
    }
    private static final ResourceLocation SELF_TAUGHT_CHEF=ResourceLocation.fromNamespaceAndPath("cantonesedelight","self_taught_chef");
    private static final TagKey<Item> COOKING_INGREDIENTS=TagKey.create(Registries.ITEM,ResourceLocation.parse("cantonesedelight:cooking_ingredients"));
    private Phase phase=Phase.IDLE;
    private long phaseElapsedTicks,phaseDurationTicks;
    private int oilCharges;
    private boolean stageOneStirred,stageTwoStirred;
    private UUID chef;
    private boolean cookedWithoutBook;
    private List<ItemStack> renderIngredients = List.of();
    private ItemStack renderResult = ItemStack.EMPTY;
    public List<ItemStack> renderIngredients(){return renderIngredients;}
    public ItemStack renderResult(){return renderResult;}
    private final List<ItemStack> ingredients=new ArrayList<>();
    private int stageOneIngredientCount;
    private ResourceLocation recipeId;
    // Additive v2 batch snapshot: legacy v1 data still loads without inventing a recipe or timing.
    private WokParameters batchParameters;
    private int reservedOil;
    private ItemStack result=ItemStack.EMPTY;
    private final List<ItemStack> remainders=new ArrayList<>();
    private boolean contentsReleased;
    private int removalOil;
    // Installed during physical client setup. No client classes or global position map on the server.
    private static java.util.function.Function<WokBlockEntity,Runnable> clientEffects;
    private Runnable effects;
    public static void installClientEffects(java.util.function.Function<WokBlockEntity,Runnable> factory) {
        clientEffects = factory;
    }
    public static void clientTick(Level level, BlockPos pos, BlockState state, WokBlockEntity wok) {
        if (wok.effects == null && clientEffects != null && (wok.oilCharges > 0 || wok.phase != Phase.IDLE))
            wok.effects = clientEffects.apply(wok);
        if (wok.effects != null) wok.effects.run();
    }

    private long lastTossFeedbackTick=Long.MIN_VALUE;
    private long clientStirTick=Long.MIN_VALUE;
    private int clientStirCount;
    private Object checkedRecipes,checkedSetup;
    private boolean firstStageMismatch;
    // Fire Aspect self-ignition and the one-time Fortune bonus belong to the current batch only.
    private boolean selfHeated,externalHeatSeen,bonusPortion;

    public WokBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.WOK.get(),pos,state);}
    public Phase phase(){return phase;}
    public long phaseElapsedTicks(){return phaseElapsedTicks;}
    public long phaseDurationTicks(){return phaseDurationTicks;}
    public int oilCharges(){return oilCharges;}
    public boolean stageOneStirred(){return stageOneStirred;}
    public boolean stageTwoStirred(){return stageTwoStirred;}
    public List<ItemStack> ingredients(){return ingredients.stream().map(ItemStack::copy).toList();}
    public ItemStack displayResult(){
        if(phase==Phase.BURNT)return new ItemStack(ModItems.BURNT_MESS.get());
        return (phase==Phase.DONE||phase==Phase.OVERCOOKING)?result.copy():ItemStack.EMPTY;
    }
    public long clientStirTick(){return clientStirTick;}
    public int clientStirCount(){return clientStirCount;}
    public int stageOneIngredientCount(){return stageOneIngredientCount;}
    public ResourceLocation recipeId(){return recipeId;}
    public boolean heated(){return level!=null&&(selfHeated||WokHeat.present(level,worldPosition));}
    private boolean live(){return level!=null&&!level.isClientSide&&!isRemoved()&&!contentsReleased&&level.getBlockEntity(worldPosition)==this;}
    private boolean preparingSecond(){return phase==Phase.STAGE_2&&stageOneStirred&&!stageTwoStirred&&batchParameters!=null;}
    private void sync(){if(level!=null&&!level.isClientSide)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
    private void triggerStirVisual(){if(level!=null&&!level.isClientSide)level.blockEvent(worldPosition,getBlockState().getBlock(),1,0);}

    public void interact(Player player,InteractionHand hand){
        if(!live()||player.isSpectator()||hand!=InteractionHand.MAIN_HAND||player.level()!=level||player.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)>64)return;
        var held=player.getItemInHand(hand);
        if(phase==Phase.DONE||phase==Phase.OVERCOOKING||phase==Phase.BURNT){
            if(!held.isEmpty())return;
            if(phase==Phase.BURNT&&batchParameters==null)return;
            // Incomplete legacy snapshots do not mint a result; breaking remains the safe recovery path.
            if(phase!=Phase.BURNT&&result.isEmpty())return;
            var output=phase==Phase.BURNT?new ItemStack(ModItems.BURNT_MESS.get()):result.copy();
            if(phase!=Phase.BURNT&&bonusPortion)output.setCount(2);
            if (phase == Phase.BURNT && player.getUUID().equals(chef))
                CookeryCompletion.award(player, "burnt_taboo", "has_burnt_mess");
            boolean cookedDish=phase!=Phase.BURNT&&!output.is(ModItems.BURNT_MESS.get());
            boolean ownDish = cookedDish && player.getUUID().equals(chef);
            boolean selfTaught = ownDish && cookedWithoutBook;
            boolean selfHeatedDish = ownDish && selfHeated && !externalHeatSeen;
            if (ownDish && output.getCount() == 2) CookeryCompletion.award(player, "lucky_wok");
            resetBatch();setChanged();sync();give(player,output);
            if (ownDish && player instanceof ServerPlayer sp) {
                awardWokHei(sp); // Also covers a chef who was offline when the dish finished.
                if (selfTaught) awardSelfTaughtChef(sp);
                if (selfHeatedDish) CookeryCompletion.award(sp, "self_heated_wok");
            }
            return;
        }
        if(held.isEmpty()){
            if (!player.isShiftKeyDown() || ingredients.isEmpty()) return;
            if (phase != Phase.IDLE && phase != Phase.STAGE_1
                    && !(preparingSecond() && ingredients.size() > stageOneIngredientCount)) {
                hint(player,"cannot_withdraw");
                return;
            }

            var returned = ingredients.removeLast();
            firstStageMismatch = false;
            if (phase == Phase.STAGE_1) {
                boolean matches = !ingredients.isEmpty() && WokRuntime.setup(level.getServer())
                    .map(setup -> setup.stageOne().test(ingredients())).orElse(false);
                if (matches) {
                    stageOneIngredientCount = ingredients.size();
                } else {
                    // Cancel only the batch. The remaining physical inputs stay in the wok.
                    var remaining = new ArrayList<>(ingredients);
                    oilCharges = (int)Math.min(Integer.MAX_VALUE, (long)oilCharges + reservedOil);
                    resetBatch();
                    ingredients.addAll(remaining);
                }
            }
            setChanged();
            sync();
            give(player, returned);
            return;
        }
        if(held.is(ModItems.WOK_SPATULA.get())){stir(player,hand);return;}
        if(held.is(ModItems.COOKING_OIL.get())){
            if(phase!=Phase.IDLE)return;
            var setup=WokRuntime.setup(level.getServer());if(setup.isEmpty())return;
            var p=setup.get().parameters();
            if(oilCharges>p.maxOilCharges()-p.chargesPerBottle()){hint(player,"oil_full");return;}
            held.shrink(1);oilCharges+=p.chargesPerBottle();setChanged();sync();
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                "message.cantonesedelight.wok.oil_added",oilCharges,p.maxOilCharges()),true);
            give(player,new ItemStack(Items.GLASS_BOTTLE));feedback(SoundEvents.BOTTLE_EMPTY,false);return;
        }
        // A single garlic now starts kale. Before the first stir, keep garlic-first
        // water spinach valid too, reserving no additional oil for the enlarged batch.
        if (phase == Phase.STAGE_1 && !stageOneStirred && ingredients.size() < 16 && batchParameters != null) {
            var extended = new java.util.ArrayList<>(ingredients());
            extended.add(held.copyWithCount(1));
            if (WokRuntime.setup(level.getServer()).map(setup -> setup.stageOne().test(extended)).orElse(false)) {
                ingredients.add(held.split(1));
                stageOneIngredientCount = ingredients.size();
                enter(Phase.STAGE_1, batchParameters.stageOneTicks());
                sync();
                feedback(SoundEvents.ITEM_PICKUP, false);
            }
            return;
        }
        if(phase!=Phase.IDLE&&!preparingSecond())return;
        if(ingredients.size()>=16)return; // Fixed total across both stages; legacy contents remain intact.
        var added=held.split(1);
        firstStageMismatch=false;ingredients.add(added);setChanged();sync();feedback(SoundEvents.ITEM_PICKUP,false);
        if(!isWokIngredient(added)){
            if(oilCharges>0)hint(player,"non_ingredient");
        }else if(phase==Phase.IDLE&&!heated()){
            hint(player,"no_heat");
        }
    }

    private boolean isWokIngredient(ItemStack stack){
        if(stack.has(DataComponents.FOOD)||stack.is(COOKING_INGREDIENTS))return true;
        if(level==null)return false;
        for(var holder:level.getRecipeManager().getAllRecipesFor(ModRecipes.WOK_COOKING.get())){
            for(var ing:holder.value().stageOne())if(ing.test(stack))return true;
            for(var ing:holder.value().stageTwo())if(ing.test(stack))return true;
        }
        return false;
    }

    private boolean hasNonIngredient(){
        for(var stack:ingredients)if(!isWokIngredient(stack))return true;
        return false;
    }

    private static void hint(Player player,String key){
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.cantonesedelight.wok."+key),true);
    }

    private void cosmeticToss(){
        if(ingredients.isEmpty()||level==null)return;
        long now=level.getGameTime();
        if(lastTossFeedbackTick!=Long.MIN_VALUE&&now-lastTossFeedbackTick<8)return;
        lastTossFeedbackTick=now;
        triggerStirVisual();
        feedback(ModSounds.WOK_STIR.get(),false);
    }

    private void stir(Player player,InteractionHand hand){
        if(!heated()&&trySelfIgnite(player,hand))return;
        if(batchParameters==null||!heated()){
            cosmeticToss();
            if(!ingredients.isEmpty()){
                if(hasNonIngredient())hint(player,"non_ingredient");
                else if(!heated())hint(player,"no_heat");
                else if(phase==Phase.IDLE&&oilCharges<=0)hint(player,"no_oil");
            }
            return;
        }
        if(phase==Phase.STAGE_1&&!stageOneStirred&&phaseElapsedTicks>=phaseDurationTicks){
            chef = player.getUUID();
            cookedWithoutBook = player instanceof ServerPlayer sp && !hasCookbook(sp);
            stageOneStirred=true;enter(Phase.STAGE_2,batchParameters.stageTwoTicks());player.getItemInHand(hand).hurtAndBreak(1,player,net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));lastTossFeedbackTick=level.getGameTime();triggerStirVisual();feedback(ModSounds.WOK_STIR.get(),false);sync();
            CookeryStats.onStir(player);
            return;
        }
        if(phase!=Phase.STAGE_2||!stageOneStirred||stageTwoStirred){
            cosmeticToss();
            if(phase==Phase.STAGE_1&&phaseElapsedTicks<phaseDurationTicks)hint(player,"not_ready_stir");
            return;
        }
        var setup=WokRuntime.setup(level.getServer());if(setup.isEmpty()){cosmeticToss();return;}
        var copy=ingredients();
        var match=setup.get().stageTwo().apply(copy.subList(0,stageOneIngredientCount),copy.subList(stageOneIngredientCount,copy.size()));
        if(match.isEmpty()){cosmeticToss();hint(player,hasNonIngredient()?"non_ingredient":"stage_two_mismatch");return;}
        recipeId=match.get().recipe();result=match.get().result();
        remainders.clear();for(var input:ingredients){var remainder=RoastingFuel.remainder(input);if(!remainder.isEmpty())remainders.add(remainder);}
        if (!player.getUUID().equals(chef)) chef = null;
        cookedWithoutBook &= player instanceof ServerPlayer sp && !hasCookbook(sp);
        stageTwoStirred=true;phaseElapsedTicks=0;setChanged();
        int fortune=fortuneLevel(player.getItemInHand(hand));
        bonusPortion=fortune>0&&level.random.nextDouble()<Math.min(3,fortune)*.05D;
        if(bonusPortion&&level instanceof ServerLevel server)server.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1F,.82F,.25F),1F),worldPosition.getX()+.5,worldPosition.getY()+.28,worldPosition.getZ()+.5,10,.22,.08,.22,0);
        player.getItemInHand(hand).hurtAndBreak(1,player,net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));lastTossFeedbackTick=level.getGameTime();triggerStirVisual();feedback(ModSounds.WOK_STIR.get(),false);sync();
        CookeryStats.onStir(player);
        // This interaction only locks/starts stage two. Its timer can advance only on subsequent ticks.
    }

    /** Fire Aspect lets the spatula light the wok when it holds oil and a complete stage-one batch. */
    private boolean trySelfIgnite(Player player,InteractionHand hand){
        if(level==null||level.isClientSide||heated())return false;
        var held=player.getItemInHand(hand);
        if(!held.is(ModItems.WOK_SPATULA.get()))return false;
        int fire=fireAspectLevel(held);
        if(fire<=0)return false;
        if(phase==Phase.IDLE){
            var setup=WokRuntime.setup(level.getServer());if(setup.isEmpty())return false;
            var p=setup.get().parameters();
            if(ingredients.isEmpty()||oilCharges<p.chargesPerBatch()||!setup.get().stageOne().test(ingredients()))return false;
            batchParameters=p;stageOneIngredientCount=ingredients.size();stageOneStirred=stageTwoStirred=false;
            recipeId=null;result=ItemStack.EMPTY;remainders.clear();bonusPortion=false;
            oilCharges-=p.chargesPerBatch();reservedOil=p.chargesPerBatch();
            externalHeatSeen=false;selfHeated=true;firstStageMismatch=false;
            enter(Phase.STAGE_1,p.stageOneTicks());setChanged();
        }else if(batchParameters!=null&&(phase==Phase.STAGE_1||phase==Phase.STAGE_2)
                &&reservedOil==batchParameters.chargesPerBatch()&&!ingredients.isEmpty()){
            selfHeated=true;
            setChanged();
        }else return false;
        held.hurtAndBreak(fire>=2?1:2,player,net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
        level.playSound(null,worldPosition,SoundEvents.FLINTANDSTEEL_USE,SoundSource.BLOCKS,.9F,1.1F);
        if(level instanceof ServerLevel server)server.sendParticles(ParticleTypes.FLAME,worldPosition.getX()+.5,worldPosition.getY()+.18,worldPosition.getZ()+.5,8,.18,.05,.18,.01);
        hint(player,"self_ignite");sync();
        return true;
    }
    private int enchantLevel(ItemStack stack,ResourceKey<Enchantment> enchantment){
        if(level==null)return 0;
        return EnchantmentHelper.getItemEnchantmentLevel(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment),stack);
    }
    private int fireAspectLevel(ItemStack stack){return enchantLevel(stack,Enchantments.FIRE_ASPECT);}
    private int fortuneLevel(ItemStack stack){return enchantLevel(stack,Enchantments.FORTUNE);}

    // Existing placements have no handle flags. Recheck once per load, including after structure placement.
    private boolean handlesChecked;

    public static void tick(Level level,BlockPos pos,BlockState state,WokBlockEntity wok){
        if(!wok.live())return;
        if (!wok.handlesChecked) {
            wok.handlesChecked = true;
            BlockState adjusted = WokBlock.withHandles(state, level, pos);
            if (adjusted != state) level.setBlock(pos, adjusted, 2);
        }
        if(wok.phase==Phase.IDLE&&wok.ingredients.isEmpty())return;
        boolean external=WokHeat.present(level,pos);
        if(external&&!wok.externalHeatSeen&&wok.batchParameters!=null&&(wok.phase==Phase.STAGE_1||wok.phase==Phase.STAGE_2)){
            wok.externalHeatSeen=true;
            wok.setChanged();
        }
        boolean heated=external||wok.selfHeated;
        if(!heated)return;
        if(wok.phase==Phase.IDLE){
            var generation=level.getRecipeManager().getRecipes();var override=WokRuntime.override(level.getServer());
            if(wok.firstStageMismatch&&wok.checkedRecipes==generation&&wok.checkedSetup==override)return;
            var setup=WokRuntime.setup(level.getServer());if(setup.isEmpty())return;
            var p=setup.get().parameters();
            if(wok.oilCharges<p.chargesPerBatch())return;
            if(!setup.get().stageOne().test(wok.ingredients())){
                wok.firstStageMismatch=true;wok.checkedRecipes=generation;wok.checkedSetup=override;return;
            }
            wok.batchParameters=p;wok.stageOneIngredientCount=wok.ingredients.size();wok.stageOneStirred=wok.stageTwoStirred=false;
            wok.recipeId=null;wok.result=ItemStack.EMPTY;wok.remainders.clear();wok.oilCharges-=p.chargesPerBatch();wok.reservedOil=p.chargesPerBatch();
            wok.externalHeatSeen=external;wok.bonusPortion=false;
            wok.enter(Phase.STAGE_1,p.stageOneTicks());wok.sync();return;
        }
        if(wok.batchParameters==null||wok.phase==Phase.BURNT||wok.phaseDurationTicks<=0)return;
        if(wok.phase==Phase.STAGE_2&&!wok.stageTwoStirred)return;
        if(wok.phase==Phase.STAGE_1&&wok.phaseElapsedTicks>=wok.phaseDurationTicks)return;
        if(wok.phaseElapsedTicks<wok.phaseDurationTicks)wok.phaseElapsedTicks++;
        wok.setChanged();
        if(wok.phaseElapsedTicks<wok.phaseDurationTicks)return;
        switch(wok.phase){
            case STAGE_1 -> {wok.sync();wok.feedback(ModSounds.WOK_STAGE_READY.get(),false);} // Wait for the first deliberate stir.
            case STAGE_2 -> {
                if(!wok.stageOneStirred||!wok.stageTwoStirred||wok.result.isEmpty())return;
                var returns=wok.remainders.stream().map(ItemStack::copy).toList();
                wok.remainders.clear();wok.ingredients.clear();wok.stageOneIngredientCount=0;wok.reservedOil=0;
                wok.enter(Phase.DONE,wok.batchParameters.safeTicks());wok.sync();returns.forEach(wok::drop);wok.feedback(ModSounds.WOK_DISH_READY.get(),false);
                if (wok.chef != null && !wok.result.is(ModItems.BURNT_MESS.get())) {
                    CookbookStudy.finish(level, wok.chef, wok.result);
                    var cook = level.getServer().getPlayerList().getPlayer(wok.chef);
                    if (cook != null) {
                        awardWokHei(cook);
                        if (wok.selfHeated && !wok.externalHeatSeen) CookeryCompletion.award(cook, "self_heated_wok");
                    }
                }
            }
            case DONE -> {wok.enter(Phase.OVERCOOKING,wok.batchParameters.overcookTicks());wok.sync();}
            case OVERCOOKING -> {
                wok.result=ItemStack.EMPTY;wok.bonusPortion=false;wok.selfHeated=false;wok.externalHeatSeen=false;wok.enter(Phase.BURNT,0);wok.sync();wok.feedback(ModSounds.WOK_BURNT.get(),true);
                if (wok.chef != null) {
                    CookeryStats.onBurnt(level, wok.chef);
                    CookeryCompletion.award(level.getServer().getPlayerList().getPlayer(wok.chef),
                        "burnt_taboo", "has_burnt_mess");
                }
            }
            default -> {}
        }
    }
    private void enter(Phase next,long duration){phase=next;phaseElapsedTicks=0;phaseDurationTicks=duration;setChanged();}
    private void feedback(SoundEvent sound,boolean smoke){
        float volume=sound==ModSounds.WOK_STIR.get()?0.95F:(sound==ModSounds.WOK_STAGE_READY.get()||sound==ModSounds.WOK_DISH_READY.get()||sound==ModSounds.WOK_BURNT.get()||sound==ModSounds.WOK_OVERCOOK.get()?0.90F:0.65F);
        float pitch=sound==ModSounds.WOK_STIR.get()?(0.95F+level.random.nextFloat()*0.10F):1.0F;
        level.playSound(null,worldPosition,sound,SoundSource.BLOCKS,volume,pitch);
        if(level instanceof ServerLevel server){
            int count=smoke?7:(sound==ModSounds.WOK_STIR.get()?3:(sound==ModSounds.WOK_DISH_READY.get()?2:0));
            if (sound == SoundEvents.ITEM_PICKUP && heated() && oilForDrop() > 0) count = 2;
            if (sound == ModSounds.WOK_DISH_READY.get()) count = 5;
            if(count>0)server.sendParticles(smoke?ParticleTypes.SMOKE:ParticleTypes.CLOUD,worldPosition.getX()+.5,worldPosition.getY()+.23,worldPosition.getZ()+.5,count,.12,.025,.12,smoke?.015:.005);
        }
    }
    private static boolean hasCookbook(ServerPlayer player){
        var book=ModItems.CANTONESE_COOKBOOK.get();
        var tattered=ModItems.TATTERED_COOKBOOK.get();
        if(player.containerMenu!=null&&(player.containerMenu.getCarried().is(book)||player.containerMenu.getCarried().is(tattered)))return true;
        var inv=player.getInventory();
        for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(book)||inv.getItem(i).is(tattered))return true;
        return false;
    }
    private static void awardWokHei(ServerPlayer player) {
        var adv = player.server.getAdvancements().get(ResourceLocation.parse("cantonesedelight:wok_hei"));
        if (adv != null) player.getAdvancements().award(adv, "cook_wok_dish");
    }
    private static void awardSelfTaughtChef(Player player){
        if(!(player instanceof ServerPlayer sp)||sp.server==null||sp.getAdvancements()==null||hasCookbook(sp))return;
        var adv=sp.server.getAdvancements().get(SELF_TAUGHT_CHEF);
        if(adv!=null)sp.getAdvancements().award(adv,"cook_without_cookbook");
    }
    private void give(Player player,ItemStack stack){if(!player.getInventory().add(stack))drop(stack);}
    private void drop(ItemStack stack){
        if(stack.isEmpty())return;var target=worldPosition; // Explicit fallback when no safe loaded neighbor exists.
        for(var direction:Direction.Plane.HORIZONTAL){var next=worldPosition.relative(direction);if(safeDropPosition(next)){target=next;break;}}
        var entity=new ItemEntity(level,target.getX()+.5,target.getY()+.65,target.getZ()+.5,stack.copy());entity.setDeltaMovement(0,.05,0);entity.setDefaultPickUpDelay();level.addFreshEntity(entity);
    }
    private boolean safeDropPosition(BlockPos pos){
        if(!LoadedChunks.contains(level,pos)||!LoadedChunks.contains(level,pos.below())||!level.isEmptyBlock(pos))return false;
        var floor=level.getBlockState(pos.below());
        return level.getFluidState(pos).isEmpty()&&!level.getFluidState(pos.below()).is(net.minecraft.tags.FluidTags.LAVA)
            &&!floor.is(net.minecraft.tags.BlockTags.FIRE)&&!floor.is(net.minecraft.world.level.block.Blocks.CACTUS)
            &&!floor.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)
            &&floor.isFaceSturdy(level,pos.below(),Direction.UP);
    }
    private void resetBatch(){
        chef = null;
        cookedWithoutBook = false;
        phase=Phase.IDLE;phaseElapsedTicks=phaseDurationTicks=0;stageOneStirred=stageTwoStirred=false;
        ingredients.clear();stageOneIngredientCount=0;recipeId=null;batchParameters=null;reservedOil=0;result=ItemStack.EMPTY;remainders.clear();
        selfHeated=externalHeatSeen=bonusPortion=false;
    }
    /** Oil is retained on the single dropped Wok, including unconsumed escrow for an interrupted batch. */
    public int oilForDrop(){return contentsReleased?removalOil:(int)Math.min(Integer.MAX_VALUE,(long)oilCharges+reservedOil);}
    public void restorePlacedOil(int charges){if(live()&&phase==Phase.IDLE&&ingredients.isEmpty()){oilCharges=Math.max(0,charges);setChanged();sync();}}
    public void releaseOnRemoval(){
        if(level==null||level.isClientSide||contentsReleased)return;
        var returns=new ArrayList<ItemStack>();
        if(phase==Phase.IDLE||phase==Phase.STAGE_1||phase==Phase.STAGE_2)ingredients.forEach(s->returns.add(s.copy()));
        else if(phase==Phase.BURNT)returns.add(new ItemStack(ModItems.BURNT_MESS.get()));
        else if(!result.isEmpty()){var dropped=result.copy();if(bonusPortion)dropped.setCount(2);returns.add(dropped);}
        removalOil=oilForDrop();contentsReleased=true;resetBatch();oilCharges=0;setChanged();returns.forEach(this::drop);
    }

    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);tag.putInt("WokDataVersion",2);tag.putString("Phase",phase.serializedName());
        tag.putLong("PhaseElapsedTicks",phaseElapsedTicks);tag.putLong("PhaseDurationTicks",phaseDurationTicks);tag.putInt("OilCharges",oilCharges);
        if (chef != null) {
            tag.putUUID("Chef", chef);
            tag.putBoolean("CookedWithoutBook", cookedWithoutBook);
        }
        tag.putBoolean("StageOneStirred",stageOneStirred);tag.putBoolean("StageTwoStirred",stageTwoStirred);
        var list=new ListTag();ingredients.forEach(s->list.add(s.save(lookup)));tag.put("Ingredients",list);tag.putInt("StageOneIngredientCount",stageOneIngredientCount);
        if(recipeId!=null)tag.putString("Recipe",recipeId.toString());
        if(batchParameters!=null)tag.put("BatchParameters",batchParameters.save());tag.putInt("ReservedOil",reservedOil);
        if(!result.isEmpty())tag.put("Result",result.save(lookup));var rest=new ListTag();remainders.forEach(s->rest.add(s.save(lookup)));tag.put("Remainders",rest);
        tag.putBoolean("SelfHeated",selfHeated);tag.putBoolean("ExternalHeatSeen",externalHeatSeen);tag.putBoolean("BonusPortion",bonusPortion);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);phase=Phase.parse(tag.getString("Phase"));phaseElapsedTicks=Math.max(0L,tag.getLong("PhaseElapsedTicks"));phaseDurationTicks=Math.max(0L,tag.getLong("PhaseDurationTicks"));
        oilCharges=Math.max(0,tag.getInt("OilCharges"));stageOneStirred=tag.getBoolean("StageOneStirred");stageTwoStirred=tag.getBoolean("StageTwoStirred");
        chef = stageOneStirred && tag.hasUUID("Chef") ? tag.getUUID("Chef") : null;
        cookedWithoutBook = chef != null && tag.getBoolean("CookedWithoutBook");
        ingredients.clear();for(var entry:tag.getList("Ingredients",Tag.TAG_COMPOUND))ItemStack.parse(lookup,entry).ifPresent(ingredients::add);
        stageOneIngredientCount=Math.clamp(tag.getInt("StageOneIngredientCount"),0,ingredients.size());String recipe=tag.getString("Recipe");recipeId=recipe.isEmpty()?null:ResourceLocation.tryParse(recipe);
        batchParameters=tag.contains("BatchParameters",Tag.TAG_COMPOUND)?WokParameters.load(tag.getCompound("BatchParameters")):null;
        reservedOil=Math.max(0,tag.getInt("ReservedOil"));result=ItemStack.parseOptional(lookup,tag.getCompound("Result"));
        remainders.clear();for(var entry:tag.getList("Remainders",Tag.TAG_COMPOUND))ItemStack.parse(lookup,entry).ifPresent(remainders::add);
        selfHeated=tag.getBoolean("SelfHeated");
        // Only a known, exclusively self-heated batch qualifies after a reload.
        externalHeatSeen=!selfHeated||!tag.contains("ExternalHeatSeen",Tag.TAG_BYTE)||tag.getBoolean("ExternalHeatSeen");
        bonusPortion=tag.getBoolean("BonusPortion");
        boolean terminal=phase==Phase.DONE||phase==Phase.OVERCOOKING;
        boolean active=phase==Phase.STAGE_1||phase==Phase.STAGE_2;
        boolean validActive=batchParameters!=null&&phaseDurationTicks==(phase==Phase.STAGE_1?batchParameters.stageOneTicks():batchParameters.stageTwoTicks())
            &&tag.contains("PhaseElapsedTicks",Tag.TAG_LONG)&&phaseElapsedTicks==tag.getLong("PhaseElapsedTicks")&&phaseElapsedTicks<=phaseDurationTicks
            &&stageOneIngredientCount>0&&tag.getInt("StageOneIngredientCount")==stageOneIngredientCount&&ingredients.size()<=16
            &&ingredients.stream().allMatch(stack->stack.getCount()==1)&&reservedOil==batchParameters.chargesPerBatch()
            &&(phase==Phase.STAGE_1?!stageOneStirred&&!stageTwoStirred:stageOneStirred)
            &&(!stageTwoStirred||recipeId!=null&&result.getCount()==1);
        if(active&&stageTwoStirred){
            var expected=ingredients.stream().map(RoastingFuel::remainder).filter(st->!st.isEmpty()).toList();
            validActive&=expected.size()==remainders.size();
            for(int i=0;validActive&&i<expected.size();i++)validActive=ItemStack.matches(expected.get(i),remainders.get(i));
        }
        if(active&&!validActive||terminal&&(!ingredients.isEmpty()||result.getCount()!=1)
            ||phase==Phase.BURNT&&(batchParameters==null||!ingredients.isEmpty())||phase==Phase.IDLE){
            var physical=new ArrayList<>(ingredients);
            int refundable=Math.min(reservedOil,batchParameters==null?WokParameters.RELEASE.chargesPerBatch():batchParameters.chargesPerBatch());
            oilCharges=(int)Math.min(Integer.MAX_VALUE,(long)oilCharges+refundable);
            resetBatch();ingredients.addAll(physical);
        }else if(terminal){reservedOil=0;remainders.clear();}
        if(batchParameters==null||phase==Phase.IDLE||phase==Phase.BURNT){selfHeated=false;externalHeatSeen=false;bonusPortion=false;}
        else bonusPortion&=stageTwoStirred;
        firstStageMismatch=false;checkedSetup=checkedRecipes=null;
        contentsReleased=false;removalOil=0;
        // Client updates arrive through loadAdditional. Never expose live inventory to the renderer.
        if (level == null || level.isClientSide) {
            renderIngredients = ingredients();
            renderResult = displayResult();
        }
    }
    @Override public boolean triggerEvent(int id,int type){
        if(id==1){
            if(level!=null&&level.isClientSide){clientStirTick=level.getGameTime();clientStirCount++;}
            return true;
        }
        return super.triggerEvent(id,type);
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){
        var tag=new CompoundTag();
        saveAdditional(tag,lookup);
        tag.remove("Chef");
        tag.remove("CookedWithoutBook");
        return tag;
    }
    @Override public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket(){
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }
}
