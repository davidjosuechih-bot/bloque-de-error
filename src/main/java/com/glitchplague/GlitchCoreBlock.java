package com.glitchplague;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Nucleo de la plaga: si se rompe, la infeccion muere. */
public class GlitchCoreBlock extends Block {

    public GlitchCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel sl) {
            GlitchData data = GlitchData.get(sl);
            if (data.active && data.corePos != null && data.corePos.equals(pos)) {
                PlagueManager.kill(sl);
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
