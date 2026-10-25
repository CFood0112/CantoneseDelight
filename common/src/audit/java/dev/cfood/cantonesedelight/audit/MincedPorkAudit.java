package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.HashSet;
import java.util.List;

/** Uses the real FD recipe manager, cached lookup and Cutting Board Block Entity on both Loaders. */
public final class MincedPorkAudit {
    private static ResourceLocation id(String namespace, String path) { return ResourceLocation.fromNamespaceAndPath(namespace, path); }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void run(MinecraftServer server, String platform) throws Exception {
        var level = server.overworld();
        var recipeId = id(CantoneseDelight.MOD_ID, "cutting/bacon");
        Item bacon = BuiltInRegistries.ITEM.get(id("farmersdelight", "bacon"));
        Item minced = BuiltInRegistries.ITEM.get(id(CantoneseDelight.MOD_ID, "minced_pork"));
        Gate1Audit.require(minced != Items.AIR, "Minced pork item registered");
        var type = BuiltInRegistries.RECIPE_TYPE.get(id("farmersdelight", "cutting"));
        var inputConstructor = Class.forName("vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput")
            .getConstructor(ItemStack.class, ItemStack.class);
        var knives = BuiltInRegistries.ITEM.stream().filter(item -> new ItemStack(item).is(
            TagKey.create(Registries.ITEM, id("c", "tools/knife")))).toList();
        Gate1Audit.require(!knives.isEmpty(), "Tagged knife set is nonempty");
        Recipe approved = server.getRecipeManager().byKey(recipeId).orElseThrow().value();
        Gate1Audit.require(approved.getResultItem(server.registryAccess()).is(minced)
            && approved.getResultItem(server.registryAccess()).getCount() == 2, "One bacon produces two minced pork");
        for (Item knife : knives) {
            RecipeInput input = (RecipeInput) inputConstructor.newInstance(new ItemStack(bacon), new ItemStack(knife));
            var matching = server.getRecipeManager().getRecipes().stream().filter(holder -> holder.value().getType() == type
                && ((Recipe) holder.value()).matches(input, level)).map(RecipeHolder::id).toList();
            Gate1Audit.require(matching.equals(List.of(recipeId)), "Unique bacon recipe for " + BuiltInRegistries.ITEM.getKey(knife));
            RecipeHolder<?> selected = (RecipeHolder<?>) server.getRecipeManager().getRecipeFor((RecipeType) type, input, level).orElseThrow();
            Gate1Audit.require(selected.id().equals(recipeId), "Live lookup selects approved bacon recipe");
            RecipeInput rawPork = (RecipeInput) inputConstructor.newInstance(new ItemStack(Items.PORKCHOP), new ItemStack(knife));
            Gate1Audit.require(!approved.matches(rawPork, level), "No direct raw-pork to minced-pork recipe");
        }
        for (Item wrongTool : List.of(Items.SHEARS, Items.WOODEN_SWORD, Items.AIR)) {
            RecipeInput input = (RecipeInput) inputConstructor.newInstance(new ItemStack(bacon), new ItemStack(wrongTool));
            Gate1Audit.require(!approved.matches(input, level), "Reject non-knife tool " + BuiltInRegistries.ITEM.getKey(wrongTool));
        }
        var pos = new BlockPos(16, 300, 16);
        var previous = level.getBlockState(pos);
        var previousSupport = level.getBlockState(pos.below());
        var box = new AABB(pos).inflate(3);
        var existing = new HashSet<>(level.getEntitiesOfClass(ItemEntity.class, box).stream().map(ItemEntity::getUUID).toList());
        try {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.get(id("farmersdelight", "cutting_board")).defaultBlockState());
            var board = level.getBlockEntity(pos);
            var add = board.getClass().getMethod("addItem", ItemStack.class);
            var process = board.getClass().getMethod("processStoredItemUsingTool", ItemStack.class, Player.class);
            var empty = board.getClass().getMethod("isEmpty");
            var stored = board.getClass().getMethod("getStoredItem");
            var knife = new ItemStack(BuiltInRegistries.ITEM.get(id("farmersdelight", "iron_knife")));
            Player actor = new Player(level, pos, 0, new GameProfile(UUID.fromString("00000000-0000-4000-8000-000000000002"), "MincedPorkAudit")) {
                public boolean isSpectator() { return false; }
                public boolean isCreative() { return false; }
            };
            add.invoke(board, new ItemStack(Items.PORKCHOP));
            Gate1Audit.require((boolean) process.invoke(board, knife, null), "FD board processes original raw pork");
            int baconCount = level.getEntitiesOfClass(ItemEntity.class, box).stream().filter(e -> e.getItem().is(bacon)).mapToInt(e -> e.getItem().getCount()).sum();
            Gate1Audit.require(baconCount == 2, "Unchanged FD board yields two bacon; observed=" + baconCount);
            actor.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(bacon, 2));
            Gate1Audit.require(level.getBlockEntity(pos) == board, "Cutting Board remains on valid solid support");
            level.getBlockState(pos).useItemOn(actor.getMainHandItem(), level, actor, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            Gate1Audit.require(actor.getMainHandItem().isEmpty() && ((ItemStack) stored.invoke(board)).getCount() == 2,
                "Preserved FD block interaction inserts the bacon stack without loss");
            for (int batch = 0; batch < 2; batch++) {
                int before = ((ItemStack) stored.invoke(board)).getCount();
                Gate1Audit.require(!(boolean) process.invoke(board, new ItemStack(Items.SHEARS), null)
                    && ((ItemStack) stored.invoke(board)).getCount() == before, "Wrong tool leaves bacon intact");
                Gate1Audit.require((boolean) process.invoke(board, knife, null)
                    && ((ItemStack) stored.invoke(board)).getCount() == before - 1, "Each FD cutting operation consumes exactly one bacon");
            }
            Gate1Audit.require((boolean) empty.invoke(board), "Board empties after two cutting operations");
            int mincedCount = level.getEntitiesOfClass(ItemEntity.class, box).stream().filter(e -> e.getItem().is(minced)).mapToInt(e -> e.getItem().getCount()).sum();
            Gate1Audit.require(mincedCount == 4, "Two bacon yield four minced pork through real cached board lookup");
            Gate1Audit.require(BuiltInRegistries.ITEM.keySet().stream().filter(key -> key.getNamespace().equals(CantoneseDelight.MOD_ID))
                .map(ResourceLocation::getPath).collect(java.util.stream.Collectors.toSet())
                .equals(dev.cfood.cantonesedelight.registry.ModItems.ids()), "Only owner-approved item registry exists");
        } finally {
            level.setBlockAndUpdate(pos, previous);
            level.setBlockAndUpdate(pos.below(), previousSupport);
            level.getEntitiesOfClass(ItemEntity.class, box).stream().filter(e -> !existing.contains(e.getUUID())).forEach(ItemEntity::discard);
        }
        CantoneseDelight.LOGGER.info("MINCED PORK AUDIT SUCCESS platform={} knives={}", platform, knives.size());
    }
}
