package com.glitchplague;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Efecto "Glitch": empuja al portador de forma errática (pierde el control)
 * y corrompe el bloque que tiene debajo mientras la plaga este activa.
 */
public class GlitchEffect extends MobEffect {

    public GlitchEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF00FF);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) return;
        RandomSource r = entity.getRandom();

        if (entity.tickCount % 4 == 0) {
            double jump = r.nextInt(14) == 0 ? 0.25 : 0.0;
            entity.push((r.nextDouble() - 0.5) * 0.12, jump, (r.nextDouble() - 0.5) * 0.12);
            entity.hurtMarked = true; // sincroniza la velocidad con el cliente
        }

        if (entity.tickCount % 20 == 0 && entity.level() instanceof ServerLevel level) {
            GlitchData data = GlitchData.get(level);
            if (data.active && data.dimension == level.dimension()) {
                BlockPos below = entity.blockPosition().below();
                if (data.inRange(below)) {
                    GlitchBlock.infect(level, below);
                }
            }
            level.sendParticles(ParticleTypes.WITCH,
                    entity.getX(), entity.getY() + 1.0, entity.getZ(),
                    6, 0.3, 0.5, 0.3, 0.02);
        }
    }
}
