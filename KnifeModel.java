package com.example.m4mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;

/** Ножи: лезвие смотрит в -Z, рукоять вокруг начала координат. open - раскрытие бабочки 0..1. */
public class KnifeModel {
    private static final int STEEL = 0xC4CBD3, EDGE = 0xEEF2F6, BLACK = 0x222327, OLIVE = 0x4A5236,
            WOOD = 0x7A4A28, GOLD = 0xC79A3B, PURPLE = 0x6A3FA0;

    public static void render(String kind, PoseStack ps, MultiBufferSource buf, int light, float open) {
        GunModel m = GunModel.painter(ps, buf, light);
        switch (kind) {
            case "karambit" -> {
                m.box(-.45f, -.8f, -2.5f, .45f, .8f, 2.5f, BLACK);
                for (float z = -1.8f; z < 2; z += 1.2f) m.box(-.5f, -.3f, z, .5f, .3f, z + .4f, PURPLE);
                m.box(-.4f, -1.3f, 2.5f, .4f, -.7f, 4.3f, STEEL);      // кольцо
                m.box(-.4f, .7f, 2.5f, .4f, 1.3f, 4.3f, STEEL);
                m.box(-.4f, -.7f, 3.7f, .4f, .7f, 4.3f, STEEL);
                ps.pushPose();
                ps.translate(0, 0, -2.5f / 16);
                for (int i = 0; i < 5; i++) {                           // изогнутый клинок
                    float h = .9f - i * .15f;
                    m.box(-.15f, -h, -1.6f, .15f, h, .1f, PURPLE);
                    m.box(-.08f, -h - .25f, -1.6f, .08f, -h, .1f, EDGE);
                    ps.translate(0, 0, -1.4f / 16);
                    ps.mulPose(Axis.XP.rotationDegrees(-17));
                }
                ps.popPose();
            }
            case "butterfly" -> {
                m.box(-.15f, -.55f, -9, .15f, .55f, -2.4f, STEEL);
                m.box(-.1f, -.7f, -8.4f, .1f, -.55f, -2.4f, EDGE);
                m.box(-.12f, -.3f, -10, .12f, .35f, -9, EDGE);
                for (int side = -1; side <= 1; side += 2) {             // две половинки рукояти
                    ps.pushPose();
                    ps.translate(0, side * .35f / 16, -2.4f / 16);
                    ps.mulPose(Axis.XP.rotationDegrees(-side * 160 * (1 - open)));
                    m.box(side * .1f - .3f, -.3f, 0, side * .1f + .3f, .3f, 5.6f, GOLD);
                    for (float z = .8f; z < 5; z += 1.1f) m.box(side * .1f - .32f, -.15f, z, side * .1f + .32f, .15f, z + .5f, BLACK);
                    ps.popPose();
                }
            }
            default -> {
                boolean m9 = kind.equals("m9");
                m.box(-.55f, -.7f, -2, .55f, .7f, 3, m9 ? OLIVE : WOOD);
                for (float z = -1.4f; z < 2.6f; z += .9f) m.box(-.6f, -.75f, z, .6f, .75f, z + .25f, BLACK);
                m.box(-.6f, -.8f, 3, .6f, .8f, 3.8f, BLACK);
                m.box(-.45f, -1.4f, -2.6f, .45f, 1.4f, -2, BLACK);      // гарда
                float len = m9 ? -9.5f : -8;
                m.box(-.18f, -.6f, len, .18f, .7f, -2.6f, m9 ? 0x55595F : STEEL);
                m.box(-.08f, -.9f, len, .08f, -.6f, -2.6f, EDGE);
                m.box(-.14f, -.5f, len - .9f, .14f, .4f, len, STEEL);
                m.box(-.08f, -.2f, len - 1.5f, .08f, .2f, len - .9f, EDGE);
                if (m9) {                                               // пила на обухе
                    for (float z = -6.5f; z < -3.5f; z += .7f) m.box(-.16f, .7f, z, .16f, 1.05f, z + .35f, STEEL);
                    m.box(-.2f, -.15f, len + 1, .2f, .2f, len + 2.2f, BLACK);
                }
            }
        }
    }
}
