package com.glitchplague;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

/**
 * Capa de infeccion: cubre a la criatura con la textura checker magenta/negra brillante.
 * En criaturas la textura sube poco a poco: patas, torso, brazos y al final la cabeza.
 */
public class GlitchLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

    private static final ResourceLocation CHECKER =
            new ResourceLocation(GlitchPlagueMod.MODID, "textures/entity/glitch_overlay.png");

    public GlitchLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        MobEffectInstance inst = entity.getEffect(ModEffects.GLITCH.get());
        if (inst == null || entity.isInvisible()) return;

        // progreso de la infeccion: 0 = recien contagiada, 1 = cubierta por completo
        float progress = 1.0f;
        if (inst.getAmplifier() >= 1) {
            float elapsed = GlitchEffect.MOB_DURATION - inst.getDuration() + partialTick;
            progress = Mth.clamp(elapsed / GlitchEffect.STAGE_TICKS, 0.0f, 1.0f);
        }
        if (progress <= 0.0f) return;

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(CHECKER));
        if (progress < 1.0f) {
            // linea de corte en unidades del modelo (pies en y=24, hacia arriba es menor)
            Matrix4f inverse = new Matrix4f(poseStack.last().pose()).invert();
            float yCut = 24.0f - progress * entity.getBbHeight() * 16.0f * 1.1f;
            consumer = new ClippedConsumer(consumer, inverse, yCut);
        }
        getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
