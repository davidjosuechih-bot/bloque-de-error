package com.glitchplague;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Plano de la arana gigante. Se genera de forma determinista a partir de la
 * posicion de la colmena, asi que solo hace falta guardar el progreso (indice).
 * Orden de construccion: patas (de abajo hacia arriba), abdomen, torax, cabeza y ojos.
 */
public record SpiderBlueprint(List<BlockPos> blocks, Set<BlockPos> eyes) {

    private static final int BODY_Y = 12;

    public static SpiderBlueprint build(BlockPos o) {
        LinkedHashSet<BlockPos> set = new LinkedHashSet<>();
        Set<BlockPos> eyes = new HashSet<>();

        double[] attachZ = {-4.0, -1.5, 1.0, 3.5};
        double[] spreadZ = {-9.0, -3.5, 3.5, 9.0};

        // 8 patas: pie en el suelo -> rodilla alta -> cadera en el cuerpo
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) {
                Vec3 hip = new Vec3(side * 3, BODY_Y, attachZ[i]);
                Vec3 knee = new Vec3(side * 10, BODY_Y + 7, attachZ[i] + spreadZ[i] * 0.5);
                Vec3 foot = new Vec3(side * 16, 0, attachZ[i] + spreadZ[i]);
                line(set, o, foot, knee);
                line(set, o, knee, hip);
            }
        }

        // cuerpo hueco: abdomen, torax y cabeza
        ellipsoid(set, o, 0, BODY_Y, 8, 5, 4.5, 7);
        ellipsoid(set, o, 0, BODY_Y, -2.5, 3.5, 3.5, 3.5);
        ellipsoid(set, o, 0, BODY_Y, -7, 2.5, 2.5, 2.5);

        // ojos brillantes
        int[][] eyeOffsets = {{-1, 1, -10}, {1, 1, -10}, {-2, 0, -9}, {2, 0, -9}};
        for (int[] e : eyeOffsets) {
            BlockPos p = o.offset(e[0], BODY_Y + e[1], e[2]);
            set.add(p);
            eyes.add(p);
        }
        return new SpiderBlueprint(new ArrayList<>(set), eyes);
    }

    private static void line(Set<BlockPos> set, BlockPos o, Vec3 a, Vec3 b) {
        int steps = Math.max(1, (int) Math.ceil(a.distanceTo(b) * 2));
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            int x = (int) Math.round(a.x + (b.x - a.x) * t);
            int y = (int) Math.round(a.y + (b.y - a.y) * t);
            int z = (int) Math.round(a.z + (b.z - a.z) * t);
            set.add(o.offset(x, y, z));
        }
    }

    private static void ellipsoid(Set<BlockPos> set, BlockPos o,
                                  double cx, double cy, double cz,
                                  double rx, double ry, double rz) {
        for (int y = (int) Math.floor(cy - ry); y <= Math.ceil(cy + ry); y++) {
            for (int x = (int) Math.floor(cx - rx); x <= Math.ceil(cx + rx); x++) {
                for (int z = (int) Math.floor(cz - rz); z <= Math.ceil(cz + rz); z++) {
                    double dx = (x - cx) / rx;
                    double dy = (y - cy) / ry;
                    double dz = (z - cz) / rz;
                    double d2 = dx * dx + dy * dy + dz * dz;
                    if (d2 <= 1.0 && d2 >= 0.5) { // cascaron hueco
                        set.add(o.offset(x, y, z));
                    }
                }
            }
        }
    }
}
