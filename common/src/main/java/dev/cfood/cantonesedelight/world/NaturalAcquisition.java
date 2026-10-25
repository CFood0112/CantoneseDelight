package dev.cfood.cantonesedelight.world;

import dev.architectury.registry.level.biome.BiomeModifications;
import dev.cfood.cantonesedelight.block.CropKind;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GenerationStep;

public final class NaturalAcquisition {
    public static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("cantonesedelight",path);}
    public static void init(){
        for(CropKind kind:CropKind.values()){
            var tag=TagKey.create(Registries.BIOME,id("has_"+kind.wildId));
            var placed=ResourceKey.create(Registries.PLACED_FEATURE,id(kind.wildId));
            BiomeModifications.addProperties(context->context.hasTag(tag), (context,properties)->
                properties.getGenerationProperties().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,placed));
        }
    }
}
