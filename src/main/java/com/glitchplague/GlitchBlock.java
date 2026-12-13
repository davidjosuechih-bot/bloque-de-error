package com.glitchplague;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GlitchBlock extends BaseEntityBlock {

    public GlitchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // BaseEntityBlock es invisible por defecto
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GlitchBlockEntity(pos, state);
    }

    // ------------------------------------------------------------------
    // Contagio
    // ------------------------------------------------------------------

    /** Puede este bloque ser infectado por la propagacion normal? (nunca aire, fluidos, entidades-bloque ni irrompibles) */
    public static boolean canInfect(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        if (s.isAir()) return false;
        if (s.getBlock() instanceof GlitchBlock || s.is(ModBlocks.GLITCH_CORE.get())) return false;
        if (s.hasBlockEntity()) return false;
        if (s.getDestroySpeed(level, pos) < 0) return false;
        return s.getFluidState().isEmpty();
    }

    /** Infecta un bloque y programa su propagacion. */
    public static boolean infect(ServerLevel level, BlockPos pos) {
        if (!canInfect(level, pos)) return false;
        if (!place(level, pos, false)) return false;
        level.scheduleTick(pos, ModBlocks.GLITCH.get(), 20 + level.random.nextInt(60));
        return true;
    }

    /** Coloca un bloque glitch recordando el original. Sin propagacion automatica. */
    public static boolean place(ServerLevel level, BlockPos pos, boolean includeAir) {
        BlockState old = level.getBlockState(pos);
        if (old.getBlock() instanceof GlitchBlock || old.is(ModBlocks.GLITCH_CORE.get())) return false;
        if (old.hasBlockEntity() || old.getDestroySpeed(level, pos) < 0) return false;
        if (!includeAir && old.isAir()) return false;
        level.setBlock(pos, ModBlocks.GLITCH.get().defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof GlitchBlockEntity be) {
            be.setOriginal(old);
        }
        return true;
    }

    /** Devuelve el bloque original (o aire). */
    public static void restore(ServerLevel level, BlockPos pos) {
        BlockState st = level.getBlockState(pos);
        if (!(st.getBlock() instanceof GlitchBlock)) return;
        BlockState original = Blocks.AIR.defaultBlockState();
        if (level.getBlockEntity(pos) instanceof GlitchBlockEntity be) {
            original = be.getOriginal();
        }
        level.setBlock(pos, original, 3);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
        GlitchData data = GlitchData.get(level);
        if (!data.active || level.dimension() != data.dimension) return;

        Direction[] dirs = Direction.values();
        int start = rand.nextInt(dirs.length);
        int step = rand.nextBoolean() ? 1 : 5; // 1 y 5 son coprimos con 6: recorre las 6 direcciones
        int spread = 0;
        boolean remaining = false;

        for (int i = 0; i < dirs.length; i++) {
            Direction d = dirs[(start + i * step) % dirs.length];
            BlockPos target = pos.relative(d);
            if (!data.inRange(target) || !canInfect(level, target)) continue;
            if (spread < 2) {
                infect(level, target);
                spread++;
            } else {
                remaining = true;
            }
        }
        if (remaining) {
            level.scheduleTick(pos, this, 20 + rand.nextInt(60));
        }
    }

    // ------------------------------------------------------------------
    // Contagio al jugador / criaturas
    // ------------------------------------------------------------------

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(ModEffects.GLITCH.get(), 200, 0));
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // "El jugador se contagia al intentar limpiar la zona"
        if (!level.isClientSide) {
            player.addEffect(new MobEffectInstance(ModEffects.GLITCH.get(), 300, 0));
        }
        super.playerWillDestroy(level, pos, state, player);
    }
}
