package com.glitchplague;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Modelo de la Arana Glitch: cuerpo pequeno muy en alto sobre 8 patas largas y finas
 * que suben en diagonal y luego caen casi rectas hasta el suelo.
 * Sin escalar mide ~11 bloques de alto (1 bloque = 16 unidades).
 */
public class GlitchSpiderModel extends EntityModel<GlitchSpiderEntity> {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(GlitchPlagueMod.MODID, "glitch_spider"), "main");

    private static final float[] BASE_YAW = {0.55f, 0.18f, -0.18f, -0.55f};
    private static final float[] LEG_Z = {-18f, -6f, 6f, 18f};

    private final ModelPart root;
    private final ModelPart[] rightLegs = new ModelPart[4];
    private final ModelPart[] leftLegs = new ModelPart[4];

    public GlitchSpiderModel(ModelPart root) {
        this.root = root;
        for (int i = 0; i < 4; i++) {
            rightLegs[i] = root.getChild("right_leg" + i);
            leftLegs[i] = root.getChild("left_leg" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();

        // El suelo esta en y=24; el cuerpo queda a 144 unidades (9 bloques) del suelo.
        PartDefinition body = r.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(24, 16).addBox(-12f, -8f, -12f, 24f, 16f, 24f),
                PartPose.offset(0f, -120f, 0f));
        body.addOrReplaceChild("abdomen",
                CubeListBuilder.create().texOffs(24, 64).addBox(-20f, -12f, 0f, 40f, 28f, 44f),
                PartPose.offset(0f, -2f, 12f));
        body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(24, 144).addBox(-10f, -8f, -20f, 20f, 16f, 20f),
                PartPose.offset(0f, 0f, -12f));

        for (int i = 0; i < 4; i++) {
            // pata derecha: sube 26 grados hasta la rodilla y cae casi recta (15 grados hacia afuera)
            PartDefinition rl = r.addOrReplaceChild("right_leg" + i, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(12f, -120f, LEG_Z[i], 0f, BASE_YAW[i], 0f));
            PartDefinition ru = rl.addOrReplaceChild("upper",
                    CubeListBuilder.create().texOffs(0, 0).addBox(0f, -2f, -2f, 56f, 4f, 4f),
                    PartPose.rotation(0f, 0f, -0.45f));
            ru.addOrReplaceChild("lower",
                    CubeListBuilder.create().texOffs(0, 16).addBox(-2f, 0f, -2f, 4f, 174f, 4f),
                    PartPose.offsetAndRotation(56f, 0f, 0f, 0f, 0f, 0.188f));

            // pata izquierda: espejo
            PartDefinition ll = r.addOrReplaceChild("left_leg" + i, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(-12f, -120f, LEG_Z[i], 0f, -BASE_YAW[i], 0f));
            PartDefinition lu = ll.addOrReplaceChild("upper",
                    CubeListBuilder.create().texOffs(0, 0).addBox(-56f, -2f, -2f, 56f, 4f, 4f),
                    PartPose.rotation(0f, 0f, 0.45f));
            lu.addOrReplaceChild("lower",
                    CubeListBuilder.create().texOffs(0, 16).addBox(-2f, 0f, -2f, 4f, 174f, 4f),
                    PartPose.offsetAndRotation(-56f, 0f, 0f, 0f, 0f, -0.188f));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(GlitchSpiderEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float t = limbSwing * 1.1f;
        for (int i = 0; i < 4; i++) {
            float phase = i * (Mth.PI / 2f);
            float swingR = Mth.cos(t + phase) * 0.35f * limbSwingAmount;
            float swingL = Mth.cos(t + phase + Mth.PI) * 0.35f * limbSwingAmount;
            float liftR = Math.max(0f, Mth.sin(t + phase)) * 0.25f * limbSwingAmount;
            float liftL = Math.max(0f, Mth.sin(t + phase + Mth.PI)) * 0.25f * limbSwingAmount;

            rightLegs[i].yRot = BASE_YAW[i] + swingR;
            rightLegs[i].zRot = -liftR;
            leftLegs[i].yRot = -(BASE_YAW[i] + swingL);
            leftLegs[i].zRot = liftL;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
