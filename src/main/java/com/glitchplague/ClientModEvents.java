package com.glitchplague;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Eventos del bus del mod, solo en el cliente (render de la arana y capa de infeccion). */
@Mod.EventBusSubscriber(modid = GlitchPlagueMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GLITCH_SPIDER.get(), GlitchSpiderRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GlitchSpiderModel.LAYER, GlitchSpiderModel::createBodyLayer);
    }

    /** Agrega la capa de infeccion a todas las criaturas (y a los jugadores). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            if (type == ModEntities.GLITCH_SPIDER.get()) continue;
            Object renderer = null;
            try {
                renderer = event.getRenderer((EntityType) type);
            } catch (Throwable ignored) {
                // algunos tipos no tienen render
            }
            if (renderer instanceof LivingEntityRenderer living) {
                living.addLayer(new GlitchLayer((RenderLayerParent) living));
            }
        }
        for (String skin : event.getSkins()) {
            Object renderer = event.getSkin(skin);
            if (renderer instanceof LivingEntityRenderer living) {
                living.addLayer(new GlitchLayer((RenderLayerParent) living));
            }
        }
    }
}
