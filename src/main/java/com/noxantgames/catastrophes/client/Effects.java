package com.noxantgames.catastrophes.client;

import com.noxantgames.catastrophes.FxPayload;
import java.util.Random;
import net.minecraft.world.phys.Vec3;

/** Les 6 catastrophes, rendues côté client avec textures procédurales, lumière additive et flashs. */
final class Effects {
    private Effects() {}

    static final double TAU = Math.PI * 2;

    static double h(int i, int s) { return Tex.hash(i, s, 777); }

    static double dist2d(Vec3 p, double x, double z) {
        return Math.sqrt((p.x - x) * (p.x - x) + (p.z - z) * (p.z - z));
    }

    /** Champignon de fumée : tige + chapeau en volutes, braises orange qui refroidissent en gris. */
    static void mushroom(double x, double base, double z, double R, double tb, double life) {
        if (tb < 0 || tb > life) return;
        double fade = 1 - Gfx.sm(life - 5, life, tb);
        double top = Math.max(2, Math.min(tb * 60, R * 2.2 + 30));
        double stemR = R * 0.1 + 2.5, capR = R * 0.5 + 8;
        double cs = Math.min(1, tb / 6.0) * Gfx.sm(R * 0.3, R * 0.8, top);
        double heat = Math.max(0, 1 - tb / 10.0);
        Gfx.Puffs p = new Gfx.Puffs();
        for (int i = 0; i < 36; i++) {
            double hf = (i + 0.5) / 36, hy = top * hf, ang = i * 2.4 + tb * 0.4;
            double sway = Math.sin(tb * 0.6 + i * 0.4) * stemR * 0.3;
            int g = (int) ((0.45 + 0.3 * h(i, 1)) * 200);
            int c = Gfx.mix(Gfx.rgb(g, g, g + 4), 0xFF9A46, heat * (1 - hf * 0.4));
            p.add(x + Math.cos(ang) * stemR * 0.35 + sway, base + hy, z + Math.sin(ang) * stemR * 0.35,
                    stemR * (2.6 + 1.2 * (1 - hf)), i * 1.7 + tb * 0.1, c, 0.8 * fade);
        }
        if (cs > 0.02) {
            for (int i = 0; i < 90; i++) {
                double phi = h(i, 11) * TAU + tb * 0.15, psi = h(i, 12) * TAU;
                double rr = (capR * 0.75 + capR * 0.38 * Math.cos(psi)) * cs, yy = capR * 0.38 * Math.sin(psi) * 0.9 * cs;
                double lit = 0.5 + 0.5 * Math.sin(psi);
                int g = (int) (90 + 110 * lit);
                int c = Gfx.mix(Gfx.rgb(g, g, g + 6), 0xFF8A3A, Math.min(1, heat * (0.9 * (1 - lit) + 0.3) + Math.max(0, 1 - tb / 16.0) * 0.2));
                p.add(x + Math.cos(phi) * rr, base + top + yy, z + Math.sin(phi) * rr,
                        capR * 0.5 * (0.6 + 0.5 * h(i, 13)), i * 0.9 + tb * 0.08, c, 0.85 * fade);
            }
            for (int i = 0; i < 30; i++) {
                double phi = h(i, 21) * TAU, rr = capR * 0.6 * Math.sqrt(h(i, 22)) * cs;
                int g = (int) (110 + 60 * h(i, 23));
                p.add(x + Math.cos(phi) * rr, base + top + (h(i, 24) - 0.4) * capR * 0.5 * cs, z + Math.sin(phi) * rr,
                        capR * 0.55, i * 1.3, Gfx.mix(Gfx.rgb(g, g, g + 6), 0xFF9A46, heat * 0.6), 0.7 * fade);
            }
        }
        double skirt = Math.min(tb * 25, R * 1.3);
        for (int i = 0; i < 24; i++) {
            double a = i * TAU / 24 + h(i, 31);
            p.add(x + Math.cos(a) * skirt, base + 2, z + Math.sin(a) * skirt, R * 0.3 + 4, i * 2.1,
                    0x8C7A66, 0.5 * fade * Math.max(0, 1 - tb / life));
        }
        p.flush();
        if (heat > 0.02) {
            Gfx.begin(Tex.FIRE, true);
            for (int i = 0; i < 40; i++) {
                double phi = h(i, 41) * TAU, r;
                double py;
                if (i < 20) { r = capR * 0.5 * Math.sqrt(h(i, 42)) * cs; py = base + top + (h(i, 43) - 0.5) * capR * 0.4 * cs; }
                else { r = stemR * 0.5; py = base + top * h(i, 44) * 0.7; }
                double sz = capR * 0.8 * (0.6 + 0.4 * h(i, 45));
                Gfx.bill(x + Math.cos(phi) * r, py, z + Math.sin(phi) * r, sz, sz, i * 0.9, 0xFFFFFF, heat * 0.6 * fade);
            }
            Gfx.end();
        }
    }

    // ------------------------------------------------------------------ BOMBE
    static final class Nuke extends ClientFx.Effect {
        static final int[] RAD = {20, 32, 46, 64, 90};
        final int lvl; final double x, y, z, R, maxSw, boomT = 81 / 20.0;

        Nuke(FxPayload p) {
            lvl = p.lvl(); x = p.x() + .5; y = p.y(); z = p.z() + .5;
            R = RAD[lvl - 1]; maxSw = R * 2.6;
        }

        @Override boolean done(double t) { return t > boomT + 36; }

        @Override
        void render(double t) {
            if (t < boomT) {
                double hy = y + 130 - 32 * t;
                Gfx.begin(Tex.RING, true);
                Gfx.flat(x, y + 0.3, z, R / 0.9, 0, 0xFF2020, 0.25 + 0.2 * Math.sin(t * 6));
                Gfx.end();
                Gfx.begin(Tex.BEAM, true);
                Gfx.ribbon(x, y, z, x, hy, z, 1.2, 1.2, 0xFF3030, 0.25, 0, 1);
                Gfx.ribbon(x, hy, z, x, hy + 80, z, 5, 0.5, 0xFF8040, 0.9, 0, 1);
                Gfx.end();
                Gfx.begin(Tex.GLOW, true);
                Gfx.bill(x, hy, z, 30, 30, 0, 0xFF4020, 0.55);
                Gfx.bill(x, hy, z, 10, 10, 0, 0xFFE0C0, 1);
                Gfx.end();
                return;
            }
            double tb = t - boomT, cy = y + R * 0.35;
            double fb = Math.min(1, tb), size = R * (0.6 + 2.4 * (1 - (1 - fb) * (1 - fb)));
            double fba = Math.max(0, 1 - tb / 3.5), fl = Math.max(0, 1 - tb * 1.2);
            Gfx.begin(Tex.GLOW, true);
            Gfx.bill(x, cy, z, R * 14, R * 14, 0, 0xFFF2DC, fl);
            Gfx.bill(x, cy, z, size * 2, size * 2, 0, 0xFF9A3C, 0.9 * fba);
            Gfx.bill(x, cy, z, size * 1.2, size * 1.2, 0, 0xFFE6B0, fba);
            Gfx.bill(x, y + 2, z, R * 40, R * 0.9, 0, 0xBFD8FF, Math.max(0, 1 - tb / 1.6));
            Gfx.end();
            if (tb < 3.5) {
                Gfx.begin(Tex.FIRE, true);
                for (int i = 0; i < 30; i++) {
                    double a = h(i, 1) * TAU, b = (h(i, 2) - 0.3) * 1.6, r = size * 0.5 * h(i, 3);
                    Gfx.bill(x + Math.cos(a) * r, cy + Math.sin(b) * r * 0.8, z + Math.sin(a) * r, size * 0.6, size * 0.6, i, 0xFFFFFF, 0.8 * fba);
                }
                Gfx.end();
            }
            double sw = Math.min(maxSw, (3 + lvl * 0.5) * 20 * tb);
            if (sw > 1 && tb < 9) {
                double a = Math.pow(Math.max(0, 1 - sw / maxSw), 0.7);
                Gfx.begin(Tex.RING, true);
                Gfx.flat(x, y + 0.6, z, sw / 0.9, 0, 0xFFFFFF, 0.9 * a);
                Gfx.flat(x, y + 0.7, z, sw * 0.7 / 0.9, 0.7, 0xFF7A30, 0.7 * a);
                Gfx.end();
                Gfx.Puffs pf = new Gfx.Puffs();
                for (int i = 0; i < 40; i++) {
                    double ang = i * TAU / 40 + h(i, 5);
                    pf.add(x + Math.cos(ang) * sw, y + 4, z + Math.sin(ang) * sw, 10 + R * 0.15, i * 1.7, 0x8C7A66, 0.5 * a);
                }
                pf.flush();
            }
            mushroom(x, y + 1, z, R, tb, 35);
        }

        @Override
        int hud(Vec3 p, double t) {
            double tb = t - boomT;
            if (tb < 0) return 0;
            double d = p.distanceTo(new Vec3(x, y, z));
            return Gfx.argb(0xFFFFFF, Math.max(0, 1 - tb / 2.2) * Math.max(0, 1 - d / (R * 12)));
        }

        @Override
        float shake(Vec3 p, double t) {
            double tb = t - boomT;
            if (tb < 0 || tb > 7.5) return 0;
            return (float) (Math.max(0, 1 - p.distanceTo(new Vec3(x, y, z)) / (R * 7)) * (1 - tb / 7.5) * 1.2);
        }
    }

    // ------------------------------------------------------------- METEORITE
    static final class Meteor extends ClientFx.Effect {
        static final int[] CR = {5, 9, 14, 21, 30};
        final int lvl; final double tx, ty, tz, spd, tI, R, sx, sy, sz, dx, dy, dz;

        Meteor(FxPayload p) {
            lvl = p.lvl(); tx = p.x() + .5; ty = p.y() + 1; tz = p.z() + .5;
            double a = new Random(p.seed()).nextDouble() * TAU;
            sx = tx + Math.cos(a) * 140; sy = ty + 240; sz = tz + Math.sin(a) * 140;
            double vx = tx - sx, vy = ty - sy, vz = tz - sz, len = Math.sqrt(vx * vx + vy * vy + vz * vz);
            dx = vx / len; dy = vy / len; dz = vz / len;
            double spt = 3.0 + 0.6 * lvl;
            spd = spt * 20;
            tI = Math.ceil(Math.max(0, (len - (spt + 1)) / spt)) / 20.0;
            R = CR[lvl - 1];
        }

        @Override boolean done(double t) { return t > tI + 13; }

        @Override
        void render(double t) {
            if (t < tI) {
                double hx = sx + dx * spd * t, hy = sy + dy * spd * t, hz = sz + dz * spd * t, s = 5 + lvl * 3;
                Gfx.Puffs pf = new Gfx.Puffs();
                for (int k = 1; k <= 36; k++) {
                    double d = k * 4.0;
                    pf.add(hx - dx * d, hy - dy * d, hz - dz * d, s * 0.6 + k * 0.5, k * 1.3,
                            Gfx.mix(0x6A5A50, 0x303030, k / 36.0), 0.55 * (1 - k / 36.0));
                }
                pf.flush();
                Gfx.begin(Tex.BEAM, true);
                Gfx.ribbon(hx, hy, hz, hx - dx * 140, hy - dy * 140, hz - dz * 140, s * 0.9, 0.5, 0xFF9A40, 0.85, 0, 1);
                Gfx.end();
                Gfx.begin(Tex.FIRE, true);
                for (int i = 0; i < 4; i++)
                    Gfx.bill(hx + Math.sin(t * 9 + i) * s * 0.3, hy + Math.cos(t * 7 + i) * s * 0.3, hz, s * 2.2, s * 2.2, i * 1.7 + t * 5, 0xFFFFFF, 0.9);
                Gfx.end();
                Gfx.begin(Tex.GLOW, true);
                Gfx.bill(hx, hy, hz, s * 7, s * 7, 0, 0xFFB060, 0.7 * (0.8 + 0.2 * Math.sin(t * 40)));
                Gfx.bill(hx, hy, hz, s * 2.5, s * 2.5, 0, 0xFFFFFF, 1);
                Gfx.end();
                return;
            }
            double ta = t - tI, ease = 1 - Math.pow(1 - Math.min(1, ta / 0.8), 2), fs = R * (0.5 + 1.5 * ease);
            Gfx.begin(Tex.GLOW, true);
            Gfx.bill(tx, ty + R * 0.4, tz, R * 10, R * 10, 0, 0xFFE8C8, Math.max(0, 1 - ta * 1.6));
            Gfx.bill(tx, ty + R * 0.4, tz, fs * 2, fs * 2, 0, 0xFF8A30, 0.9 * Math.max(0, 1 - ta / 2.5));
            Gfx.bill(tx, ty + 1.5, tz, R * 24, R * 0.6, 0, 0xFFE0B0, Math.max(0, 1 - ta));
            double fa = Math.max(0, 1 - ta / 3.0);
            for (int i = 0; i < 70 && ta < 3.5; i++) {
                double ang = h(i, 1) * TAU, sp = 10 + 25 * h(i, 2), vy = 12 + 25 * h(i, 3);
                double ey = ty + vy * ta - 10 * ta * ta;
                if (ey < ty) continue;
                Gfx.bill(tx + Math.cos(ang) * sp * ta * 0.6, ey, tz + Math.sin(ang) * sp * ta * 0.6, 1.4, 1.4, 0, 0xFFA040, fa);
            }
            Gfx.end();
            if (ta < 2.5) {
                Gfx.begin(Tex.FIRE, true);
                for (int i = 0; i < 14; i++) {
                    double a = h(i, 5) * TAU, r = fs * 0.6 * h(i, 6);
                    Gfx.bill(tx + Math.cos(a) * r, ty + fs * 0.4 * h(i, 7), tz + Math.sin(a) * r, fs, fs, i, 0xFFFFFF, 0.8 * (1 - ta / 2.5));
                }
                Gfx.end();
            }
            double sw = ta * 50;
            if (ta < 3.5) {
                Gfx.begin(Tex.RING, true);
                Gfx.flat(tx, ty + 0.4, tz, Math.max(1, sw) / 0.9, 0, 0xFFE0B0, 0.85 * (1 - ta / 3.5));
                Gfx.end();
            }
            mushroom(tx, ty, tz, R * 1.4, ta, 12);
        }

        @Override
        int hud(Vec3 p, double t) {
            double ta = t - tI;
            if (ta < 0) return 0;
            return Gfx.argb(0xFFEEDD, Math.max(0, 1 - ta / 1.2) * Math.max(0, 1 - p.distanceTo(new Vec3(tx, ty, tz)) / (R * 14)));
        }

        @Override
        float shake(Vec3 p, double t) {
            double ta = t - tI;
            if (ta < 0 || ta > 2.5) return 0;
            return (float) (Math.max(0, 1 - p.distanceTo(new Vec3(tx, ty, tz)) / (R * 8)) * (1 - ta / 2.5) * 1.1);
        }
    }

    // --------------------------------------------------------------- TSUNAMI
    static final class TsunamiFx extends ClientFx.Effect {
        final int lvl, W; final double H, travel, spd, cx, cz, dx, dz, pX, pZ;

        TsunamiFx(FxPayload p) {
            lvl = p.lvl(); cx = p.x() + .5; cz = p.z() + .5;
            double l = Math.sqrt(p.dx() * p.dx() + p.dz() * p.dz());
            dx = l < 1e-4 ? 1 : p.dx() / l; dz = l < 1e-4 ? 0 : p.dz() / l;
            pX = -dz; pZ = dx;
            W = 30 + 16 * lvl; H = 6 + 4 * lvl; travel = 100 + 55 * lvl; spd = (0.9 + 0.15 * lvl) * 20;
        }

        @Override boolean done(double t) { return spd * t >= travel + 5; }

        double px(double dist, int i, int N, double f) { return cx + dx * (dist + f) + pX * ((i / (double) N - 0.5) * W); }
        double pz(double dist, int i, int N, double f) { return cz + dz * (dist + f) + pZ * ((i / (double) N - 0.5) * W); }

        @Override
        void render(double t) {
            double dist = spd * t;
            if (dist >= travel) return;
            double atten = 1 - 0.4 * (dist / travel);
            int N = 48, M = 10;
            double[] g = new double[N + 1], hh = new double[N + 1];
            for (int i = 0; i <= N; i++) {
                double u = Math.min(0.999, Math.max(0.001, i / (double) N));
                g[i] = Gfx.ground(px(dist, i, N, 0), pz(dist, i, N, 0)) - 0.5;
                hh[i] = H * atten * Math.sqrt(Math.sin(Math.PI * u));
            }
            Gfx.begin(Tex.WAVE, false);
            double scroll = t * 0.35;
            for (int i = 0; i < N; i++) {
                for (int j = 0; j < M; j++) {
                    double s0 = j / (double) M, s1 = (j + 1) / (double) M;
                    for (int c = 0; c < 4; c++) {
                        int ii = (c == 1 || c == 2) ? i + 1 : i;
                        double s = (c >= 2) ? s1 : s0;
                        double f = 1.5 * (1 - s) * (1 - s) + 3.0 * Gfx.sm(0.7, 1.0, s) + 0.8 * Math.sin(ii * 0.9 + t * 3) * s;
                        double y = g[ii] + Math.pow(s, 0.75) * hh[ii];
                        Gfx.v(px(dist, ii, N, f), y, pz(dist, ii, N, f), (float) (ii * 0.25 + scroll), (float) (s * 0.8),
                                Gfx.mix(0x19466A, 0x78B9D2, s), 0.95);
                    }
                }
                for (int j = 0; j < 4; j++) {
                    double s0 = j / 4.0, s1 = (j + 1) / 4.0;
                    for (int c = 0; c < 4; c++) {
                        int ii = (c == 1 || c == 2) ? i + 1 : i;
                        double s = (c >= 2) ? s1 : s0;
                        double f = 3.0 - 16 * s, y = g[ii] + hh[ii] * (1 - 0.7 * Math.pow(s, 1.3));
                        Gfx.v(px(dist, ii, N, f), y, pz(dist, ii, N, f), (float) (ii * 0.25 + scroll), (float) (0.55 - 0.3 * s),
                                Gfx.mix(0x2D6890, 0x0F324B, s), 0.95);
                    }
                }
            }
            Gfx.end();
            Gfx.Puffs pf = new Gfx.Puffs();
            for (int i = 0; i < N; i += 2) {
                double up = ((t * 0.8 + h(i, 3)) % 1.0);
                pf.add(px(dist, i, N, 3.2), g[i] + hh[i] + up * hh[i] * 0.3, pz(dist, i, N, 3.2), 3 + hh[i] * 0.2, i + t, 0xFFFFFF, 0.65 * (1 - up));
                pf.add(px(dist, i, N, 2.5), g[i] + 1, pz(dist, i, N, 2.5), 7, i * 1.3 + t * 0.3, 0xC8DCE6, 0.3);
            }
            pf.flush();
            Gfx.begin(Tex.GLOW, true);
            for (int k = 0; k < 90; k++) {
                int i = (int) (h(k, 7) * N);
                double ph = (t * 1.5 + h(k, 8)) % 1.0, sp = hh[i] * 0.9 * ph;
                Gfx.bill(px(dist, i, N, 3 + ph * 4), g[i] + hh[i] + sp * 0.7 - 6 * ph * ph, pz(dist, i, N, 3 + ph * 4), 1.3, 1.3, 0, 0xDCEEFF, 0.8 * (1 - ph));
            }
            Gfx.end();
        }

        @Override
        float shake(Vec3 p, double t) {
            double dist = spd * t, fx = cx + dx * dist, fz = cz + dz * dist;
            return (float) (Math.max(0, 1 - dist2d(p, fx, fz) / (W * 1.5)) * 0.4);
        }
    }

    // --------------------------------------------------------------- OURAGAN
    static final class HurricaneFx extends ClientFx.Effect {
        final int lvl; final double R, dur, x0, z0, ddx, ddz;

        HurricaneFx(FxPayload p) {
            lvl = p.lvl(); R = 25 + 12 * lvl; dur = (900 + 450 * lvl) / 20.0; x0 = p.x() + .5; z0 = p.z() + .5;
            double l = Math.sqrt(p.dx() * p.dx() + p.dz() * p.dz());
            ddx = l < 1e-4 ? 0 : p.dx() / l; ddz = l < 1e-4 ? 0 : p.dz() / l;
        }

        @Override boolean done(double t) { return t >= dur; }

        double f(double t) { return Math.max(0, Math.min(1, t / 5.0) * Math.min(1, (dur - t) / 5.0)); }

        @Override
        void render(double t) {
            double f = f(t);
            if (f <= 0) return;
            double cx = x0 + ddx * 2 * t, cz = z0 + ddz * 2 * t, gy = Gfx.ground(cx, cz);
            int K = 40, M = 14;
            double Ht = 90 * f;
            for (int layer = 0; layer < 2; layer++) {
                double scale = 1 + 0.12 * layer, spin = layer == 0 ? 1.8 : -1.3, a = (layer == 0 ? 0.6 : 0.35) * f;
                Gfx.begin(Tex.CLOUDT, false);
                for (int j = 0; j < M; j++) {
                    for (int k = 0; k < K; k++) {
                        for (int c = 0; c < 4; c++) {
                            int kk = (c == 1 || c == 2) ? k + 1 : k;
                            double hv = Ht * ((c >= 2) ? j + 1 : j) / M, hn = hv / 90.0;
                            double r = (R * 0.10 + R * 0.45 * Math.pow(hn, 1.6)) * scale;
                            double th = kk * TAU / K + t * spin + hv * 0.05;
                            Gfx.v(cx + Math.cos(th) * r, gy + hv, cz + Math.sin(th) * r, (float) (kk / (double) K * 3),
                                    (float) (hn * 2 - t * 0.4 * (layer == 0 ? 1 : 0.6)), 0x4A4D55, a);
                        }
                    }
                }
                Gfx.end();
            }
            Gfx.begin(Tex.STORM, false);
            Gfx.flat(cx, gy + 75, cz, R * 1.5, t * 0.5, 0x3C3F48, 0.92 * f);
            Gfx.flat(cx, gy + 58, cz, R * 1.2, -t * 0.35, 0x2C2E36, 0.6 * f);
            Gfx.end();
            Gfx.Puffs pf = new Gfx.Puffs();
            for (int i = 0; i < 70; i++) {
                double rr = R * 0.15 + R * 0.6 * h(i, 1), ang = h(i, 2) * TAU + t * (1.5 + 2 * h(i, 3)) / (rr / R + 0.3);
                double hy = 3 + 60 * h(i, 4) * Math.pow(1 - rr / R, 0.8) * f;
                pf.add(cx + Math.cos(ang) * rr, gy + hy, cz + Math.sin(ang) * rr, 1.6, i + t * 3, 0x4A3A2C, 0.9 * f);
            }
            pf.flush();
            int slot = (int) (t / 0.6);
            double in = t - slot * 0.6;
            if (in < 0.15 && h(slot, 5) < 0.25 + 0.05 * lvl) {
                double ang = h(slot, 6) * TAU, rr = R * 0.9 * h(slot, 7), bx = cx + Math.cos(ang) * rr, bz = cz + Math.sin(ang) * rr;
                int fl = (int) (t * 30);
                double px = bx, py = gy + 70, pz = bz;
                Gfx.begin(Tex.BEAM, true);
                for (int i = 1; i <= 9; i++) {
                    double ny = gy + 70 - 70.0 * i / 9, nx = bx + (h(slot * 31 + i, fl) - 0.5) * 12, nz = bz + (h(slot * 17 + i, fl + 3) - 0.5) * 12;
                    if (i == 9) { nx = bx; nz = bz; }
                    Gfx.ribbon(px, py, pz, nx, ny, nz, 1.6, 1.6, 0xC8DCFF, 0.95, 0, 1);
                    Gfx.ribbon(px, py, pz, nx, ny, nz, 6, 6, 0x6E8CFF, 0.3, 0, 1);
                    px = nx; py = ny; pz = nz;
                }
                Gfx.end();
                Gfx.begin(Tex.GLOW, true);
                Gfx.bill(bx, gy + 72, bz, 60, 60, 0, 0x9FB4FF, 0.5);
                Gfx.bill(bx, gy + 2, bz, 14, 14, 0, 0xFFFFFF, 0.9);
                Gfx.end();
            }
        }

        @Override
        int hud(Vec3 p, double t) {
            double f = f(t);
            if (f <= 0) return 0;
            double cx = x0 + ddx * 2 * t, cz = z0 + ddz * 2 * t, d = dist2d(p, cx, cz);
            int slot = (int) (t / 0.6);
            double in = t - slot * 0.6;
            if (in < 0.15 && h(slot, 5) < 0.25 + 0.05 * lvl && d < R * 1.5)
                return Gfx.argb(0xD2E1FF, 0.25 * (1 - in / 0.15) * f);
            return d < R * 1.3 ? Gfx.argb(0x000000, 0.35 * f * (1 - d / (R * 1.3))) : 0;
        }

        @Override
        float shake(Vec3 p, double t) {
            double cx = x0 + ddx * 2 * t, cz = z0 + ddz * 2 * t;
            return (float) (Math.max(0, 1 - dist2d(p, cx, cz) / R) * f(t) * 0.35 * lvl);
        }
    }

    // ----------------------------------------------------------------- SEISME
    static final class QuakeFx extends ClientFx.Effect {
        final int lvl, len; final double R, durS, durT; final double[][] fis; final double[][] gy;

        QuakeFx(FxPayload p) {
            lvl = p.lvl(); R = 25 + 18 * lvl; durT = 160 + 100 * lvl; durS = durT / 20.0; len = (int) (R * 0.95);
            double cx = p.x() + .5, cz = p.z() + .5;
            int n = 2 + lvl;
            fis = new double[n][4];
            gy = new double[n][len + 2];
            Random rg = new Random(p.seed());
            for (int i = 0; i < n; i++) {
                double a = rg.nextDouble() * TAU, dx = Math.cos(a), dz = Math.sin(a);
                double ox = (rg.nextDouble() * 2 - 1) * R * 0.25, oz = (rg.nextDouble() * 2 - 1) * R * 0.25;
                fis[i] = new double[]{cx + ox - dx * len / 2, cz + oz - dz * len / 2, dx, dz};
                for (int k = 0; k <= len + 1; k++) {
                    double[] c = cell(i, k);
                    gy[i][k] = Gfx.ground(c[0], c[1]);
                }
            }
        }

        double[] cell(int i, int k) {
            double[] f = fis[i];
            double wob = Math.sin(k * 0.3) * 1.5;
            return new double[]{f[0] + f[2] * k - f[3] * wob, f[1] + f[3] * k + f[2] * wob};
        }

        @Override boolean done(double t) { return t > durS + 2; }

        double ramp(double t) { return Math.max(0, Math.min(1, t / 1.0) * Math.min(1, (durS - t) / 1.5)); }

        @Override
        void render(double t) {
            int opened = (int) Math.min(len, len * t * 20 / (durT * 0.6));
            if (opened < 1) return;
            double w = 1.2 + lvl * 0.9;
            Gfx.begin(Tex.BEAM, false);
            for (int i = 0; i < fis.length; i++)
                for (int k = 0; k < opened; k++) {
                    double[] a = cell(i, k), b = cell(i, k + 1);
                    Gfx.strip(a[0], gy[i][k] + 0.08, a[1], b[0], gy[i][k + 1] + 0.08, b[1], w, 0x0A0806, 0.95);
                }
            Gfx.end();
            if (lvl >= 4) {
                Gfx.begin(Tex.BEAM, true);
                for (int i = 0; i < fis.length; i++)
                    for (int k = 0; k < opened; k++) {
                        double[] a = cell(i, k), b = cell(i, k + 1);
                        Gfx.strip(a[0], gy[i][k] + 0.12, a[1], b[0], gy[i][k + 1] + 0.12, b[1], w * 0.5, 0xFF6A1A, 0.8 * (0.7 + 0.3 * Math.sin(t * 3 + k)));
                    }
                Gfx.end();
            }
            Gfx.Puffs pf = new Gfx.Puffs();
            for (int i = 0; i < fis.length; i++)
                for (int n = 0; n < 14; n++) {
                    int k = (int) (h(i * 50 + n, 1) * opened);
                    double[] c = cell(i, k);
                    double up = (t * 2.5 + h(i * 50 + n, 2) * 5) % 5;
                    pf.add(c[0], gy[i][k] + up, c[1], 4 + lvl * 1.5 + up, n + t * 0.3, 0x9A8B78, 0.35 * (1 - up / 5));
                }
            pf.flush();
        }

        @Override
        float shake(Vec3 p, double t) {
            return (float) ((0.5 + 0.25 * lvl) * ramp(t) * Math.max(0, 1 - dist2d(p, fis[0][0] + fis[0][2] * len / 2, fis[0][1] + fis[0][3] * len / 2) / (R * 1.6)));
        }
    }

    // ---------------------------------------------------------------- CENTRALE
    static final class PlantFx extends ClientFx.Effect {
        final int lvl; final double x, y, z, spread, zone, endS;

        PlantFx(FxPayload p) {
            lvl = p.lvl(); x = p.x() + .5; y = p.y(); z = p.z() + .5;
            spread = 6 + lvl * 4; zone = 20 + 14 * lvl; endS = (280 + 1000 * lvl) / 20.0;
        }

        @Override boolean done(double t) { return t > endS; }

        @Override
        void render(double t) {
            double tb = t - 4.0, pulse = 0.8 + 0.2 * Math.sin(t * 9);
            if (tb < 0.8) {
                double a = Math.min(1, t) * (tb < 0 ? 1 : 1 - tb / 0.8);
                Gfx.begin(Tex.BEAM, true);
                Gfx.ribbon(x, y, z, x, y + 200, z, (6 + lvl) * pulse, (6 + lvl) * pulse, 0x3C9BFF, 0.9 * a, 0, 1);
                Gfx.ribbon(x, y, z, x, y + 200, z, 2, 2, 0xFFFFFF, a, 0, 1);
                Gfx.end();
                Gfx.begin(Tex.GLOW, true);
                Gfx.bill(x, y + 2, z, 24 * pulse, 24 * pulse, 0, 0x50B4FF, 0.9 * a);
                Gfx.end();
                Gfx.begin(Tex.RING, true);
                Gfx.flat(x, y + 0.3, z, spread * 2 / 0.9, 0, 0x50B4FF, 0.4 * pulse * a);
                Gfx.end();
            }
            if (tb >= 0) {
                double s = 12 + lvl * 4, fa = Math.max(0, 1 - tb / 3.0);
                Gfx.begin(Tex.GLOW, true);
                Gfx.bill(x, y + s * 0.5, z, s * 14, s * 14, 0, 0xFFF2DC, Math.max(0, 1 - tb * 1.3));
                Gfx.bill(x, y + s * 0.5, z, s * 3, s * 3, 0, 0xFF9A3C, 0.9 * fa);
                Gfx.bill(x, y + 2, z, s * 30, s * 0.7, 0, 0xBFFFD0, Math.max(0, 1 - tb / 1.5));
                Gfx.end();
                double sw = Math.min(spread * 3, 30 * tb);
                if (sw > 1 && tb < 6) {
                    Gfx.begin(Tex.RING, true);
                    Gfx.flat(x, y + 0.6, z, sw / 0.9, 0, 0xCFFFD8, 0.8 * (1 - sw / (spread * 3)));
                    Gfx.end();
                }
                mushroom(x, y + 1, z, 20 + lvl * 6, tb, 24);
                Gfx.begin(Tex.GLOW, true);
                Gfx.flat(x, y + 0.4, z, zone, 0, 0x30FF40, 0.22 + 0.08 * Math.sin(t * 2));
                for (int i = 0; i < 90; i++) {
                    double a = h(i, 1) * TAU, r = zone * Math.sqrt(h(i, 2)), up = (t * (1 + 2 * h(i, 3)) + h(i, 4) * 12) % 12;
                    Gfx.bill(x + Math.cos(a) * r, y + 1 + up, z + Math.sin(a) * r, 0.9, 0.9, 0, 0x6CFF5A, 0.8 * (1 - up / 12));
                }
                Gfx.end();
                Gfx.begin(Tex.BEAM, true);
                Gfx.ribbon(x, y, z, x, y + 70, z, 3, 3, 0x7CFF50, 0.25 * Math.max(0, 1 - tb / 60), 0, 1);
                Gfx.end();
                Gfx.begin(Tex.RING, true);
                Gfx.flat(x, y + 0.5, z, zone / 0.9, t * 0.1, 0x50FF60, 0.35);
                Gfx.end();
            }
        }

        @Override
        int hud(Vec3 p, double t) {
            double tb = t - 4.0;
            if (tb < 0) return 0;
            double d = p.distanceTo(new Vec3(x, y, z));
            int flash = Gfx.argb(0xFFFFFF, Math.max(0, 1 - tb / 2.0) * Math.max(0, 1 - d / (spread * 25)));
            if ((flash >>> 24) > 4) return flash;
            return dist2d(p, x, z) < zone ? Gfx.argb(0x3CFF3C, 0.16 + 0.05 * Math.sin(t * 2)) : 0;
        }

        @Override
        float shake(Vec3 p, double t) {
            double tb = t - 4.0;
            if (tb < -4 || tb > 10) return 0;
            double f = tb < 0 ? 0.25 : Math.max(0, 1 - tb / 10);
            return (float) (Math.max(0, 1 - p.distanceTo(new Vec3(x, y, z)) / (spread * 8)) * f * 1.0);
        }
    }
}
