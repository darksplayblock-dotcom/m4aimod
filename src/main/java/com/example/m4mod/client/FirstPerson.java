package com.example.m4mod.client;

import com.example.m4mod.GunType;
import com.example.m4mod.M4A1Item;
import com.example.m4mod.M4Mod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = M4Mod.ID, value = Dist.CLIENT)
public class FirstPerson {
    /** Плавный переход 0 -> 1 на отрезке [a, b]. */
    private static float step(float x, float a, float b) {
        float t = Mth.clamp((x - a) / (b - a), 0, 1);
        return t * t * (3 - 2 * t);
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent e) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !(player.getMainHandItem().getItem() instanceof M4A1Item)) return;
        e.setCanceled(true);
        if (e.getHand() != InteractionHand.MAIN_HAND) return;

        ItemStack gun = player.getMainHandItem();
        GunType type = ((M4A1Item) gun.getItem()).type;
        if (type.scope && GunState.aim > .85f) return;   // смотрим в оптику
        float pt = e.getPartialTick();
        float aim = Mth.lerp(pt, GunState.aimO, GunState.aim);
        float run = Mth.lerp(pt, GunState.sprintO, GunState.sprint);
        float kick = Mth.lerp(pt, GunState.recoilO, GunState.recoil);
        int left = M4A1Item.reload(gun);
        float r = left > 0 ? Mth.clamp((type.reloadTicks - left + pt) / type.reloadTicks, 0, 1) : 0;
        float tilt = step(r, 0, .15f) - step(r, .85f, 1);
        float magOut = step(r, .14f, .34f) - step(r, .44f, .58f);
        float charge = step(r, .74f, .80f) - step(r, .82f, .86f);
        if (GunState.cycle > 0 && r == 0) {   // передёргивание затвора AWP
            float c = 1 - (GunState.cycle - pt) / GunState.CYCLE_TICKS;
            charge = step(c, .25f, .5f) - step(c, .65f, .9f);
        }
        float insp = 0, turn = 0;
        if (GunState.inspect > 0) {
            float i = 1 - (GunState.inspect - pt) / GunState.INSPECT_TICKS;
            insp = step(i, 0, .2f) - step(i, .8f, 1);
            turn = step(i, .4f, .6f);
        }
        float idle = Mth.sin((player.tickCount + pt) * 0.08f) * 0.004f * (1 - aim);

        PoseStack ps = e.getPoseStack();
        MultiBufferSource buf = e.getMultiBufferSource();
        int light = e.getPackedLight();
        ps.pushPose();
        // позиция: от бедра -> в прицеле (точка коллиматора y=4.4px * 0.5 / 16 = 0.1375)
        ps.translate(Mth.lerp(aim, .32f, 0),
                Mth.lerp(aim, -.30f, -type.sight / 32f) + idle - e.getEquipProgress() * .7f,
                Mth.lerp(aim, -.68f, -.50f) + kick * .08f);
        ps.mulPose(Axis.XP.rotationDegrees(kick * Mth.lerp(aim, 5, 1.2f)));
        // бег
        ps.translate(-.12f * run, -.04f * run, 0);
        ps.mulPose(Axis.YP.rotationDegrees(45 * run));
        ps.mulPose(Axis.XP.rotationDegrees(-20 * run));
        // перезарядка
        ps.translate(-.08f * tilt, .06f * tilt, 0);
        ps.mulPose(Axis.ZP.rotationDegrees(28 * tilt));
        ps.mulPose(Axis.XP.rotationDegrees(12 * tilt - 4 * charge));
        // осмотр: сначала один бок, потом другой
        ps.translate(-.2f * insp, .05f * insp, 0);
        ps.mulPose(Axis.YP.rotationDegrees(insp * Mth.lerp(turn, 70, -35)));
        ps.mulPose(Axis.ZP.rotationDegrees(insp * Mth.lerp(turn, -20, 35)));

        ps.scale(.5f, .5f, .5f);
        float bolt = GunState.boltTicks > 0 ? 1 - pt * .8f : 0;
        if (gun.hasTag() && gun.getTag().getInt("ammo") == 0 && r == 0) bolt = 1;  // затворная задержка
        GunModel.render(type, ps, buf, light, Math.max(bolt, charge), charge, magOut * 14);

        // руки
        PlayerRenderer pr = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher()
                .<net.minecraft.client.player.AbstractClientPlayer>getRenderer(player);
        arm(ps, buf, light, player, pr, true, new Vector3f(.6f, -3.2f, 1.8f), new Vector3f(-.3f, .4f, -.85f));
        float toMag = step(r, .05f, .14f) - step(r, .60f, .70f);
        float toCharge = step(r, .66f, .74f) - step(r, .86f, .94f);
        Vector3f lh = new Vector3f(-.4f, -2.4f, type.hand)
                .lerp(new Vector3f(-.5f, -6 - magOut * 14, type.magZ), toMag)
                .lerp(new Vector3f(-1.2f, 2.2f, 5 + charge * 2.4f), toCharge);
        arm(ps, buf, light, player, pr, false, lh, new Vector3f(.55f, .4f, -.7f));

        if (GunState.flash > 0) flash(ps, buf, type.muzzle);
        ps.popPose();

        // гильзы
        for (int[] s : GunState.shells) {
            if (s[0] < 0) continue;
            float t = (s[0] + pt) / 20f;
            ps.pushPose();
            ps.translate(Mth.lerp(aim, .34f, .04f) + t * (1.4f + s[1] * .05f),
                    Mth.lerp(aim, -.25f, -.09f) + t * 1.1f - t * t * 5, -.55f + t * .2f);
            ps.mulPose(Axis.XP.rotationDegrees(t * 900));
            ps.mulPose(Axis.ZP.rotationDegrees(t * 600 + s[1] * 30));
            ps.scale(.5f, .5f, .5f);
            GunModel.shell(ps, buf, light);
            ps.popPose();
        }
    }

    /** Ставит кисть в точку hand (пиксели модели оружия), рука направлена вдоль dir. */
    private static void arm(PoseStack ps, MultiBufferSource buf, int light, LocalPlayer player, PlayerRenderer pr,
                            boolean right, Vector3f hand, Vector3f dir) {
        ps.pushPose();
        ps.translate(hand.x / 16, hand.y / 16, hand.z / 16);
        ps.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), dir.normalize()));
        ps.scale(1.5f, 1.5f, 1.5f);
        ps.translate((right ? 6 : -6) / 16f, -11 / 16f, 0);
        if (right) pr.renderRightHand(ps, buf, light, player);
        else pr.renderLeftHand(ps, buf, light, player);
        ps.popPose();
    }

    private static void flash(PoseStack ps, MultiBufferSource buf, float muzzle) {
        VertexConsumer v = buf.getBuffer(RenderType.lightning());
        ps.pushPose();
        ps.translate(0, 1.2f / 16, (muzzle - .2f) / 16);
        ps.mulPose(Axis.ZP.rotationDegrees(GunState.flashRoll));
        for (int i = 0; i < 4; i++) {   // звезда из лучей
            GunModel.quad(v, ps.last().pose(), -.35f, -3.6f, .35f, 3.6f, -.1f * i, 255, 150, 30, 170);
            ps.mulPose(Axis.ZP.rotationDegrees(45));
        }
        GunModel.quad(v, ps.last().pose(), -1.3f, -1.3f, 1.3f, 1.3f, -.5f, 255, 220, 90, 210);
        GunModel.quad(v, ps.last().pose(), -.7f, -.7f, .7f, .7f, -.6f, 255, 255, 230, 255);
        ps.mulPose(Axis.YP.rotationDegrees(90));   // язык пламени вперёд
        GunModel.quad(v, ps.last().pose(), 0, -.6f, 5, .6f, 0, 255, 170, 40, 160);
        ps.popPose();
    }
}
