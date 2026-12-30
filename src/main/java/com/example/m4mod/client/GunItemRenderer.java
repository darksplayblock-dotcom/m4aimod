package com.example.m4mod.client;

import com.example.m4mod.GunType;
import com.example.m4mod.M4A1Item;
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
        GunType type = ((M4A1Item) stack.getItem()).type;
        float scale = ctx == ItemDisplayContext.GUI ? Math.min(.55f, 15.4f / (12 - type.muzzle)) : 0.65f;
        ps.scale(scale, scale, scale);
        if (ctx == ItemDisplayContext.GUI) ps.translate(0, 0, -(type.muzzle + 12) / 2 / 16);  // центрируем по длине
        GunModel.render(type, ps, buf, light, 0, 0, 0);
        ps.popPose();
    }
}
