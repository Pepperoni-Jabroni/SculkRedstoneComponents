package pepjebs.sculk_redstone_components.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Shared behaviour for the three sculk gates: comparator-style input reading, a ComparatorBlockEntity to hold the
 * output signal, and a 2-tick update that stores the new signal and refreshes POWERED. Subclasses decide the output.
 */
public abstract class SculkGateBlock extends DiodeBlock implements EntityBlock {

    protected SculkGateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false));
    }

    /**
     * This attempts to compute the target output redstone signal strength for a given "activation"
     */
    protected abstract int calculateOutputSignal(Level level, BlockPos pos, BlockState state);

    @Override
    protected int getDelay(BlockState state) {
        return 2;
    }

    @Override
    protected int getOutputSignal(BlockGetter level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof ComparatorBlockEntity comparatorBlockEntity)) {
            return 0;
        }
        return comparatorBlockEntity.getOutputSignal();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ComparatorBlockEntity(pos, state);
    }

    /**
     * Updates the BlockState for powered-ness, updates blockentity power level & updates target
     */
    private void update(Level level, BlockPos pos, BlockState state) {
        int computedSignal = this.calculateOutputSignal(level, pos, state);
        boolean statePowered = state.getValue(POWERED);
        if (level.getBlockEntity(pos) instanceof ComparatorBlockEntity comparatorBlockEntity) {
            comparatorBlockEntity.setOutputSignal(computedSignal);
        }
        if (statePowered && computedSignal == 0) {
            level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_CLIENTS);
        } else if (!statePowered && computedSignal > 0) {
            level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_CLIENTS);
        }
        this.updateNeighborsInFront(level, pos, state);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        this.update(level, pos, state);
    }

    /** Redstone power arriving from the side clockwise of FACING. */
    protected static int getClockwiseSidePower(Level level, BlockPos pos, BlockState state) {
        Direction dirRotated = state.getValue(FACING).getClockWise();
        return level.getSignal(pos.relative(dirRotated), dirRotated);
    }

    /**
     * Returns the input redstone power level provided to this gate block (reads containers / item frames like a comparator)
     */
    @Override
    protected int getInputSignal(Level level, BlockPos pos, BlockState state) {
        int i = super.getInputSignal(level, pos, state);
        Direction direction = state.getValue(FACING);
        BlockPos blockPos = pos.relative(direction);
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.hasAnalogOutputSignal()) {
            i = blockState.getAnalogOutputSignal(level, blockPos, direction);
        } else if (i < 15 && blockState.isRedstoneConductor(level, blockPos)) {
            blockPos = blockPos.relative(direction);
            blockState = level.getBlockState(blockPos);
            ItemFrame itemFrame = this.getAttachedItemFrame(level, direction, blockPos);
            int j = Math.max(
                    itemFrame == null ? Integer.MIN_VALUE : itemFrame.getAnalogOutput(),
                    blockState.hasAnalogOutputSignal()
                            ? blockState.getAnalogOutputSignal(level, blockPos, direction) : Integer.MIN_VALUE);
            if (j != Integer.MIN_VALUE) {
                i = j;
            }
        }
        return i;
    }

    /**
     * Adds FACING, which keeps track of which direction the gate is accepting input from
     * & POWERED which is used by the blockstate to display powered-ness
     */
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Nullable
    private ItemFrame getAttachedItemFrame(Level level, Direction facing, BlockPos pos) {
        List<ItemFrame> list = level.getEntitiesOfClass(ItemFrame.class, new AABB(pos),
                itemFrame -> itemFrame != null && itemFrame.getDirection() == facing);
        return list.size() == 1 ? list.get(0) : null;
    }
}
