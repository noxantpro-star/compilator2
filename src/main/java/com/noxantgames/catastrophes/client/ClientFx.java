package com.noxantgames.catastrophes.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.noxantgames.catastrophes.FxPayload;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.phys.Vec3;

public final class ClientFx {
    abstract static class Effect {
        final long t0 = System.nanoTime();
        abstract void render(double t);
        abstract boolean done(double t);
        int hud(Vec3 p, double t) { return 0; }
        float shake(Vec3 p, double t) { return 0; }
    }

    private static final List<Effect> FX = new ArrayList<>();
    private static float jx, jy;

    private ClientFx() {}

    static double now(Effect e) { return (System.nanoTime() - e.t0) / 1e9; }

    public static void spawn(FxPayload p) {
        switch (p.kind()) {
            case -1 -> FX.clear();
            case 0 -> FX.add(new Effects.Meteor(p));
            case 1 -> FX.add(new Effects.TsunamiFx(p));
            case 2 -> FX.add(new Effects.HurricaneFx(p));
            case 3 -> FX.add(new Effects.Nuke(p));
            case 4 -> FX.add(new Effects.QuakeFx(p));
            case 5 -> FX.add(new Effects.PlantFx(p));
            default -> { }
        }
    }

    public static void render(WorldRenderContext ctx) {
        if (FX.isEmpty() || Minecraft.getInstance().level == null) return;
        Tex.init();
        Gfx.frame(ctx.matrixStack().last().pose(), ctx.camera());
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        FogRenderer.setupNoFog();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        for (Effect e : FX) e.render(now(e));
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    public static void hud(GuiGraphics g, DeltaTracker dt) {
        LocalPlayer pl = Minecraft.getInstance().player;
        if (pl == null || FX.isEmpty()) return;
        Vec3 p = pl.position();
        int w = g.guiWidth(), h = g.guiHeight();
        for (Effect e : FX) {
            int c = e.hud(p, now(e));
            if ((c >>> 24) > 2) g.fill(0, 0, w, h, c);
        }
    }

    public static void tick(Minecraft mc) {
        LocalPlayer pl = mc.player;
        if (pl == null || mc.level == null) { FX.clear(); jx = jy = 0; return; }
        if (jx != 0 || jy != 0) {
            pl.setYRot(pl.getYRot() - jx);
            pl.setXRot(pl.getXRot() - jy);
            jx = jy = 0;
        }
        Vec3 p = pl.position();
        float s = 0;
        for (Effect e : FX) s += e.shake(p, now(e));
        FX.removeIf(e -> e.done(now(e)));
        if (s > 0.02f) {
            s = Math.min(s, 3f);
            jx = (float) ((Math.random() * 2 - 1) * s);
            jy = (float) ((Math.random() * 2 - 1) * s * 0.7);
            pl.setYRot(pl.getYRot() + jx);
            pl.setXRot(pl.getXRot() + jy);
        }
    }
}
