package com.glitchplague;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Deja pasar solo los cuadrilateros del modelo que estan por debajo de una altura
 * (en unidades del modelo, con y hacia abajo y los pies en y=24). Asi la textura infectada
 * "sube" por el cuerpo: primero las patas, luego el torso, los brazos y por ultimo la cabeza.
 */
public class ClippedConsumer implements VertexConsumer {

    private final VertexConsumer delegate;
    private final Matrix4f inverse;
    private final float yCut;

    private final float[][] vertices = new float[4][12];
    private final int[][] ints = new int[4][2];
    private final Vector4f tmp = new Vector4f();
    private int count = 0;

    public ClippedConsumer(VertexConsumer delegate, Matrix4f inverse, float yCut) {
        this.delegate = delegate;
        this.inverse = inverse;
        this.yCut = yCut;
    }

    /** ModelPart dibuja cada vertice con esta llamada; juntamos 4 por cuadrilatero. */
    @Override
    public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                       float texU, float texV, int overlayUV, int lightmapUV,
                       float normalX, float normalY, float normalZ) {
        float[] f = vertices[count];
        f[0] = x; f[1] = y; f[2] = z;
        f[3] = red; f[4] = green; f[5] = blue; f[6] = alpha;
        f[7] = texU; f[8] = texV;
        f[9] = normalX; f[10] = normalY; f[11] = normalZ;
        ints[count][0] = overlayUV;
        ints[count][1] = lightmapUV;
        if (++count == 4) {
            count = 0;
            flush();
        }
    }

    private void flush() {
        float sum = 0f;
        for (int i = 0; i < 4; i++) {
            tmp.set(vertices[i][0], vertices[i][1], vertices[i][2], 1.0f);
            inverse.transform(tmp);
            sum += tmp.y() * 16.0f; // unidades del modelo
        }
        if (sum / 4.0f < yCut) return; // por encima de la linea de corte: todavia sin infectar
        for (int i = 0; i < 4; i++) {
            float[] f = vertices[i];
            delegate.vertex(f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8],
                    ints[i][0], ints[i][1], f[9], f[10], f[11]);
        }
    }

    // --- metodos obligatorios de la interfaz (no los usa ModelPart, pasan directo) ---

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        return delegate.vertex(x, y, z);
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        return delegate.color(red, green, blue, alpha);
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        return delegate.uv(u, v);
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        return delegate.overlayCoords(u, v);
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        return delegate.uv2(u, v);
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        return delegate.normal(x, y, z);
    }

    @Override
    public void endVertex() {
        delegate.endVertex();
    }

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
        delegate.defaultColor(red, green, blue, alpha);
    }

    @Override
    public void unsetDefaultColor() {
        delegate.unsetDefaultColor();
    }
}
