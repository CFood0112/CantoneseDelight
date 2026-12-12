package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity.Phase;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.*;
import java.util.List;

/** Only foundation registration, placement, breaking and storage. No Wok gameplay simulation. */
public final class Gate110Audit {
    private static final BlockPos POS = new BlockPos(16, 300, 16);
    private static final long ELAPSED = 2147483650L, DURATION = 2147483999L;
    private static void check(boolean condition, String message) { Gate1Audit.require(condition, "Gate11.0: " + message); }
    private static WokBlockEntity wok(ServerLevel level, BlockPos pos) {
        check(level.getBlockState(pos).is(ModBlocks.WOK.get()), "world contains Wok at " + pos);
        check(level.getBlockEntity(pos) instanceof WokBlockEntity, "registered BE created/restored");
        return (WokBlockEntity) level.getBlockEntity(pos);
    }
    private static void defaults(WokBlockEntity wok) {
        check(wok.phase()==Phase.IDLE && wok.phaseElapsedTicks()==0 && wok.phaseDurationTicks()==0 && wok.oilCharges()==0
            && !wok.stageOneStirred() && !wok.stageTwoStirred() && wok.ingredients().isEmpty()
            && wok.stageOneIngredientCount()==0 && wok.recipeId()==null, "empty foundation defaults preserved");
    }
    private static List<ItemStack> ingredients() {
        var apple = new ItemStack(Items.APPLE, 2);
        apple.set(DataComponents.CUSTOM_NAME, Component.literal("Wok storage fixture"));
        return List.of(apple, new ItemStack(Items.CARROT), new ItemStack(Items.APPLE));
    }
    private static CompoundTag fixture(ServerLevel level, Phase phase) {
        var tag = new CompoundTag();
        tag.putInt("WokDataVersion", 1); tag.putString("Phase", phase.serializedName());
        tag.putLong("PhaseElapsedTicks", ELAPSED); tag.putLong("PhaseDurationTicks", DURATION);
        tag.putInt("OilCharges", 7); tag.putBoolean("StageOneStirred", true); tag.putBoolean("StageTwoStirred", phase.ordinal()%2==0);
        var list = new ListTag(); ingredients().forEach(s->list.add(s.save(level.registryAccess()))); tag.put("Ingredients", list);
        tag.putInt("StageOneIngredientCount", 1); tag.putString("Recipe", "cantonesedelight:audit_unresolved_wok");
        return tag; // Artificial storage sentinels, not recipe/balance defaults or playable batches.
    }
    private static void stored(WokBlockEntity wok, Phase phase) {
        // The synthetic v1 snapshot has no batch parameters, carries stacked raw
        // inputs and cannot mint a result. V1 must normalize it, including after restart.
        check(wok.phase()==Phase.IDLE && wok.phaseElapsedTicks()==0 && wok.phaseDurationTicks()==0
            && wok.oilCharges()==7 && !wok.stageOneStirred() && !wok.stageTwoStirred()
            && wok.stageOneIngredientCount()==0 && wok.recipeId()==null && wok.displayResult().isEmpty(),
            "invalid legacy phase safely normalized without a result: " + phase);
        var actual=wok.ingredients(); var expected=ingredients();
        check(actual.size()==expected.size(), "ordered ingredient count preserved");
        for(int i=0;i<actual.size();i++) check(ItemStack.matches(actual.get(i),expected.get(i)), "ingredient order/count/components preserved index="+i);
        actual.getFirst().shrink(1); check(wok.ingredients().getFirst().getCount()==2, "getter cannot mutate stored ingredients");
    }
    public static void run(MinecraftServer server, String platform) {
        var level=server.overworld();
        check(ModItems.ids().size()==76 && BuiltInRegistries.ITEM.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==76, "76 unique Item IDs, spatula/burnt reused");
        check(BuiltInRegistries.BLOCK.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==20
            && BuiltInRegistries.BLOCK_ENTITY_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==7, "20 blocks /7 BE types");
        check(BuiltInRegistries.MENU.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==3
            && BuiltInRegistries.RECIPE_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==6
            && server.getRecipeManager().getRecipes().stream().filter(r->r.id().getNamespace().equals("cantonesedelight")).count()==58, "3 menus, 6 recipe types and 58 recipes");
        check(((BlockItem)ModItems.WOK.get()).getBlock()==ModBlocks.WOK.get() && ModBlockEntities.WOK.get().isValid(ModBlocks.WOK.get().defaultBlockState()), "Wok item/block/BE registry links");
        check(BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:wok_spatula"))==ModItems.WOK_SPATULA.get()
            && BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:burnt_mess"))==ModItems.BURNT_MESS.get(), "existing item registry links");
        boolean reload=Boolean.getBoolean("cantonesedelight.gate110Reload");
        level.getChunk(POS);
        if(!reload) {
            level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState()); level.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());
            var player=(ServerPlayer)Gate2ContentAudit.actor(level); player.setPos(16.5,300,18.5);
            var held=new ItemStack(ModItems.WOK.get(),2); player.setItemInHand(InteractionHand.MAIN_HAND,held);
            var hit=new BlockHitResult(Vec3.atBottomCenterOf(POS),Direction.UP,POS.below(),false);
            check(held.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit)).consumesAction() && held.getCount()==1, "actual BlockItem placement consumes one");
            var be=wok(level,POS); defaults(be);
            defaults((WokBlockEntity)BlockEntity.loadStatic(POS,be.getBlockState(),be.saveWithFullMetadata(server.registryAccess()),server.registryAccess()));
            check(((EntityBlock)ModBlocks.WOK.get()).getTicker(level,be.getBlockState(),ModBlockEntities.WOK.get())!=null, "registered server cooking ticker");
            check(!net.minecraft.world.Container.class.isInstance(be) && !net.minecraft.world.MenuProvider.class.isInstance(be), "no Container/Menu provider");
            var box=new AABB(POS).inflate(2); level.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);
            player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_PICKAXE));
            check(player.gameMode.destroyBlock(POS), "survival pickaxe breaks Wok");
            check(level.getBlockEntity(POS)==null && Gate2ContentAudit.drops(level,box,ModItems.WOK.get())==1, "BE removed and exactly one Wok dropped");
            level.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);
            level.setBlockAndUpdate(POS,ModBlocks.WOK.get().defaultBlockState()); defaults(wok(level,POS));
            for(var phase:Phase.values()) {
                var pos=POS.offset(phase.ordinal()+2,0,0); level.setBlockAndUpdate(pos,ModBlocks.WOK.get().defaultBlockState()); var state=wok(level,pos);
                state.loadCustomOnly(fixture(level,phase),server.registryAccess()); state.setChanged(); stored(state,phase);
                var reconstructed=(WokBlockEntity)BlockEntity.loadStatic(pos,state.getBlockState(),state.saveWithFullMetadata(server.registryAccess()),server.registryAccess());
                check(reconstructed!=null,"registered NBT factory reload"); stored(reconstructed,phase);
            }
        } else {
            defaults(wok(level,POS));
            for(var phase:Phase.values()) stored(wok(level,POS.offset(phase.ordinal()+2,0,0)),phase);
        }
        Gate1Audit.passed=true;
        CantoneseDelight.LOGGER.info("GATE110 {} SUCCESS platform={}",reload?"DISK RELOAD":"FOUNDATION SAVE",platform);
        // Outer audit runner performs a normal server shutdown/save; next invocation reads that world.
    }
}
