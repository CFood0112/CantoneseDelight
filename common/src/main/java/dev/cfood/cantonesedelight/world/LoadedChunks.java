package dev.cfood.cantonesedelight.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class LoadedChunks {
    public static boolean contains(LevelReader level,BlockPos pos){
        int x=SectionPos.blockToSectionCoord(pos.getX()),z=SectionPos.blockToSectionCoord(pos.getZ());
        if(level instanceof net.minecraft.world.level.Level world)return world.getChunkSource().hasChunk(x,z);
        if(level instanceof net.minecraft.server.level.WorldGenRegion region)return region.hasChunk(x,z);
        return level.getChunk(x,z,ChunkStatus.FULL,false)!=null;
    }
    private LoadedChunks(){}
}
