package com.oceanboat;

import java.lang.reflect.Field;

/** Rumus ombak yang SAMA dengan gbuffers_water.vsh (OceanWaves). */
public class WaveMath {
    public static float height = 1.5f;
    public static float speed = 1.0f;
    public static float tilt = 1.0f;
    public static boolean onlyWithShader = true;

    private static final double Q = 0.7;
    private static final double[] L = {28.0, 16.0, 10.0, 6.5};
    private static final double[] A0 = {0.45, 0.25, 0.12, 0.07};
    private static final double[] DX = new double[4];
    private static final double[] DZ = new double[4];
    private static final long START = System.nanoTime();

    private static Field timeField;
    private static Field packField;

    static {
        double[][] d = {{1.0, 0.3}, {0.4, 1.0}, {-0.7, 0.8}, {0.9, -0.5}};
        for (int i = 0; i < 4; i++) {
            double len = Math.sqrt(d[i][0] * d[i][0] + d[i][1] * d[i][1]);
            DX[i] = d[i][0] / len;
            DZ[i] = d[i][1] / len;
        }
    }

    /** Cari variabel waktu OptiFine lewat reflection, supaya ombak sinkron dengan shader. */
    public static void init() {
        String[] names = {"net.optifine.shaders.Shaders", "shadersmod.client.Shaders"};
        for (String n : names) {
            try {
                Class<?> cls = Class.forName(n, false, WaveMath.class.getClassLoader());
                try {
                    timeField = cls.getDeclaredField("frameTimeCounter");
                    timeField.setAccessible(true);
                } catch (Throwable ignored) { timeField = null; }
                try {
                    packField = cls.getDeclaredField("shaderPackLoaded");
                    packField.setAccessible(true);
                } catch (Throwable ignored) { packField = null; }
                if (timeField != null) return;
            } catch (Throwable ignored) { }
        }
    }

    public static boolean active() {
        if (!onlyWithShader) return true;
        if (packField == null) return true; // OptiFine tidak terdeteksi: tetap aktif
        try {
            return packField.getBoolean(null);
        } catch (Throwable t) {
            return true;
        }
    }

    public static float time() {
        if (timeField != null) {
            try { return timeField.getFloat(null); } catch (Throwable ignored) { }
        }
        return (float) (((System.nanoTime() - START) / 1.0e9) % 3600.0);
    }

    /** return {dispX, dispY, dispZ, slopeX, slopeZ} di titik (x,z) */
    private static double[] waveAt(double x, double z, float t) {
        double dx = 0, dy = 0, dz = 0, gx = 0, gz = 0;
        for (int i = 0; i < 4; i++) {
            double A = A0[i] * height;
            double k = 6.28318 / L[i];
            double w = Math.sqrt(9.8 * k) * speed;
            double th = k * (DX[i] * x + DZ[i] * z) - w * t;
            double s = Math.sin(th), c = Math.cos(th);
            dx += Q * A * DX[i] * c;
            dz += Q * A * DZ[i] * c;
            dy += A * s;
            gx += DX[i] * k * A * c;
            gz += DZ[i] * k * A * c;
        }
        return new double[]{dx, dy, dz, gx, gz};
    }

    /** return {offsetY, slopeX, slopeZ} untuk titik dunia (x,z). */
    public static double[] sample(double x, double z, float t) {
        double qx = x, qz = z;
        for (int i = 0; i < 2; i++) {      // cari titik asal yang jatuh di (x,z) setelah bergeser horizontal
            double[] d = waveAt(qx, qz, t);
            qx = x - d[0];
            qz = z - d[2];
        }
        double[] d = waveAt(qx, qz, t);
        return new double[]{d[1] - 0.25 * height, d[3], d[4]};
    }
}
