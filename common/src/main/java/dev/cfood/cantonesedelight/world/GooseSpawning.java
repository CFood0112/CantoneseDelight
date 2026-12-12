package dev.cfood.cantonesedelight.world;

import dev.architectury.registry.level.biome.BiomeModifications;
import dev.cfood.cantonesedelight.entity.GooseEntity;
import dev.cfood.cantonesedelight.registry.ModEntities;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.Blocks;

public final class GooseSpawning {
    public static final TagKey<Biome> BIOMES=TagKey.create(Registries.BIOME,ResourceLocation.parse("cantonesedelight:has_goose"));
    public static void init(){BiomeModifications.addProperties(context->context.hasTag(BIOMES),(context,properties)->properties.getSpawnProperties().addSpawn(MobCategory.CREATURE,new MobSpawnSettings.SpawnerData(ModEntities.GOOSE.get(),6,2,4)));}
    public static boolean canSpawn(EntityType<GooseEntity> type,ServerLevelAccessor level,MobSpawnType reason,BlockPos pos,RandomSource random){
        if(!level.getLevel().dimension().equals(Level.OVERWORLD)||!level.getBiome(pos).is(BIOMES)||level.getBiome(pos).is(BiomeTags.IS_OCEAN))return false;
        var ground=level.getBlockState(pos.below());
        if(!(ground.is(BlockTags.DIRT)||ground.is(Blocks.SAND)||ground.is(Blocks.GRAVEL)||ground.is(Blocks.MUD))||level.getRawBrightness(pos,0)<=8||!level.getFluidState(pos).isEmpty())return false;
        return nearWater(level,pos);
    }
    public static boolean nearWater(LevelReader level,BlockPos pos){
        for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)for(int y=-2;y<=2;y++){
            var water=pos.offset(x,y,z);if(LoadedChunks.contains(level,water)&&level.getFluidState(water).is(FluidTags.WATER))return true;
        }return false;
    }
    private GooseSpawning(){}
}
