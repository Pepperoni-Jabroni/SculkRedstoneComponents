package pepjebs.sculk_redstone_components.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CalibratorBlock extends SculkGateBlock {

    public CalibratorBlock(Properties properties) {
        super(properties);
    }

    /**
     * Passes the input through only if it equals the strength on the side (or 1 if the side is unpowered)
     */
    @Override
    protected int calculateOutputSignal(Level level, BlockPos pos, BlockState state) {
        int inputSidePower = super.getInputSignal(level, pos, state);
        int dirRotatedPower = getClockwiseSidePower(level, pos, state);
        int outputOnlyIfStr = (dirRotatedPower == 0) ? 1 : dirRotatedPower;
        return inputSidePower == outputOnlyIfStr ? inputSidePower : 0;
    }

    @Override
    protected boolean shouldTurnOn(Level level, BlockPos pos, BlockState state) {
        int i = this.getInputSignal(level, pos, state);
        if (i == 0) {
            return false;
        }
        int j = this.getAlternateSignal(level, pos, state);
        return j == 0 ? i == 1 : i == j;
    }
}
