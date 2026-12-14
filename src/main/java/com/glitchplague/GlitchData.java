package com.glitchplague;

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
    /** Radio maximo de propagacion desde el origen (seguridad para no devorar todo el mundo). */
    public int radius = 40;
    public int biomass = 0;
    public int biomassNeeded = 20;
    public boolean spiderStarted = false;
    public int spiderProgress = 0;
    public boolean spiderSpawned = false;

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
        d.radius = tag.contains("Radius") ? tag.getInt("Radius") : 40;
        d.biomass = tag.getInt("Biomass");
        d.biomassNeeded = tag.contains("BiomassNeeded") ? tag.getInt("BiomassNeeded") : 20;
        d.spiderStarted = tag.getBoolean("SpiderStarted");
        d.spiderProgress = tag.getInt("SpiderProgress");
        d.spiderSpawned = tag.getBoolean("SpiderSpawned");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Active", active);
        tag.putString("Dimension", dimension.location().toString());
        if (origin != null) tag.putLong("Origin", origin.asLong());
        if (hive != null) tag.putLong("Hive", hive.asLong());
        tag.putInt("Radius", radius);
        tag.putInt("Biomass", biomass);
        tag.putInt("BiomassNeeded", biomassNeeded);
        tag.putBoolean("SpiderStarted", spiderStarted);
        tag.putInt("SpiderProgress", spiderProgress);
        tag.putBoolean("SpiderSpawned", spiderSpawned);
        return tag;
    }
}
