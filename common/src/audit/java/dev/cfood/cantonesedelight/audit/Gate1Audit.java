package dev.cfood.cantonesedelight.audit;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import java.util.ArrayList;

/** Only compiled with -Pgate1Audit; probes do not register gameplay content. */
public final class Gate1Audit {
    public static boolean passed;
    public static void exitAfterServerThread() {
        Thread serverThread = Thread.currentThread();
        new Thread(() -> {
            try {
                serverThread.join();
                System.exit(passed ? 0 : 1);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        }, "gate1-audit-exit").start();
    }
    private static ResourceLocation fd(String path) { return ResourceLocation.fromNamespaceAndPath("farmersdelight", path); }
    public static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("GATE1 FAIL: " + message);
        CantoneseDelight.LOGGER.info("GATE1 PASS: {}", message);
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void run(MinecraftServer server, String platform) {
        try {
            if(Boolean.getBoolean("cantonesedelight.outlineAudit")){OutlineShapeAudit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.oilPressBatchAudit")){OilPressBatchAudit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.modelBehaviorAudit")){ModelBehaviorAudit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.soundParticleAudit")){SoundParticleAudit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.twoBlockOvenAudit")){TwoBlockOvenAudit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate14ax3Audit")){Gate14AX3Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.redteamAudit")){RedTeamAudit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate140Audit")){Gate140Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate1401Audit")){Gate1401Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate131Audit")){Gate131Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate130Audit")){Gate130Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate121Audit")){Gate121Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate120Audit")){Gate120Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate112Audit")){Gate112Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate111Audit")){Gate111Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate110Audit")){Gate110Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate10Audit")){Gate10Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate9Audit")){Gate9Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate81Audit")){Gate81Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate8Audit")){Gate8Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gooseMeatAudit")){GooseMeatAudit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate7Audit")){Gate7Audit.run(server,platform);return;}
            if(Boolean.getBoolean("cantonesedelight.gate6Audit")){Gate6Audit.run(server,platform);return;}
            if (Boolean.getBoolean("cantonesedelight.gate5Audit")) {Gate5Audit.run(server,platform);return;}
            if (Boolean.getBoolean("cantonesedelight.gate4Audit")) {
                Gate4Audit.run(server,platform);
                return;
            }
            if (Boolean.getBoolean("cantonesedelight.gate3Audit")) {
                Gate3Audit.run(server, platform);
                passed = true;
                return;
            }
            if (Boolean.getBoolean("cantonesedelight.gate2Preflight") || Boolean.getBoolean("cantonesedelight.gate2Audit")) {
                Gate2Audit.run(server, platform);
                passed = true;
                return;
            }
            require(Runtime.version().feature() == 21, "Java 21 on " + platform);
            for (String path : List.of("rice", "raw_pasta", "onion", "tomato_sauce", "iron_knife")) {
                require(BuiltInRegistries.ITEM.containsKey(fd(path)), "FD item " + path);
            }
            for (String path : List.of("stove", "cooking_pot", "cutting_board")) {
                require(BuiltInRegistries.BLOCK.containsKey(fd(path)), "FD block " + path);
            }
            for (String path : List.of("cooking", "cutting")) {
                require(BuiltInRegistries.RECIPE_TYPE.containsKey(fd(path)), "FD recipe type " + path);
                require(BuiltInRegistries.RECIPE_SERIALIZER.containsKey(fd(path)), "FD recipe serializer " + path);
            }
            require(BuiltInRegistries.BLOCK.get(fd("stove")).defaultBlockState().is(TagKey.create(Registries.BLOCK, fd("heat_sources"))), "Stove heat tag loaded");
            require(new ItemStack(BuiltInRegistries.ITEM.get(fd("iron_knife"))).is(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "tools/knife"))), "FD knife belongs to c:tools/knife");
            require(Blocks.CAMPFIRE.defaultBlockState().is(TagKey.create(Registries.BLOCK, fd("heat_sources"))), "Campfire heat tag loaded");
            require(Blocks.HOPPER.defaultBlockState().is(TagKey.create(Registries.BLOCK, fd("heat_conductors"))), "Hopper heat conductor tag loaded");
            Item sauce = BuiltInRegistries.ITEM.get(fd("tomato_sauce"));
            require(sauce.getCraftingRemainingItem() == Items.BOWL, "FD tomato sauce returns bowl");
            require(Items.HONEY_BOTTLE.getCraftingRemainingItem() == Items.GLASS_BOTTLE, "Vanilla bottled-item remainder is glass bottle");
            RecipeHolder<?> pork = server.getRecipeManager().byKey(fd("cutting/porkchop")).orElseThrow();
            require(pork.value().getResultItem(server.registryAccess()).is(BuiltInRegistries.ITEM.get(fd("bacon"))), "Existing pork cutting result is bacon");
            require(pork.value().getResultItem(server.registryAccess()).getCount() == 2, "Existing pork cutting result count is two");
            if (Boolean.getBoolean("cantonesedelight.mincedPorkAudit")) {
                MincedPorkAudit.run(server, platform);
                passed = true;
                return;
            }
            if (Boolean.getBoolean("cantonesedelight.baconPreflight")) {
                Class<?> baconInputClass = Class.forName("vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput");
                var knifeTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "tools/knife"));
                var knives = BuiltInRegistries.ITEM.stream().filter(item -> new ItemStack(item).is(knifeTag)).toList();
                require(!knives.isEmpty(), "Bacon preflight has real tagged knives");
                int cuttingCount = 0;
                for (var holder : server.getRecipeManager().getRecipes()) {
                    if (holder.value().getType() != BuiltInRegistries.RECIPE_TYPE.get(fd("cutting"))) continue;
                    if (holder.id().getNamespace().equals(CantoneseDelight.MOD_ID)) continue;
                    cuttingCount++;
                    for (Item knife : knives) {
                        RecipeInput probe = (RecipeInput) baconInputClass.getConstructor(ItemStack.class, ItemStack.class).newInstance(
                            new ItemStack(BuiltInRegistries.ITEM.get(fd("bacon"))), new ItemStack(knife));
                        if (((Recipe) holder.value()).matches(probe, server.overworld())) {
                            throw new IllegalStateException("Bacon collision: " + holder.id() + " / " + BuiltInRegistries.ITEM.getKey(knife));
                        }
                    }
                }
                CantoneseDelight.LOGGER.info("BACON PREFLIGHT SUCCESS platform={} cuttingRecipes={} taggedKnives={}", platform, cuttingCount, knives.size());
                passed = true;
                return;
            }
            var ops = RegistryOps.create(JsonOps.INSTANCE, server.registryAccess());
            for (String type : List.of("cutting", "cooking")) {
                Recipe recipe = server.getRecipeManager().getRecipes().stream().map(RecipeHolder::value)
                    .filter(r -> r.getType() == BuiltInRegistries.RECIPE_TYPE.get(fd(type))).findFirst().orElseThrow();
                var codec = recipe.getSerializer().codec().codec();
                JsonElement json = (JsonElement) codec.encodeStart(ops, recipe).getOrThrow();
                Recipe decoded = (Recipe) codec.parse(ops, json).getOrThrow();
                require(decoded.getResultItem(server.registryAccess()).getItem() == recipe.getResultItem(server.registryAccess()).getItem(), "FD " + type + " JSON codec round-trip");
            }
            // A temporary in-memory duplicate, using sugar as a proxy result. No gameplay recipe is installed.
            Recipe original = pork.value();
            var cuttingCodec = original.getSerializer().codec().codec();
            var duplicateJson = ((JsonElement) cuttingCodec.encodeStart(ops, original).getOrThrow()).getAsJsonObject();
            duplicateJson.getAsJsonArray("result").get(0).getAsJsonObject().getAsJsonObject("item").addProperty("id", "minecraft:sugar");
            Recipe duplicate = (Recipe) cuttingCodec.parse(ops, duplicateJson).getOrThrow();
            Class<?> inputClass = Class.forName("vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput");
            RecipeInput input = (RecipeInput) inputClass.getConstructor(ItemStack.class, ItemStack.class).newInstance(
                new ItemStack(Items.PORKCHOP), new ItemStack(BuiltInRegistries.ITEM.get(fd("iron_knife"))));
            require(original.matches(input, server.overworld()) && duplicate.matches(input, server.overworld()), "Two distinct cutting results accept identical pork and knife");
            var duplicateHolder = new RecipeHolder(ResourceLocation.fromNamespaceAndPath("gate1audit", "duplicate_pork"), duplicate);
            RecipeManager isolated = new RecipeManager(server.registryAccess());
            isolated.replaceRecipes(List.of(pork, duplicateHolder));
            RecipeHolder<?> selected = (RecipeHolder<?>) isolated.getRecipeFor((RecipeType) original.getType(), input, server.overworld()).orElseThrow();
            CantoneseDelight.LOGGER.info("GATE1 CUTTING CONFLICT: two matching recipes; single lookup selected {}", selected.id());
            runContainerProbes(server, ops);
            require(BuiltInRegistries.ITEM.keySet().stream().filter(id -> id.getNamespace().equals(CantoneseDelight.MOD_ID))
                .map(ResourceLocation::getPath).collect(java.util.stream.Collectors.toSet())
                .equals(dev.cfood.cantonesedelight.registry.ModItems.ids()), "Only owner-approved items are registered");
            CantoneseDelight.LOGGER.info("GATE1 SERVER AUDIT SUCCESS platform={}", platform);
            passed = true;
        } catch (Throwable failure) {
            CantoneseDelight.LOGGER.error("GATE1 SERVER AUDIT FAILED platform=" + platform, failure);
        } finally {
            if (Boolean.getBoolean("cantonesedelight.auditStop") && !TwoBlockOvenAudit.pending && !Gate131Audit.pending && !Gate130Audit.pending && !Gate121Audit.pending && !Gate120Audit.pending && !Gate112Audit.pending && !Gate111Audit.pending && !Gate4Audit.pending && !Gate5Audit.pending && !Gate6Audit.pending && !Gate7Audit.pending && !GooseMeatAudit.pending && !Gate8Audit.pending && !Gate81Audit.pending && !Gate9Audit.pending && !Gate10Audit.pending) server.halt(false);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void runContainerProbes(MinecraftServer server, RegistryOps<JsonElement> ops) throws Exception {
        var manager = server.getRecipeManager();
        var originalRecipes = new ArrayList<RecipeHolder<?>>(manager.getRecipes());
        var level = server.overworld();
        var pos = new BlockPos(0, 100, 0);
        var oldBlock = level.getBlockState(pos);
        var oldBelow = level.getBlockState(pos.below());
        var box = new AABB(pos).inflate(3);
        try {
            Recipe smelting = originalRecipes.stream().map(RecipeHolder::value).filter(r -> r.getType() == RecipeType.SMELTING).findFirst().orElseThrow();
            var codec = smelting.getSerializer().codec().codec();
            var json = ((JsonElement) codec.encodeStart(ops, smelting).getOrThrow()).getAsJsonObject();
            var ingredient = new com.google.gson.JsonObject();
            ingredient.addProperty("item", "minecraft:honey_bottle");
            json.add("ingredient", ingredient);
            var result = new com.google.gson.JsonObject();
            result.addProperty("id", "minecraft:sugar");
            result.addProperty("count", 1);
            json.add("result", result);
            json.addProperty("cookingtime", 2);
            Recipe proxySmelting = (Recipe) codec.parse(ops, json).getOrThrow();
            var temporaryRecipes = new ArrayList<RecipeHolder<?>>(originalRecipes);
            temporaryRecipes.add(new RecipeHolder(ResourceLocation.fromNamespaceAndPath("gate1audit", "bottle_smelting"), proxySmelting));
            manager.replaceRecipes(temporaryRecipes);
            for (boolean hook : List.of(false, true)) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(pos, Blocks.FURNACE.defaultBlockState());
                var furnace = (AbstractFurnaceBlockEntity) level.getBlockEntity(pos);
                furnace.setItem(0, new ItemStack(Items.HONEY_BOTTLE, 2));
                furnace.setItem(1, new ItemStack(Items.COAL));
                FurnaceProbe.enabled = hook;
                int before = level.getEntitiesOfClass(ItemEntity.class, box).stream().filter(e -> e.getItem().is(Items.GLASS_BOTTLE)).mapToInt(e -> e.getItem().getCount()).sum();
                for (int tick = 0; tick < 8; tick++) AbstractFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), furnace);
                int after = level.getEntitiesOfClass(ItemEntity.class, box).stream().filter(e -> e.getItem().is(Items.GLASS_BOTTLE)).mapToInt(e -> e.getItem().getCount()).sum();
                require(furnace.getItem(2).is(Items.SUGAR) && furnace.getItem(2).getCount() == 2, "Proxy furnace completes two bottled inputs hook=" + hook);
                require(after - before == (hook ? 2 : 0), "Proxy furnace bottle return hook=" + hook);
            }
            FurnaceProbe.enabled = false;
            Recipe pot = originalRecipes.stream().map(RecipeHolder::value).filter(r -> r.getType() == BuiltInRegistries.RECIPE_TYPE.get(fd("cooking"))).findFirst().orElseThrow();
            var potCodec = pot.getSerializer().codec().codec();
            var potJson = ((JsonElement) potCodec.encodeStart(ops, pot).getOrThrow()).getAsJsonObject();
            var ingredients = new com.google.gson.JsonArray();
            ingredients.add(ingredient);
            potJson.add("ingredients", ingredients);
            potJson.add("result", result);
            potJson.remove("container");
            potJson.addProperty("cookingtime", 1);
            Recipe proxyPot = (Recipe) potCodec.parse(ops, potJson).getOrThrow();
            temporaryRecipes.add(new RecipeHolder(ResourceLocation.fromNamespaceAndPath("gate1audit", "bottle_pot"), proxyPot));
            manager.replaceRecipes(temporaryRecipes);
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
            var potBlock = BuiltInRegistries.BLOCK.get(fd("cooking_pot"));
            level.setBlockAndUpdate(pos, potBlock.defaultBlockState());
            var be = level.getBlockEntity(pos);
            Object inventory = be.getClass().getMethod("getInventory").invoke(be);
            var set = inventory.getClass().getMethod("setStackInSlot", int.class, ItemStack.class);
            set.setAccessible(true);
            set.invoke(inventory, 0, new ItemStack(Items.HONEY_BOTTLE));
            int before = level.getEntitiesOfClass(ItemEntity.class, box).stream().filter(e -> e.getItem().is(Items.GLASS_BOTTLE)).mapToInt(e -> e.getItem().getCount()).sum();
            var tickMethod = be.getClass().getMethod("cookingTick", net.minecraft.world.level.Level.class, BlockPos.class, net.minecraft.world.level.block.state.BlockState.class, be.getClass());
            for (int tick = 0; tick < 4; tick++) tickMethod.invoke(null, level, pos, level.getBlockState(pos), be);
            int after = level.getEntitiesOfClass(ItemEntity.class, box).stream().filter(e -> e.getItem().is(Items.GLASS_BOTTLE)).mapToInt(e -> e.getItem().getCount()).sum();
            require(after - before == 1, "FD Cooking Pot ejects one glass bottle for consumed bottled input");
        } finally {
            FurnaceProbe.enabled = false;
            manager.replaceRecipes(originalRecipes);
            level.setBlockAndUpdate(pos, oldBlock);
            level.setBlockAndUpdate(pos.below(), oldBelow);
            level.getEntitiesOfClass(ItemEntity.class, box).forEach(ItemEntity::discard);
        }
    }
}
