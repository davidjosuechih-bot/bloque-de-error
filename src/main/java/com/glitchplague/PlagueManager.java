package com.glitchplague;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

/** Logica de la plaga: inicio, colmena, curacion y construccion de la arana. */
public final class PlagueManager {
    private PlagueManager() {}

    private static BlockPos cachedHive;
    private static SpiderBlueprint cachedBlueprint;

    public static SpiderBlueprint blueprint(BlockPos hive) {
        if (cachedBlueprint == null || !hive.equals(cachedHive)) {
            cachedBlueprint = SpiderBlueprint.build(hive);
            cachedHive = hive;
        }
        return cachedBlueprint;
    }

    /** Inicia (o reinicia) la plaga en un punto. */
    public static void start(ServerLevel level, BlockPos origin) {
        GlitchData data = GlitchData.get(level);
        data.active = true;
        data.dimension = level.dimension();
        data.origin = origin.immutable();
        data.hive = findHive(level, origin);
        data.biomass = 0;
        data.spiderStarted = false;
        data.spiderProgress = 0;
        data.spiderSpawned = false;
        data.setDirty();

        if (!GlitchBlock.infect(level, origin)) {
            wake(level, origin, 6); // ya era glitch: reanuda su propagacion
        }
    }

    /** Reprograma la propagacion de los bloques glitch cercanos (tras /glitch stop). */
    public static void wake(ServerLevel level, BlockPos center, int r) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            if (level.isLoaded(p) && level.getBlockState(p).getBlock() instanceof GlitchBlock g) {
                level.scheduleTick(p.immutable(), g, 5 + level.random.nextInt(30));
            }
        }
    }

    /** Busca el punto mas alto alrededor del origen: la "zona montanosa" de la colmena. */
    public static BlockPos findHive(ServerLevel level, BlockPos center) {
        BlockPos best = null;
        for (int dx = -48; dx <= 48; dx += 6) {
            for (int dz = -48; dz <= 48; dz += 6) {
                int x = center.getX() + dx;
                int z = center.getZ() + dz;
                if (!level.hasChunkAt(new BlockPos(x, center.getY(), z))) continue;
                int h = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (best == null || h > best.getY()) {
                    best = new BlockPos(x, h, z);
                }
            }
        }
        return best != null ? best : center.above();
    }

    /** Restaura los bloques corruptos en un cubo alrededor de un punto. Devuelve cuantos. */
    public static int cure(ServerLevel level, BlockPos center, int r) {
        int count = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            if (!level.isLoaded(p)) continue;
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof GlitchBlock) {
                GlitchBlock.restore(level, p);
                count++;
            } else if (s.is(ModBlocks.GLITCH_CORE.get())) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                count++;
            }
        }
        return count;
    }

    public static void startSpider(ServerLevel level, GlitchData data) {
        if (data.hive == null || data.spiderStarted || data.spiderSpawned) return;
        data.spiderStarted = true;
        data.spiderProgress = 0;
        data.setDirty();
        announce(level, "message.glitchplague.spider_start");
    }

    /** Coloca unos cuantos bloques de la arana por paso. */
    public static void buildSpiderStep(ServerLevel level, GlitchData data) {
        SpiderBlueprint bp = blueprint(data.hive);
        List<BlockPos> list = bp.blocks();
        if (data.spiderProgress >= list.size()) {
            awaken(level, data); // por si quedo completa pero sin despertar (mundo recargado)
            return;
        }

        int placed = 0;
        while (placed < 10 && data.spiderProgress < list.size()) {
            BlockPos p = list.get(data.spiderProgress);
            if (!level.hasChunkAt(p)) break; // espera a que cargue el chunk
            if (bp.eyes().contains(p)) {
                placeCore(level, p);
            } else {
                GlitchBlock.place(level, p, true);
            }
            data.spiderProgress++;
            placed++;
        }

        if (placed > 0) {
            data.setDirty();
            BlockPos last = list.get(data.spiderProgress - 1);
            level.playSound(null, last, SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.BLOCKS, 1.0f, 0.5f);
            if (data.spiderProgress >= list.size()) {
                awaken(level, data);
            }
        }
    }

    /** La estructura se deshace y la arana cobra vida. */
    public static void awaken(ServerLevel level, GlitchData data) {
        if (data.spiderSpawned || data.hive == null) return;
        SpiderBlueprint bp = blueprint(data.hive);

        // la estructura se desvanece (los bloques vuelven a ser lo que eran)
        for (BlockPos p : bp.blocks()) {
            if (!level.hasChunkAt(p)) continue;
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof GlitchBlock) {
                GlitchBlock.restore(level, p);
            } else if (s.is(ModBlocks.GLITCH_CORE.get())) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            }
        }

        spawnSpider(level, data.hive.above());
        data.spiderSpawned = true;
        data.setDirty();
        announce(level, "message.glitchplague.spider_done");
    }

    public static GlitchSpiderEntity spawnSpider(ServerLevel level, BlockPos pos) {
        GlitchSpiderEntity spider = ModEntities.GLITCH_SPIDER.get().create(level);
        if (spider == null) return null;
        spider.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360f, 0f);
        level.addFreshEntity(spider);
        level.playSound(null, pos, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 3.0f, 0.5f);
        return spider;
    }

    private static void placeCore(ServerLevel level, BlockPos p) {
        BlockState old = level.getBlockState(p);
        if (old.hasBlockEntity() || old.getDestroySpeed(level, p) < 0) return;
        level.setBlock(p, ModBlocks.GLITCH_CORE.get().defaultBlockState(), 3);
    }

    public static void announce(ServerLevel level, String key) {
        for (ServerPlayer player : level.players()) {
            player.displayClientMessage(Component.translatable(key), true);
        }
    }
}
