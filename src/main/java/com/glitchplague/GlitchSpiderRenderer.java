package com.glitchplague;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.resources.ResourceLocation;

/** Dibuja la Arana Glitch: modelo de arana, muy ampliado, con textura corrupta. */
public class GlitchSpiderRenderer extends SpiderRenderer<GlitchSpiderEntity> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(GlitchPlagueMod.MODID, "textures/entity/glitch_spider.png");

    public GlitchSpiderRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = GlitchSpiderEntity.SCALE;
    }

    @Override
    protected void scale(GlitchSpiderEntity entity, PoseStack poseStack, float partialTick) {
        float s = GlitchSpiderEntity.SCALE;
        poseStack.scale(s, s, s);
    }

    @Override
    public ResourceLocation getTextureLocation(GlitchSpiderEntity entity) {
        return TEXTURE;
    }
}
