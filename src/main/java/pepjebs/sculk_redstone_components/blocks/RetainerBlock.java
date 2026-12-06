package pepjebs.sculk_redstone_components.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RetainerBlock extends SculkGateBlock {

    public RetainerBlock(Properties properties) {
        super(properties);
    }

    /**
     * Latches the first non-zero input and holds it until the side is powered (reset)
     */
    @Override
    protected int calculateOutputSignal(Level level, BlockPos pos, BlockState state) {
        int inputSidePower = super.getInputSignal(level, pos, state);
        int dirRotatedPower = getClockwiseSidePower(level, pos, state);
        if (!(level.getBlockEntity(pos) instanceof ComparatorBlockEntity comparatorBlockEntity)) {
            return 0;
        }
        if (dirRotatedPower > 0) {
            return 0;
        } else if (comparatorBlockEntity.getOutputSignal() > 0) {
            return comparatorBlockEntity.getOutputSignal();
        } else {
            return Math.max(inputSidePower, 0);
        }
    }
}
