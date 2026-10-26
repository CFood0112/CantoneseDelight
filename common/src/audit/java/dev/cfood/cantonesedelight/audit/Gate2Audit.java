package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class Gate2Audit {
    static ResourceLocation id(String value) { return ResourceLocation.parse(value); }
    static void check(boolean value, String message) { Gate1Audit.require(value, "Gate 2: " + message); }
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void run(MinecraftServer server, String platform) throws Exception {
        Set<String> actual = BuiltInRegistries.ITEM.keySet().stream().filter(k -> k.getNamespace().equals("cantonesedelight"))
            .map(ResourceLocation::getPath).collect(Collectors.toSet());
        check(actual.equals(ModItems.ids()) && actual.size() == 44, "42 independent items including two Gate 7 post-adjustment meats, plus two machine BlockItems");
        var knives = BuiltInRegistries.ITEM.stream().filter(item -> new ItemStack(item).is(
            TagKey.create(Registries.ITEM, id("c:tools/knife")))).toList();
        check(knives.size() == 5, "five actual FD knife variants loaded");
        var constructor = Class.forName("vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput")
            .getConstructor(ItemStack.class, ItemStack.class);
        for (String source : List.of("minecraft:potato", "cantonesedelight:shrimp", "farmersdelight:bacon")) {
            for (var knife : knives) {
                RecipeInput input = (RecipeInput) constructor.newInstance(new ItemStack(BuiltInRegistries.ITEM.get(id(source))), new ItemStack(knife));
                var collisions = server.getRecipeManager().getRecipes().stream().filter(h ->
                    !h.id().getNamespace().equals("cantonesedelight") && h.value().getType() == BuiltInRegistries.RECIPE_TYPE.get(id("farmersdelight:cutting"))
                    && ((Recipe) h.value()).matches(input, server.overworld())).map(h -> h.id().toString()).toList();
                check(collisions.isEmpty(), "no upstream cutting conflict: " + source + " / " + BuiltInRegistries.ITEM.getKey(knife));
            }
        }
        CantoneseDelight.LOGGER.info("GATE2 PREFLIGHT SUCCESS platform={}", platform);
        if (!Boolean.getBoolean("cantonesedelight.gate2Preflight")) verifyContent(server, platform);
    }
    private static void verifyContent(MinecraftServer server, String platform) throws Exception {
        Gate2ContentAudit.run(server, platform);
    }
}
