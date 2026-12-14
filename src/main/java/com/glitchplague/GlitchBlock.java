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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Bloque corrupto. Tiene dos etapas:
 * - corrupted=false: "infectandose" (bloque oscuro con una linea magenta brillante)
 * - corrupted=true: totalmente corrupto (textura checker magenta/negra) y se propaga.
 */
public class GlitchBlock extends BaseEntityBlock {

    public static final BooleanProperty CORRUPTED = BooleanProperty.create("corrupted");

    public GlitchBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CORRUPTED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CORRUPTED);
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

    /** Infecta un bloque: empieza en la etapa de la linea magenta y luego se corrompe del todo. */
    public static boolean infect(ServerLevel level, BlockPos pos) {
        if (!canInfect(level, pos)) return false;
        if (!place(level, pos, false, false)) return false;
        level.scheduleTick(pos, ModBlocks.GLITCH.get(), 15 + level.random.nextInt(25));
        return true;
    }

    /** Coloca un bloque glitch recordando el original. Sin propagacion automatica. */
    public static boolean place(ServerLevel level, BlockPos pos, boolean includeAir, boolean corrupted) {
        BlockState old = level.getBlockState(pos);
        if (old.getBlock() instanceof GlitchBlock || old.is(ModBlocks.GLITCH_CORE.get())) return false;
        if (old.hasBlockEntity() || old.getDestroySpeed(level, pos) < 0) return false;
        if (!includeAir && old.isAir()) return false;
        level.setBlock(pos, ModBlocks.GLITCH.get().defaultBlockState().setValue(CORRUPTED, corrupted), 3);
        if (level.getBlockEntity(pos) instanceof GlitchBlockEntity be) {
            be.setOriginal(old);
        }
        GlitchData data = GlitchData.get(level);
        if (level.dimension() == data.dimension) {
            data.infected.add(pos.asLong());
            data.setDirty();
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
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel sl) {
            GlitchData data = GlitchData.get(sl);
            if (data.infected.remove(pos.asLong())) {
                data.setDirty();
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
        GlitchData data = GlitchData.get(level);
        if (!data.active || level.dimension() != data.dimension) return;

        // Etapa 1 -> 2: la linea magenta termina de cruzar el bloque y se corrompe del todo
        if (!state.getValue(CORRUPTED)) {
            level.setBlock(pos, state.setValue(CORRUPTED, true), 2);
            level.scheduleTick(pos, this, 10 + rand.nextInt(30));
            return;
        }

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
            GlitchEffect.infect(living);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // "El jugador se contagia al intentar limpiar la zona"
        if (!level.isClientSide) {
            GlitchEffect.infect(player);
        }
        super.playerWillDestroy(level, pos, state, player);
    }
}
