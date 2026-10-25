package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class WildCropBlock extends BushBlock {
    public final CropKind kind;
    public WildCropBlock(CropKind kind,Properties properties){super(properties);this.kind=kind;}
    @Override public MapCodec<WildCropBlock> codec(){return simpleCodec(p->new WildCropBlock(kind,p));}
    @Override protected boolean canSurvive(BlockState state,LevelReader level,BlockPos pos){
        return super.canSurvive(state,level,pos)&&(kind!=CropKind.WATER_SPINACH||DelightCropBlock.hasWater(level,pos));
    }
    @Override public ItemStack getCloneItemStack(LevelReader level,BlockPos pos,BlockState state){
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cantonesedelight",kind.id)));
    }
}
