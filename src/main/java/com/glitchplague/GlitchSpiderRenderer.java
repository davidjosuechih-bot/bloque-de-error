package com.glitchplague;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Dibuja la Arana Glitch: negra con parches magenta, siempre brillante. */
public class GlitchSpiderRenderer extends MobRenderer<GlitchSpiderEntity, GlitchSpiderModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(GlitchPlagueMod.MODID, "textures/entity/glitch_spider.png");

    public GlitchSpiderRenderer(EntityRendererProvider.Context context) {
        super(context, new GlitchSpiderModel(context.bakeLayer(GlitchSpiderModel.LAYER)), 3.0f);
    }

    @Override
    protected void scale(GlitchSpiderEntity entity, PoseStack poseStack, float partialTick) {
        float s = GlitchSpiderEntity.MODEL_SCALE;
        poseStack.scale(s, s, s);
    }

    /** Brilla en la oscuridad. */
    @Override
    protected int getBlockLightLevel(GlitchSpiderEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(GlitchSpiderEntity entity) {
        return TEXTURE;
    }
}
