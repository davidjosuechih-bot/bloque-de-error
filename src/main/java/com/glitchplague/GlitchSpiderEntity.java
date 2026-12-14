package com.glitchplague;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Arana Glitch: una arana gigante con barra de jefe.
 * Todo lo que pisa se corrompe y las criaturas que toca reciben el efecto Glitch.
 */
public class GlitchSpiderEntity extends Spider {

    /** Cuantas veces se dibuja mas grande que una arana normal. */
    public static final float SCALE = 4.0f;

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.glitchplague.glitch_spider"),
            BossEvent.BossBarColor.PINK,
            BossEvent.BossBarOverlay.PROGRESS);

    public GlitchSpiderEntity(EntityType<? extends Spider> type, Level level) {
        super(type, level);
        this.xpReward = 200;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createGlitchAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void registerGoals() {
        // Como es un jefe, siempre ataca (la arana normal se vuelve pasiva de dia).
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    // ------------------------------------------------------------------
    // Barra de jefe
    // ------------------------------------------------------------------

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    // ------------------------------------------------------------------
    // Contagio: todo lo que pisa se infecta
    // ------------------------------------------------------------------

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        if (this.tickCount % 5 == 0) {
            infectFootprint(serverLevel);
        }
        if (this.tickCount % 20 == 0) {
            infectNearbyCreatures();
        }
    }

    /** Corrompe los bloques bajo sus patas (y las paredes si esta trepando). */
    private void infectFootprint(ServerLevel level) {
        BlockPos feet = this.blockPosition().below();
        int r = 2;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                GlitchBlock.infect(level, feet.offset(dx, 0, dz));
            }
        }
        if (this.onClimbable()) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                for (int dy = 0; dy <= 2; dy++) {
                    GlitchBlock.infect(level, this.blockPosition().relative(d, 2).above(dy));
                }
            }
        }
    }

    /** Las criaturas que toca reciben el efecto Glitch. */
    private void infectNearbyCreatures() {
        List<LivingEntity> targets = this.level().getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(1.5, 0.5, 1.5),
                e -> e != this && !(e instanceof GlitchSpiderEntity));
        for (LivingEntity target : targets) {
            target.addEffect(new MobEffectInstance(ModEffects.GLITCH.get(), 200, 0));
        }
    }
}
