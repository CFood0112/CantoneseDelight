package dev.cfood.cantonesedelight.block;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;

/** Models and interaction shapes are authored facing north. */
public abstract class FacingKitchenBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    protected FacingKitchenBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    /** Cache each rotation once, outside shape queries and block entity ticks. */
    protected static final class FacingShape {
        private final EnumMap<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

        FacingShape(VoxelShape north) {
            shapes.put(Direction.NORTH, north);
            for (var side = Direction.EAST; side != Direction.NORTH; side = side.getClockWise()) {
                var rotated = Shapes.empty();
                for (var box : shapes.get(side.getCounterClockWise()).toAabbs()) {
                    rotated = Shapes.or(rotated, Shapes.box(1 - box.maxZ, box.minY, box.minX,
                            1 - box.minZ, box.maxY, box.maxX));
                }
                shapes.put(side, rotated.optimize());
            }
        }

        VoxelShape get(BlockState state) {
            return shapes.get(state.getValue(FACING));
        }
    }
}
