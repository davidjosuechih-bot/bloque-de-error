package com.glitchplague;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    private ModEffects() {}

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, GlitchPlagueMod.MODID);

    public static final RegistryObject<MobEffect> GLITCH = EFFECTS.register("glitch", GlitchEffect::new);
}
