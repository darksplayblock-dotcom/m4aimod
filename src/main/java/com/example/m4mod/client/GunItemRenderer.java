package com.example.m4mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Инвентарь, земля, рамка, вид от третьего лица. */
public class GunItemRenderer extends BlockEntityWithoutLevelRenderer {
    public GunItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buf,
                             int light, int overlay) {
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        float scale = ctx == ItemDisplayContext.GUI ? 0.44f : 0.65f;
        ps.scale(scale, scale, scale);
        if (ctx == ItemDisplayContext.GUI) ps.translate(0, 0, 5.5f / 16);  // центрируем по длине
        GunModel.render(ps, buf, light, 0, 0, 0);
        ps.popPose();
    }
}
