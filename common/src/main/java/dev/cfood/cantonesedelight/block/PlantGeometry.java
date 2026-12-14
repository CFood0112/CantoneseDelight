package dev.cfood.cantonesedelight.block;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.*;
/** Crop selection boxes include rotated leaf bounds. */
final class PlantGeometry {
    private static final double[][] HEIGHTS={
        {3, 6, 7, 10, 11, 13, 14, 15, 16},
        {3, 6, 7, 10, 11, 13, 14, 15, 16},
        {3, 6, 7, 10, 11, 13, 14, 15, 16},
        {3, 6, 7, 10, 11, 13, 14, 15, 16},
        {3, 6, 7, 10, 11, 13, 14, 15, 16},
        {3, 6, 7, 10, 11, 13, 14, 15, 16}
    };
    private static final VoxelShape[][][] SHAPES={
        {{Block.box(0, 0, 0, 16, 3, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 6, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 7, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 10, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 11, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 13, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 14, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 15, 16), Shapes.empty()}, {Block.box(0.8, 0, 0.8, 15.2, 16, 15.2), Shapes.empty()}},
        {{Block.box(0, 0, 0, 16, 3, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 6, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 7, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 10, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 11, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 13, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 14, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 15, 16), Shapes.empty()}, {Block.box(0.8, 0, 0.8, 15.2, 16, 15.2), Shapes.empty()}},
        {{Block.box(0, 0, 0, 16, 3, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 6, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 7, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 10, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 11, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 13, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 14, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 15, 16), Shapes.empty()}, {Block.box(0.8, 0, 0.8, 15.2, 16, 15.2), Shapes.empty()}},
        {{Block.box(0, 0, 0, 16, 3, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 6, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 7, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 10, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 11, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 13, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 14, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 15, 16), Shapes.empty()}, {Block.box(0.8, 0, 0.8, 15.2, 16, 15.2), Shapes.empty()}},
        {{Block.box(0, 0, 0, 16, 3, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 6, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 7, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 10, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 11, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 13, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 14, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 15, 16), Shapes.empty()}, {Block.box(0.8, 0, 0.8, 15.2, 16, 15.2), Shapes.empty()}},
        {{Block.box(0, 0, 0, 16, 3, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 6, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 7, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 10, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 11, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 13, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 14, 16), Shapes.empty()}, {Block.box(0, 0, 0, 16, 15, 16), Shapes.empty()}, {Block.box(0.8, 0, 0.8, 15.2, 16, 15.2), Shapes.empty()}}
    };
    static boolean tall(CropKind kind,int age){return HEIGHTS[kind.geometryIndex()][age]>16.0001;}
    static VoxelShape shape(CropKind kind,int age,boolean upper){return SHAPES[kind.geometryIndex()][age][upper?1:0];}
}
