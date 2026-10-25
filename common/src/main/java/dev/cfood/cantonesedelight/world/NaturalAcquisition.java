package dev.cfood.cantonesedelight.world;

import dev.architectury.event.events.common.LootEvent;
import dev.architectury.registry.level.biome.BiomeModifications;
import dev.cfood.cantonesedelight.block.CropKind;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class NaturalAcquisition {
    public static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("cantonesedelight",path);}
    public static void init(){
        for(CropKind kind:CropKind.values()){
            var tag=TagKey.create(Registries.BIOME,id("has_"+kind.wildId));
            var placed=ResourceKey.create(Registries.PLACED_FEATURE,id(kind.wildId));
            BiomeModifications.addProperties(context->context.hasTag(tag), (context,properties)->
                properties.getGenerationProperties().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,placed));
        }
        LootEvent.MODIFY_LOOT_TABLE.register((key,context,builtin)->{
            if(builtin&&key.equals(BuiltInLootTables.FISHING_FISH))
                context.addPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(0.15F))
                    .add(LootItem.lootTableItem(ModItems.SHRIMP.get()))
                    .add(LootItem.lootTableItem(ModItems.SEA_BASS.get())));
        });
    }
}
