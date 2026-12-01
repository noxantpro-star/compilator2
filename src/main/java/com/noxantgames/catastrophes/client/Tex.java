package com.noxantgames.catastrophes.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/** Toutes les textures sont générées par code (bruit procédural) : aucun fichier PNG à fournir. */
final class Tex {
    static ResourceLocation GLOW, BEAM, SMOKE, FIRE, RING, WAVE, STORM, CLOUDT;
    private static boolean ready;

    private Tex() {}

    interface Px { int at(float u, float v); }

    static float sm(float a, float b, float x) {
        float t = Math.max(0, Math.min(1, (x - a) / (b - a)));
        return t * t * (3 - 2 * t);
    }

    static float hash(int x, int y, int s) {
        int h = x * 374761393 + y * 668265263 + s * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xffff) / 65535f;
    }

    private static float lat(int x, int y, int s, int px, int py) {
        if (px > 0) x = Math.floorMod(x, px);
        if (py > 0) y = Math.floorMod(y, py);
        return hash(x, y, s);
    }

    static float vn(float x, float y, int s, int px, int py) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y);
        float fx = x - xi, fy = y - yi;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        float a = lat(xi, yi, s, px, py), b = lat(xi + 1, yi, s, px, py);
        float c = lat(xi, yi + 1, s, px, py), d = lat(xi + 1, yi + 1, s, px, py);
        return (a + (b - a) * fx) + ((c + (d - c) * fx) - (a + (b - a) * fx)) * fy;
    }

    static float fbm(float x, float y, int s, int oct, int px, int py) {
        float sum = 0, amp = 0.5f, norm = 0, f = 1;
        for (int i = 0; i < oct; i++) {
            sum += amp * vn(x * f, y * f, s + i * 7, px > 0 ? px * (int) f : 0, py > 0 ? py * (int) f : 0);
            norm += amp; amp *= 0.5f; f *= 2;
        }
        return sum / norm;
    }

    static int c(int r, int g, int b, float a) {
        r = Math.max(0, Math.min(255, r)); g = Math.max(0, Math.min(255, g)); b = Math.max(0, Math.min(255, b));
        int ai = (int) (Math.max(0, Math.min(1, a)) * 255);
        return (ai << 24) | (b << 16) | (g << 8) | r;
    }

    private static ResourceLocation make(String name, int size, Px p) {
        NativeImage img = new NativeImage(size, size, false);
        for (int y = 0; y < size; y++)
            for (int x = 0; x < size; x++)
                img.setPixelRGBA(x, y, p.at((x + 0.5f) / size, (y + 0.5f) / size));
        DynamicTexture t = new DynamicTexture(img);
        t.setFilter(true, false);
        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("catastrophes", name);
        Minecraft.getInstance().getTextureManager().register(rl, t);
        return rl;
    }

    static void init() {
        if (ready) return;
        ready = true;
        GLOW = make("glow", 128, (u, v) -> {
            float r = (float) Math.sqrt((u - .5f) * (u - .5f) + (v - .5f) * (v - .5f)) * 2;
            return c(255, 255, 255, (float) Math.pow(Math.max(0, 1 - r), 2.2));
        });
        BEAM = make("beam", 128, (u, v) -> {
            float d = Math.abs(u - .5f) * 2;
            float core = (float) Math.exp(-d * d * 6), soft = (float) Math.exp(-d * d * 1.5) * 0.35f;
            float n = fbm(u * 6, v * 3, 11, 3, 0, 0);
            return c(255, 255, 255, (core + soft) * (0.75f + 0.25f * n) * (1 - sm(0.9f, 1f, d)));
        });
        SMOKE = make("smoke", 256, (u, v) -> {
            float r = (float) Math.sqrt((u - .5f) * (u - .5f) + (v - .5f) * (v - .5f)) * 2;
            float m = 1 - sm(0.35f, 1f, r);
            float n = fbm(u * 5, v * 5, 21, 5, 0, 0);
            float s = 0.55f + 0.45f * n;
            return c((int) (255 * s), (int) (255 * s), (int) (255 * s), m * (0.25f + 1.0f * n));
        });
        FIRE = make("fire", 256, (u, v) -> {
            float r = (float) Math.sqrt((u - .5f) * (u - .5f) + (v - .5f) * (v - .5f)) * 2;
            float n = fbm(u * 4 + 3, v * 4, 31, 4, 0, 0);
            float m = 1 - sm(0.2f, 1f, r);
            float i = Math.max(0, Math.min(1, m * (0.45f + n) * 1.5f));
            return c(255, (int) (120 + 135 * i * i), (int) (40 + 120 * i * i * i), i);
        });
        RING = make("ring", 256, (u, v) -> {
            float dx = u - .5f, dy = v - .5f, r = (float) Math.sqrt(dx * dx + dy * dy) * 2;
            float th = (float) Math.atan2(dy, dx);
            float n = fbm((float) Math.cos(th) * 3 + 5, (float) Math.sin(th) * 3 + 5, 41, 3, 0, 0);
            float d = Math.abs(r - 0.9f);
            float a = (float) Math.exp(-d * d * 900) * (0.55f + 0.7f * n);
            if (r < 0.9f) a += 0.12f * (float) Math.pow(r / 0.9f, 3) * n;
            if (r > 1f) a = 0;
            return c(255, 255, 255, a);
        });
        WAVE = make("wave", 256, (u, v) -> {
            float n1 = fbm(u * 8, v * 6, 51, 4, 8, 0), st = fbm(u * 16, v * 2, 52, 3, 16, 0);
            float lum = 0.55f + 0.45f * st;
            float foam = sm(0.78f, 0.98f, v) * (0.4f + 0.9f * n1) + 0.15f * n1 * sm(0.4f, 0.8f, v);
            foam = Math.min(1, foam);
            float g = lum + (1 - lum) * foam;
            int gi = (int) (g * 255);
            return c(gi, gi, gi, 0.9f);
        });
        STORM = make("storm", 256, (u, v) -> {
            float dx = u - .5f, dy = v - .5f, rho = (float) Math.sqrt(dx * dx + dy * dy) * 2;
            float th = (float) Math.atan2(dy, dx);
            float sx = rho * (float) Math.cos(th + rho * 7) * 6, sy = rho * (float) Math.sin(th + rho * 7) * 6;
            float n = fbm(sx + 10, sy + 10, 61, 5, 0, 0);
            float a = Math.max(0, Math.min(1, n * 1.6f - 0.2f)) * sm(0.07f, 0.2f, rho) * (1 - sm(0.7f, 1f, rho));
            int g = (int) (70 + 90 * n);
            return c(g, g, g + 8, a);
        });
        CLOUDT = make("cloudt", 256, (u, v) -> {
            float n = fbm(u * 6, v * 3, 71, 5, 6, 3);
            int g = (int) (120 + 100 * n);
            return c(g, g, g, Math.max(0, Math.min(1, (n - 0.3f) * 2.2f)));
        });
    }
}
