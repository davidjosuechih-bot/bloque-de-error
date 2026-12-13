package com.glitchplague;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Temblor de camara mientras el jugador esta contagiado. */
@Mod.EventBusSubscriber(modid = GlitchPlagueMod.MODID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.hasEffect(ModEffects.GLITCH.get())) return;

        float t = player.tickCount + (float) event.getPartialTick();
        float shake = (float) (Math.sin(t * 1.7) * 2.5 + Math.sin(t * 7.3) * 1.2);
        event.setRoll(event.getRoll() + shake);
        event.setYaw(event.getYaw() + (float) Math.sin(t * 3.1) * 0.6f);
        event.setPitch(event.getPitch() + (float) Math.sin(t * 2.3) * 0.6f);
    }
}
