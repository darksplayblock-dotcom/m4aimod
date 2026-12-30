package com.example.m4mod.client;

import com.example.m4mod.KnifeItem;
import com.example.m4mod.M4Mod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Анимации ножа от первого лица: доставание, удар, осмотр. */
@Mod.EventBusSubscriber(modid = M4Mod.ID, value = Dist.CLIENT)
public class KnifeHand {
    @SubscribeEvent
    public static void onHand(RenderHandEvent e) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || e.getHand() != InteractionHand.MAIN_HAND
                || !(e.getItemStack().getItem() instanceof KnifeItem knife)) return;
        e.setCanceled(true);

        float pt = e.getPartialTick();
        float swing = e.getSwingProgress();
        float slash = Mth.sin(Mth.sqrt(swing) * Mth.PI);
        float draw = e.getEquipProgress();
        float i = GunState.inspect > 0 ? 1 - (GunState.inspect - pt) / GunState.INSPECT_TICKS : 0;
        float insp = Mth.sin(Mth.clamp(Math.min(i, 1 - i) * 4, 0, 1) * Mth.HALF_PI);

        PoseStack ps = e.getPoseStack();
        ps.pushPose();
        ps.translate(.36f - .4f * slash, -.3f - draw * .6f + .1f * Mth.sin(swing * Mth.TWO_PI), -.62f - .15f * slash);
        ps.mulPose(Axis.YP.rotationDegrees(12 + 65 * slash));
        ps.mulPose(Axis.ZP.rotationDegrees(45 * slash));
        ps.mulPose(Axis.XP.rotationDegrees(22 - 30 * slash));
        ps.translate(-.12f * insp, .08f * insp, 0);
        ps.mulPose(Axis.YP.rotationDegrees(70 * insp));
        ps.scale(.6f, .6f, .6f);

        ps.pushPose();
        float open = 1;
        if (knife.kind.equals("butterfly")) {
            // крутим рукоятки при осмотре
            if (GunState.inspect > 0) open = .5f + .5f * Mth.cos(i * Mth.TWO_PI * 3);
            open = Math.min(open, 1 - draw);
        } else if (knife.kind.equals("karambit")) {
            // вращение на пальце вокруг кольца
            float spin = Mth.clamp((i - .25f) * 2, 0, 1) * 720 + draw * 360;
            ps.translate(0, 0, 3.4f / 16);
            ps.mulPose(Axis.XP.rotationDegrees(spin));
            ps.translate(0, 0, -3.4f / 16);
        } else {
            ps.mulPose(Axis.ZP.rotationDegrees(Mth.clamp((i - .3f) * 2.5f, 0, 1) * 360));
        }
        KnifeModel.render(knife.kind, ps, e.getMultiBufferSource(), e.getPackedLight(), open);
        ps.popPose();

        PlayerRenderer pr = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher()
                .<AbstractClientPlayer>getRenderer(player);
        FirstPerson.arm(ps, e.getMultiBufferSource(), e.getPackedLight(), player, pr, true,
                new Vector3f(.3f, -.6f, 1f), new Vector3f(-.3f, .45f, -.85f));
        ps.popPose();
    }
}
