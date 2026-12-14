package com.glitchplague;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Efecto "Glitch".
 * - Jugadores (amplificador 0): empujones erraticos y temblor de camara; corrompen el bloque bajo sus pies.
 * - Criaturas (amplificador 1): la textura sube desde las patas hasta la cabeza (STAGE_TICKS) y,
 *   cuando termina, la criatura se mueve sola hacia la colmena y contagia a las que toca.
 */
public class GlitchEffect extends MobEffect {

    /** Duracion del efecto en criaturas (la infeccion no se quita sola). */
    public static final int MOB_DURATION = 24000;
    /** Ticks que tarda la textura en subir de las patas a la cabeza. */
    public static final int STAGE_TICKS = 160;
    public static final int PLAYER_DURATION = 300;

    public GlitchEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF00FF);
    }

    /** Infecta a una entidad. Si una criatura ya esta infectada no se reinicia su progreso. */
    public static void infect(LivingEntity entity) {
        if (entity.level().isClientSide) return;
        if (entity instanceof Player) {
            entity.addEffect(new MobEffectInstance(ModEffects.GLITCH.get(), PLAYER_DURATION, 0));
        } else if (!entity.hasEffect(ModEffects.GLITCH.get())) {
            entity.addEffect(new MobEffectInstance(ModEffects.GLITCH.get(), MOB_DURATION, 1, false, false));
        }
    }

    /** La textura ya cubrio todo el cuerpo (de las patas a la cabeza). */
    public static boolean isFullyInfected(LivingEntity entity) {
        MobEffectInstance inst = entity.getEffect(ModEffects.GLITCH.get());
        return inst != null && inst.getAmplifier() >= 1
                && (MOB_DURATION - inst.getDuration()) >= STAGE_TICKS;
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) return;
        RandomSource r = entity.getRandom();

        if (entity instanceof Player) {
            if (entity.tickCount % 4 == 0) {
                double jump = r.nextInt(14) == 0 ? 0.25 : 0.0;
                entity.push((r.nextDouble() - 0.5) * 0.12, jump, (r.nextDouble() - 0.5) * 0.12);
                entity.hurtMarked = true; // sincroniza la velocidad con el cliente
            }
            if (entity.tickCount % 20 == 0 && entity.level() instanceof ServerLevel level) {
                infectBelow(level, entity);
                level.sendParticles(ParticleTypes.WITCH,
                        entity.getX(), entity.getY() + 1.0, entity.getZ(),
                        6, 0.3, 0.5, 0.3, 0.02);
            }
            return;
        }

        // Criaturas totalmente infectadas: corrompen el suelo y contagian a las cercanas
        if (isFullyInfected(entity) && entity.tickCount % 20 == 0 && entity.level() instanceof ServerLevel level) {
            infectBelow(level, entity);
            for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class,
                    entity.getBoundingBox().inflate(2.5),
                    o -> o != entity && !(o instanceof GlitchSpiderEntity))) {
                infect(other);
            }
        }
    }

    private static void infectBelow(ServerLevel level, LivingEntity entity) {
        GlitchData data = GlitchData.get(level);
        if (data.active && data.dimension == level.dimension()) {
            BlockPos below = entity.blockPosition().below();
            if (data.inRange(below)) {
                GlitchBlock.infect(level, below);
            }
        }
    }
}
