package com.glitchplague;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Eventos del bus del mod (registro de atributos). */
@Mod.EventBusSubscriber(modid = GlitchPlagueMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.GLITCH_SPIDER.get(), GlitchSpiderEntity.createGlitchAttributes().build());
    }
}
