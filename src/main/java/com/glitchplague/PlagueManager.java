package com.glitchplague;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Logica de la plaga: inicio, nucleo, colmena, curacion y construccion de la arana. */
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
        data.dying = false;
        data.setDirty();

        if (!GlitchBlock.infect(level, origin)) {
            wake(level, origin, 6); // ya era glitch: reanuda su propagacion
        }
        placeCore(level, data, origin);

        // "paciente cero": las criaturas junto al origen se contagian de inmediato
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                new AABB(origin).inflate(10), o -> !(o instanceof Player))) {
            GlitchEffect.infect(e);
        }
    }

    /** El nucleo (cubo amarillo y negro) aparece encima del origen. Romperlo mata la plaga. */
    private static void placeCore(ServerLevel level, GlitchData data, BlockPos origin) {
        BlockPos c = origin.above();
        for (int i = 0; i < 6; i++) {
            BlockState s = level.getBlockState(c);
            if (s.isAir() || s.canBeReplaced()) {
                level.setBlock(c, ModBlocks.GLITCH_CORE.get().defaultBlockState(), 3);
                data.corePos = c.immutable();
                data.setDirty();
                return;
            }
            c = c.above();
        }
        data.corePos = null; // sin espacio: se puede terminar con /glitch kill
        data.setDirty();
    }

    /** La plaga muere: todo se restaura poco a poco y la arana desaparece. */
    public static void kill(ServerLevel level) {
        GlitchData data = GlitchData.get(level);
        data.active = false;
        data.dying = true;
        data.spiderStarted = false;
        data.spiderSpawned = false;
        data.spiderProgress = 0;
        data.corePos = null;
        data.setDirty();

        ServerLevel dim = level.getServer().getLevel(data.dimension);
        if (dim != null && data.origin != null) {
            AABB box = new AABB(data.origin).inflate(256);
            for (GlitchSpiderEntity spider : dim.getEntitiesOfClass(GlitchSpiderEntity.class, box)) {
                spider.kill();
            }
            // las criaturas dejan de estar infectadas
            for (LivingEntity e : dim.getEntitiesOfClass(LivingEntity.class, box,
                    o -> !(o instanceof Player) && o.hasEffect(ModEffects.GLITCH.get()))) {
                e.removeEffect(ModEffects.GLITCH.get());
            }
        }
        announce(level, "message.glitchplague.plague_dead");
    }

    /** Restaura un lote de bloques corruptos por tick mientras la plaga esta muriendo. */
    public static void cureStep(ServerLevel level, GlitchData data) {
        long[] batch = new long[400];
        int n = 0;
        int scanned = 0;
        for (long l : data.infected) {
            if (++scanned > 20000) break;
            if (level.isLoaded(BlockPos.of(l))) {
                batch[n++] = l;
                if (n == batch.length) break;
            }
        }
        for (int i = 0; i < n; i++) {
            BlockPos p = BlockPos.of(batch[i]);
            GlitchBlock.restore(level, p);
            data.infected.remove(batch[i]);
        }
        if (data.infected.isEmpty()) {
            data.dying = false;
        }
        data.setDirty();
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
            if (level.getBlockState(p).getBlock() instanceof GlitchBlock) {
                GlitchBlock.restore(level, p.immutable());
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
            GlitchBlock.place(level, p, true, true);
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
            if (level.getBlockState(p).getBlock() instanceof GlitchBlock) {
                GlitchBlock.restore(level, p);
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

    public static void announce(ServerLevel level, String key) {
        for (ServerPlayer player : level.players()) {
            player.displayClientMessage(Component.translatable(key), true);
        }
    }
}
