package com.example.m4mod.client;

import com.example.m4mod.GunType;
import com.example.m4mod.M4Mod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Модель M4A1 из кубоидов. Единицы - пиксели (1/16 блока), ствол смотрит в -Z. */
public class GunModel {
    private static final ResourceLocation TEX = new ResourceLocation(M4Mod.ID, "textures/gun/metal.png");
    private static final int BLACK = 0x2B2D30, DARK = 0x3A3D41, STEEL = 0x6A6F76, POLY = 0x232427,
            TAN = 0x8A7A5C, BRASS = 0xD9A441,
            WOOD = 0x8B4A22, WOOD_D = 0x6A3418, OLIVE = 0x55603A, GLASS = 0x2A4A66;

    private final PoseStack ps;
    private final VertexConsumer vc;
    private final int light;

    private GunModel(PoseStack ps, VertexConsumer vc, int light) {
        this.ps = ps;
        this.vc = vc;
        this.light = light;
    }

    /**
     * @param bolt   0..1 отход затвора
     * @param charge 0..1 оттянута рукоятка взведения
     * @param magY   смещение магазина вниз в пикселях
     */
    public static void render(GunType type, PoseStack ps, MultiBufferSource buf, int light, float bolt, float charge, float magY) {
        GunModel m = new GunModel(ps, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light);
        switch (type) {
            case M4A1 -> { m.body(bolt, charge); m.magazine(magY); m.sight(buf); }
            case AK47 -> m.ak(bolt, charge, magY);
            case MP5 -> m.mp5(bolt, charge, magY);
            case AWP -> m.awp(charge, magY);
            case SVD -> m.svd(bolt, charge, magY);
        }
    }

    /** Ствольная коробка, спуск и пистолетная рукоятка - общие для новых моделей. */
    private void base(int metal, int grip, float bolt, float charge) {
        box(-1.2f, -0.6f, -6, 1.2f, 1.9f, 4, metal);
        box(1.2f, 0.6f, -3.6f, 1.25f, 1.6f, -0.4f, 0x101011);
        box(1.22f, 0.75f, -3.4f + bolt * 1.6f, 1.34f, 1.45f, -1.6f + bolt * 1.6f, STEEL);
        float c = charge * 2.4f;
        box(1.2f, 1.0f, -1.4f + c, 2.3f, 1.4f, -0.8f + c, STEEL);
        box(-0.2f, -1.7f, -0.6f, 0.2f, -0.6f, -0.2f, STEEL);
        box(-0.35f, -2.2f, -1.8f, 0.35f, -1.9f, 0.9f, BLACK);
        box(-0.35f, -1.9f, -1.8f, 0.35f, -0.6f, -1.5f, BLACK);
        ps.pushPose();
        ps.translate(0, -0.5f / 16, 1.6f / 16);
        ps.mulPose(Axis.XP.rotationDegrees(-18));
        box(-0.9f, -5.2f, -0.8f, 0.9f, 0, 1.2f, grip);
        box(-1.0f, -5.5f, -0.9f, 1.0f, -5.2f, 1.3f, BLACK);
        ps.popPose();
    }

    private void mag(float z, float drop, int segments, float curve, float length, int color) {
        ps.pushPose();
        ps.translate(0, -(0.4f + drop) / 16, z / 16);
        for (int i = 0; i < segments; i++) {
            box(-0.9f, -length, -1.3f, 0.9f, 0, 1.3f, color);
            box(-0.95f, -length * .8f, -0.2f, 0.95f, -length * .2f, 0.2f, BLACK);
            ps.translate(0, -(length - .15f) / 16, 0);
            ps.mulPose(Axis.XP.rotationDegrees(curve));
        }
        box(-1.0f, -0.4f, -1.45f, 1.0f, 0.1f, 1.45f, BLACK);
        ps.popPose();
    }

    private void ironSights(float y, float front, int color) {
        box(-0.6f, 1.9f, -1.4f, 0.6f, y - 1, -0.4f, color);      // целик с прорезью
        box(-0.6f, y - 1, -1.2f, -0.18f, y, -0.8f, BLACK);
        box(0.18f, y - 1, -1.2f, 0.6f, y, -0.8f, BLACK);
        box(-0.5f, 1.2f, front - .5f, 0.5f, y - 1.6f, front + .5f, color);
        box(-0.08f, y - 1.6f, front - .1f, 0.08f, y, front + .1f, DARK);
        box(-0.65f, y - 1.6f, front - .2f, -0.45f, y + .2f, front + .2f, BLACK);
        box(0.45f, y - 1.6f, front - .2f, 0.65f, y + .2f, front + .2f, BLACK);
    }

    private void ak(float bolt, float charge, float drop) {
        base(BLACK, WOOD_D, bolt, charge);
        box(-0.9f, 1.9f, -5.6f, 0.9f, 2.4f, 3.6f, DARK);          // крышка коробки
        for (float z = -4; z < 3; z += 1.6f) box(-0.95f, 2.4f, z, 0.95f, 2.55f, z + .4f, BLACK);
        box(-1.35f, -0.5f, -13, 1.35f, 1.3f, -6, WOOD);           // цевьё
        box(-1.0f, 1.3f, -12.6f, 1.0f, 2.7f, -6.4f, WOOD_D);      // накладка газовой трубки
        box(-1.45f, -0.6f, -13.5f, 1.45f, 2.0f, -13, STEEL);
        box(-0.4f, 0.4f, -21.5f, 0.4f, 1.2f, -13, STEEL);
        box(-0.35f, 1.6f, -16.5f, 0.35f, 2.3f, -13, DARK);
        box(-0.6f, 0.2f, -23, 0.6f, 1.4f, -21.5f, BLACK);
        box(-0.9f, -0.5f, 4, 0.9f, 1.6f, 7, WOOD);                // приклад
        box(-0.95f, -1.4f, 7, 0.95f, 1.4f, 10, WOOD);
        box(-1.0f, -2.4f, 10, 1.0f, 1.3f, 12, WOOD);
        box(-1.05f, -2.5f, 12, 1.05f, 1.4f, 12.5f, STEEL);
        ironSights(3.9f, -17, BLACK);
        mag(-3.8f, drop, 4, 11, 1.9f, 0x7A3F1C);
    }

    private void mp5(float bolt, float charge, float drop) {
        base(BLACK, POLY, bolt, charge);
        box(-0.8f, 1.9f, -6, 0.8f, 2.4f, 3.4f, DARK);
        box(-1.4f, -0.7f, -12, 1.4f, 1.6f, -6, POLY);
        for (float z = -11; z < -7; z += 1.2f) box(-1.45f, 0, z, 1.45f, 1.0f, z + .5f, BLACK);
        box(-0.55f, 1.9f, -13, 0.55f, 2.8f, -6, BLACK);
        box(-0.4f, 0.2f, -16, 0.4f, 1.0f, -12, STEEL);
        box(-0.55f, 0.05f, -16, 0.55f, 1.15f, -15, BLACK);
        box(-0.8f, 1.1f, 4, -0.5f, 1.5f, 10, STEEL);              // телескопический приклад
        box(0.5f, 1.1f, 4, 0.8f, 1.5f, 10, STEEL);
        box(-1.0f, -1.8f, 10, 1.0f, 1.8f, 11, BLACK);
        ironSights(4.2f, -12, BLACK);
        mag(-3.5f, drop, 4, 7, 1.7f, DARK);
    }

    private void scope(int color) {
        box(-0.4f, 1.9f, -3.6f, 0.4f, 3.7f, -2.8f, BLACK);
        box(-0.4f, 1.9f, 1.2f, 0.4f, 3.7f, 2.0f, BLACK);
        box(-0.85f, 3.75f, -6, 0.85f, 5.45f, 4, color);
        box(-1.3f, 3.3f, -9, 1.3f, 5.9f, -6, color);
        box(-1.1f, 3.5f, 4, 1.1f, 5.7f, 6, color);
        box(-1.0f, 3.6f, -9.05f, 1.0f, 5.6f, -9, GLASS);
        box(-0.85f, 3.75f, 6, 0.85f, 5.45f, 6.05f, GLASS);
        box(-0.4f, 5.45f, -1.4f, 0.4f, 6.2f, -0.4f, BLACK);       // барабанчики
        box(0.85f, 4.2f, -1.4f, 1.6f, 5.0f, -0.4f, BLACK);
    }

    private void awp(float charge, float drop) {
        base(OLIVE, OLIVE, 0, charge);
        box(-1.5f, -1.0f, -15, 1.5f, 1.0f, -6, OLIVE);
        box(-0.55f, 0.7f, -28, 0.55f, 1.8f, -6, DARK);
        box(-0.9f, 0.4f, -30, 0.9f, 2.1f, -28, BLACK);
        box(-1.6f, -1.3f, -15.5f, -1.0f, -0.7f, -8, BLACK);       // сложенные сошки
        box(1.0f, -1.3f, -15.5f, 1.6f, -0.7f, -8, BLACK);
        box(-1.1f, -1.0f, 4, 1.1f, 1.8f, 8, OLIVE);
        box(-1.1f, -3.0f, 8, 1.1f, 2.0f, 12, OLIVE);
        box(-0.9f, 2.0f, 6, 0.9f, 2.7f, 10, BLACK);
        box(-1.2f, -3.1f, 12, 1.2f, 2.1f, 12.7f, BLACK);
        scope(BLACK);
        mag(-3.3f, drop, 2, 0, 1.4f, DARK);
    }

    private void svd(float bolt, float charge, float drop) {
        base(BLACK, WOOD_D, bolt, charge);
        box(-1.3f, -0.4f, -15, 1.3f, 2.0f, -6, WOOD);
        for (float z = -13.5f; z < -7; z += 1.5f) box(-1.35f, 0.9f, z, 1.35f, 1.5f, z + .8f, 0x151515);
        box(-0.4f, 0.5f, -28, 0.4f, 1.3f, -15, STEEL);
        box(-0.5f, 1.3f, -18, 0.5f, 2.9f, -17, BLACK);
        box(-0.6f, 0.3f, -30, 0.6f, 1.5f, -28, BLACK);
        box(-0.8f, 0.6f, 4, 0.8f, 1.7f, 11, WOOD);                // скелетный приклад
        box(-0.8f, -3.0f, 8, 0.8f, -2.0f, 11, WOOD);
        box(-0.85f, -3.0f, 11, 0.85f, 1.8f, 12.3f, WOOD_D);
        scope(DARK);
        mag(-3.5f, drop, 3, 8, 1.4f, BLACK);
    }

    private void body(float bolt, float charge) {
        // ствольная коробка (upper) и нижняя часть (lower)
        box(-1.2f, 0, -6, 1.2f, 2.4f, 4, BLACK);
        box(-1.1f, -1.4f, -5.5f, 1.1f, 0, 3.6f, DARK);
        box(-1.3f, -2.4f, -5.2f, 1.3f, -1.2f, -1.8f, DARK);   // шахта магазина
        box(-0.6f, 2.4f, -6, 0.6f, 2.7f, 3.4f, DARK);         // планка Пикатинни
        for (float z = -5.8f; z < 3.2f; z += 0.8f) box(-0.75f, 2.7f, z, 0.75f, 3.0f, z + 0.4f, BLACK);
        // окно выброса, затвор, досылатель, отражатель, штифты
        box(1.2f, 0.7f, -3.6f, 1.25f, 1.8f, -0.4f, 0x101011);
        box(1.22f, 0.85f, -3.4f + bolt * 1.6f, 1.34f, 1.65f, -1.6f + bolt * 1.6f, STEEL);
        box(1.2f, 0.9f, 0.6f, 1.7f, 1.6f, 1.4f, BLACK);
        box(1.2f, 0.5f, -0.3f, 1.6f, 1.3f, 0.4f, DARK);
        for (float z : new float[]{-5, -0.6f, 2.8f}) box(-1.35f, -0.6f, z, 1.35f, -0.1f, z + 0.5f, STEEL);
        box(-1.3f, -0.5f, 0.8f, -1.1f, 0.3f, 2.0f, STEEL);    // переводчик огня
        // рукоятка взведения
        float c = charge * 2.4f;
        box(-0.4f, 1.9f, 3.6f + c, 0.4f, 2.4f, 4.6f + c, STEEL);
        box(-1.4f, 1.9f, 4.4f + c, 1.4f, 2.4f, 4.9f + c, BLACK);
        // спуск и скоба
        box(-0.2f, -2.5f, -0.6f, 0.2f, -1.4f, -0.2f, STEEL);
        box(-0.35f, -3.0f, -1.8f, 0.35f, -2.7f, 0.9f, BLACK);
        box(-0.35f, -2.7f, -1.8f, 0.35f, -1.4f, -1.5f, BLACK);
        // пистолетная рукоятка под наклоном
        ps.pushPose();
        ps.translate(0, -1.2f / 16, 1.6f / 16);
        ps.mulPose(Axis.XP.rotationDegrees(-18));
        box(-0.9f, -4.6f, -0.8f, 0.9f, 0, 1.2f, POLY);
        for (float y = -4; y < -1; y += 0.7f) box(-1.0f, y, -0.6f, 1.0f, y + 0.3f, 1.0f, BLACK);
        box(-1.0f, -5.0f, -0.9f, 1.0f, -4.6f, 1.3f, BLACK);
        ps.popPose();
        // цевьё RIS с планками и вентиляцией
        box(-1.3f, 0, -15, 1.3f, 2.3f, -6.4f, TAN);
        box(-1.45f, -0.1f, -6.6f, 1.45f, 2.5f, -6, BLACK);    // кольцо
        box(-1.45f, -0.1f, -15.5f, 1.45f, 2.4f, -15, BLACK);
        for (float z = -14.6f; z < -7; z += 0.9f) {
            box(-0.7f, 2.3f, z, 0.7f, 2.75f, z + 0.45f, BLACK);
            box(-0.7f, -0.45f, z, 0.7f, 0, z + 0.45f, BLACK);
            box(-1.75f, 0.55f, z, -1.3f, 1.75f, z + 0.45f, BLACK);
            box(1.3f, 0.55f, z, 1.75f, 1.75f, z + 0.45f, BLACK);
        }
        for (float z = -14; z < -8; z += 2) {
            box(-1.32f, 1.85f, z, -1.3f, 2.1f, z + 1.2f, 0x151515);
            box(1.3f, 1.85f, z, 1.32f, 2.1f, z + 1.2f, 0x151515);
        }
        // передняя рукоятка
        box(-0.8f, -1.0f, -12.4f, 0.8f, -0.4f, -10.2f, BLACK);
        box(-0.65f, -4.6f, -11.9f, 0.65f, -1.0f, -10.7f, POLY);
        box(-0.8f, -5.0f, -12.0f, 0.8f, -4.6f, -10.6f, BLACK);
        // ствол, газоблок с мушкой, пламегаситель
        box(-0.45f, 0.75f, -21, 0.45f, 1.65f, -15, STEEL);
        box(-0.75f, 0.5f, -17.4f, 0.75f, 1.9f, -16, BLACK);
        box(-0.6f, 1.9f, -17.2f, -0.35f, 4.3f, -16.6f, BLACK);
        box(0.35f, 1.9f, -17.2f, 0.6f, 4.3f, -16.6f, BLACK);
        box(-0.1f, 1.9f, -17.0f, 0.1f, 3.8f, -16.8f, DARK);
        box(-0.25f, 2.3f, -15.8f, 0.25f, 2.6f, -16, DARK);
        box(-0.65f, 0.55f, -23, 0.65f, 1.85f, -21, BLACK);
        for (float z = -22.6f; z < -21.2f; z += 0.55f) box(-0.68f, 0.95f, z, 0.68f, 1.45f, z + 0.25f, 0x0C0C0C);
        // приклад: буферная трубка, корпус, затыльник
        box(-0.65f, 0.3f, 4, 0.65f, 1.6f, 10, DARK);
        box(-0.85f, 0.1f, 4, 0.85f, 1.8f, 4.6f, STEEL);
        for (float z = 5.2f; z < 7.5f; z += 0.8f) box(-0.3f, 0.1f, z, 0.3f, 0.3f, z + 0.35f, BLACK);
        box(-1.0f, -0.3f, 7.4f, 1.0f, 1.9f, 11.4f, TAN);
        box(-0.85f, -1.8f, 9.0f, 0.85f, -0.3f, 11.4f, TAN);
        box(-0.75f, -2.8f, 10.0f, 0.75f, -1.8f, 11.4f, TAN);
        box(-1.1f, -3.0f, 11.4f, 1.1f, 2.0f, 12.1f, POLY);
    }

    private void magazine(float drop) {
        ps.pushPose();
        ps.translate(0, -(2.0f + drop) / 16, -3.5f / 16);
        for (int i = 0; i < 4; i++) {   // изогнутый магазин из 4 сегментов
            box(-0.95f, -1.8f, -1.45f, 0.95f, 0, 1.45f, DARK);
            box(-1.0f, -1.5f, -0.7f, 1.0f, -0.2f, -0.35f, BLACK);
            box(-1.0f, -1.5f, 0.4f, 1.0f, -0.2f, 0.75f, BLACK);
            ps.translate(0, -1.65f / 16, 0);
            ps.mulPose(Axis.XP.rotationDegrees(6));
        }
        box(-1.1f, -0.5f, -1.6f, 1.1f, 0.1f, 1.6f, BLACK);
        ps.popPose();
        if (drop > 2) box(-0.3f, -2.3f - drop, -4.4f, 0.3f, -1.7f - drop, -2.4f, BRASS);
    }

    /** Коллиматор: центр точки на высоте y = 4.4 */
    private void sight(MultiBufferSource buf) {
        box(-0.9f, 3.0f, -1.6f, 0.9f, 3.5f, 1.4f, BLACK);
        box(-1.05f, 3.5f, -1.2f, -0.8f, 5.4f, -0.2f, BLACK);
        box(0.8f, 3.5f, -1.2f, 1.05f, 5.4f, -0.2f, BLACK);
        box(-1.05f, 5.4f, -1.2f, 1.05f, 5.65f, -0.2f, BLACK);
        box(1.05f, 3.7f, -0.9f, 1.35f, 4.3f, -0.4f, STEEL);
        VertexConsumer glow = buf.getBuffer(RenderType.lightning());
        quad(glow, ps.last().pose(), -0.09f, 4.31f, 0.09f, 4.49f, -0.7f, 255, 30, 30, 255);
    }

    /** Светящийся прямоугольник в плоскости XY (видимый с обеих сторон). */
    static void quad(VertexConsumer v, Matrix4f m, float x0, float y0, float x1, float y1, float z,
                     int r, int g, int b, int a) {
        float s = 1 / 16f;
        float[][] p = {{x0, y0}, {x1, y0}, {x1, y1}, {x0, y1}};
        for (int i = 0; i < 4; i++) v.vertex(m, p[i][0] * s, p[i][1] * s, z * s).color(r, g, b, a).endVertex();
        for (int i = 3; i >= 0; i--) v.vertex(m, p[i][0] * s, p[i][1] * s, z * s).color(r, g, b, a).endVertex();
    }

    void box(float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        x0 /= 16; y0 /= 16; z0 /= 16; x1 /= 16; y1 /= 16; z1 /= 16;
        face(color, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        face(color, 0, -1, 0, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1);
        face(color, 1, 0, 0, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0);
        face(color, -1, 0, 0, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1);
        face(color, 0, 0, 1, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1);
        face(color, 0, 0, -1, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0);
    }

    private void face(int c, float nx, float ny, float nz, float... p) {
        Matrix4f pose = ps.last().pose();
        Matrix3f normal = ps.last().normal();
        float[][] uv = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (int i = 0; i < 4; i++) {
            vc.vertex(pose, p[i * 3], p[i * 3 + 1], p[i * 3 + 2])
              .color((c >> 16) & 255, (c >> 8) & 255, c & 255, 255)
              .uv(uv[i][0], uv[i][1])
              .overlayCoords(OverlayTexture.NO_OVERLAY)
              .uv2(light)
              .normal(normal, nx, ny, nz)
              .endVertex();
        }
    }

    static GunModel painter(PoseStack ps, MultiBufferSource buf, int light) {
        return new GunModel(ps, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light);
    }

    /** Гильза */
    static void shell(PoseStack ps, MultiBufferSource buf, int light) {
        GunModel m = new GunModel(ps, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light);
        m.box(-0.25f, -0.25f, -0.7f, 0.25f, 0.25f, 0.7f, BRASS);
    }
}
