package com.glitchplague;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    private ModEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GlitchPlagueMod.MODID);

    public static final RegistryObject<EntityType<GlitchSpiderEntity>> GLITCH_SPIDER =
            ENTITIES.register("glitch_spider",
                    () -> EntityType.Builder.of(GlitchSpiderEntity::new, MobCategory.MONSTER)
                            .sized(3.2f, 7.8f)
                            .clientTrackingRange(16)
                            .fireImmune()
                            .build("glitch_spider"));
}
