package com.glitchplague;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GlitchPlagueMod.MODID)
public class PlagueEvents {

    // ------------------------------------------------------------------
    // Tick del mundo: atraer criaturas y construir la arana
    // ------------------------------------------------------------------

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!(event.level instanceof ServerLevel level)) return;

        GlitchData data = GlitchData.get(level);
        if (data.dying && level.dimension() == data.dimension) {
            PlagueManager.cureStep(level, data);
        }
        if (!data.active || data.hive == null || level.dimension() != data.dimension) return;

        long time = level.getGameTime();
        if (!data.spiderStarted && !data.spiderSpawned && time % 20 == 0) {
            attractMobs(level, data);
        }
        if (data.spiderStarted && !data.spiderSpawned && time % 2 == 0) {
            PlagueManager.buildSpiderStep(level, data);
        }
    }

    private static boolean eligible(PathfinderMob mob) {
        return mob.isAlive()
                && GlitchEffect.isFullyInfected(mob) // solo se mueven solas cuando la textura ya las cubrio
                && !mob.hasCustomName()
                && !mob.isLeashed()
                && !mob.isPassenger()
                && !mob.isVehicle()
                && !(mob instanceof TamableAnimal tamable && tamable.isTame())
                && !(mob instanceof AbstractVillager)
                && !mob.getType().is(Tags.EntityTypes.BOSSES);
    }

    /** Las criaturas caminan hacia la colmena y se disuelven al llegar. */
    private static void attractMobs(ServerLevel level, GlitchData data) {
        Vec3 hive = Vec3.atBottomCenterOf(data.hive);
        AABB box = new AABB(data.hive).inflate(72, 64, 72);

        for (PathfinderMob mob : level.getEntitiesOfClass(PathfinderMob.class, box, PlagueEvents::eligible)) {
            if (mob.distanceToSqr(hive) < 25) {
                absorb(level, data, mob);
            } else {
                mob.getNavigation().moveTo(hive.x, hive.y, hive.z, 1.15);
            }
        }
    }

    private static void absorb(ServerLevel level, GlitchData data, PathfinderMob mob) {
        level.sendParticles(ParticleTypes.PORTAL, mob.getX(), mob.getY() + 0.5, mob.getZ(),
                30, 0.4, 0.6, 0.4, 0.3);
        level.playSound(null, mob.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.0f, 0.6f);
        mob.discard();

        data.biomass++;
        data.setDirty();
        if (data.biomass >= data.biomassNeeded) {
            PlagueManager.startSpider(level, data);
        }
    }

    // ------------------------------------------------------------------
    // Comandos: /glitch ...
    // ------------------------------------------------------------------

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("glitch")
                .requires(src -> src.hasPermission(2))

                .then(Commands.literal("seed").executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    BlockPos p = BlockPos.containing(ctx.getSource().getPosition());
                    while (level.getBlockState(p).isAir() && p.getY() > level.getMinBuildHeight()) {
                        p = p.below();
                    }
                    PlagueManager.start(level, p);
                    ctx.getSource().sendSuccess(() -> Component.translatable("command.glitchplague.seed"), true);
                    return 1;
                }))

                .then(Commands.literal("stop").executes(ctx -> {
                    GlitchData data = GlitchData.get(ctx.getSource().getLevel());
                    data.active = false;
                    data.setDirty();
                    ctx.getSource().sendSuccess(() -> Component.translatable("command.glitchplague.stop"), true);
                    return 1;
                }))

                .then(Commands.literal("resume").executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    GlitchData data = GlitchData.get(level);
                    data.active = true;
                    data.dimension = level.dimension();
                    data.setDirty();
                    PlagueManager.wake(level, BlockPos.containing(ctx.getSource().getPosition()), 16);
                    ctx.getSource().sendSuccess(() -> Component.translatable("command.glitchplague.resume"), true);
                    return 1;
                }))

                .then(Commands.literal("spider").executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    GlitchData data = GlitchData.get(level);
                    if (!data.active || data.hive == null) {
                        ctx.getSource().sendFailure(Component.translatable("command.glitchplague.no_plague"));
                        return 0;
                    }
                    PlagueManager.startSpider(level, data);
                    return 1;
                }))

                .then(Commands.literal("kill").executes(ctx -> {
                    PlagueManager.kill(ctx.getSource().getLevel());
                    ctx.getSource().sendSuccess(() -> Component.translatable("command.glitchplague.kill"), true);
                    return 1;
                }))

                .then(Commands.literal("summon").executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    BlockPos p = BlockPos.containing(ctx.getSource().getPosition());
                    PlagueManager.spawnSpider(level, p);
                    return 1;
                }))

                .then(Commands.literal("status").executes(ctx -> {
                    GlitchData d = GlitchData.get(ctx.getSource().getLevel());
                    String spider = d.hive == null
                            ? "-"
                            : d.spiderProgress + "/" + PlagueManager.blueprint(d.hive).blocks().size();
                    String hive = d.hive == null ? "-" : d.hive.toShortString();
                    ctx.getSource().sendSuccess(() -> Component.translatable("command.glitchplague.status",
                            d.active ? "ON" : "OFF", d.radius, d.biomass, d.biomassNeeded, hive, spider), false);
                    return 1;
                }))

                .then(Commands.literal("radius").then(
                        Commands.argument("blocks", IntegerArgumentType.integer(8, 128)).executes(ctx -> {
                            int r = IntegerArgumentType.getInteger(ctx, "blocks");
                            GlitchData data = GlitchData.get(ctx.getSource().getLevel());
                            data.radius = r;
                            data.setDirty();
                            ctx.getSource().sendSuccess(() -> Component.translatable("command.glitchplague.radius", r), true);
                            return 1;
                        })))

                .then(Commands.literal("cure").then(
                        Commands.argument("radius", IntegerArgumentType.integer(1, 48)).executes(ctx -> {
                            int r = IntegerArgumentType.getInteger(ctx, "radius");
                            ServerLevel level = ctx.getSource().getLevel();
                            BlockPos center = BlockPos.containing(ctx.getSource().getPosition());
                            int n = PlagueManager.cure(level, center, r);
                            ctx.getSource().sendSuccess(() -> Component.translatable("command.glitchplague.cure", n), true);
                            return n;
                        })))
        );
    }
}
