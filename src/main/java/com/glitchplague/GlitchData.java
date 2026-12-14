package com.glitchplague;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/** Estado global de la plaga, guardado con el mundo (siempre en el Overworld). */
public class GlitchData extends SavedData {
    public static final String NAME = "glitchplague_data";

    public boolean active = false;
    public ResourceKey<Level> dimension = Level.OVERWORLD;
    public BlockPos origin = null;
    public BlockPos hive = null;
    /** Posicion del nucleo: si se rompe, la infeccion muere. */
    public BlockPos corePos = null;
    /** Radio maximo de propagacion desde el origen (seguridad para no devorar todo el mundo). */
    public int radius = 40;
    public int biomass = 0;
    public int biomassNeeded = 20;
    public boolean spiderStarted = false;
    public int spiderProgress = 0;
    public boolean spiderSpawned = false;
    /** true mientras se estan restaurando los bloques tras morir la infeccion. */
    public boolean dying = false;
    /** Posiciones (BlockPos.asLong) de todos los bloques corruptos, para poder curarlos. */
    public final LongOpenHashSet infected = new LongOpenHashSet();

    public static GlitchData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(GlitchData::load, GlitchData::new, NAME);
    }

    public boolean inRange(BlockPos pos) {
        return origin == null || origin.distSqr(pos) <= (double) radius * radius;
    }

    public static GlitchData load(CompoundTag tag) {
        GlitchData d = new GlitchData();
        d.active = tag.getBoolean("Active");
        if (tag.contains("Dimension")) {
            d.dimension = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(tag.getString("Dimension")));
        }
        if (tag.contains("Origin")) d.origin = BlockPos.of(tag.getLong("Origin"));
        if (tag.contains("Hive")) d.hive = BlockPos.of(tag.getLong("Hive"));
        if (tag.contains("Core")) d.corePos = BlockPos.of(tag.getLong("Core"));
        d.radius = tag.contains("Radius") ? tag.getInt("Radius") : 40;
        d.biomass = tag.getInt("Biomass");
        d.biomassNeeded = tag.contains("BiomassNeeded") ? tag.getInt("BiomassNeeded") : 20;
        d.spiderStarted = tag.getBoolean("SpiderStarted");
        d.spiderProgress = tag.getInt("SpiderProgress");
        d.spiderSpawned = tag.getBoolean("SpiderSpawned");
        d.dying = tag.getBoolean("Dying");
        for (long l : tag.getLongArray("Infected")) {
            d.infected.add(l);
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Active", active);
        tag.putString("Dimension", dimension.location().toString());
        if (origin != null) tag.putLong("Origin", origin.asLong());
        if (hive != null) tag.putLong("Hive", hive.asLong());
        if (corePos != null) tag.putLong("Core", corePos.asLong());
        tag.putInt("Radius", radius);
        tag.putInt("Biomass", biomass);
        tag.putInt("BiomassNeeded", biomassNeeded);
        tag.putBoolean("SpiderStarted", spiderStarted);
        tag.putInt("SpiderProgress", spiderProgress);
        tag.putBoolean("SpiderSpawned", spiderSpawned);
        tag.putBoolean("Dying", dying);
        tag.putLongArray("Infected", infected.toLongArray());
        return tag;
    }
}
