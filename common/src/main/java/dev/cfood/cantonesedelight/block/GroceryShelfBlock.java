package dev.cfood.cantonesedelight.block;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;

public final class GroceryShelfBlock extends Block {
    public GroceryShelfBlock(Properties properties){super(properties);}
    @Override protected MapCodec<GroceryShelfBlock> codec(){return simpleCodec(GroceryShelfBlock::new);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return ModelInteractionShapes.GROCERY_SHELF_OUTLINE;}
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return ModelInteractionShapes.GROCERY_SHELF;}
}
