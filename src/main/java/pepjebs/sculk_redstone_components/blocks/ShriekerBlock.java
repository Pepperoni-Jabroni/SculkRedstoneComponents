package pepjebs.sculk_redstone_components.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;

public class ShriekerBlock extends SculkGateBlock {

    public ShriekerBlock(Properties properties) {
        super(properties);
    }

    /**
     * On a rising input: shrieks if the side is powered, otherwise emits the resonate_N vibration for the input strength
     */
    @Override
    protected int calculateOutputSignal(Level level, BlockPos pos, BlockState state) {
        int inputSidePower = super.getInputSignal(level, pos, state);
        if (!(level.getBlockEntity(pos) instanceof ComparatorBlockEntity comparatorBlockEntity)) {
            return 0;
        }
        int dirRotatedPower = getClockwiseSidePower(level, pos, state);
        if (comparatorBlockEntity.getOutputSignal() == 0 && inputSidePower > 0) {
            if (dirRotatedPower > 0) {
                // 3007 = sculk shrieker shriek particles/sound
                level.levelEvent(3007, pos, 0);
                level.gameEvent(GameEvent.SHRIEK, pos, GameEvent.Context.of(state));
            } else {
                level.gameEvent(
                        VibrationSystem.getResonanceEventByFrequency(inputSidePower),
                        pos,
                        GameEvent.Context.of(state)
                );
            }
        }
        return inputSidePower;
    }
}
