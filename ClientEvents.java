package com.example.m4mod.client;

import com.example.m4mod.GunType;
import com.example.m4mod.M4A1Item;
import com.example.m4mod.M4Mod;
import com.example.m4mod.Net;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = M4Mod.ID, value = Dist.CLIENT)
public class ClientEvents {
    static final KeyMapping RELOAD = key("reload", GLFW.GLFW_KEY_R);
    static final KeyMapping MODE = key("mode", GLFW.GLFW_KEY_V);
    static final KeyMapping INSPECT = key("inspect", GLFW.GLFW_KEY_H);
    private static int mode, cooldown, burst;
    private static boolean wasDown;

    private static GunType type(ItemStack s) { return ((M4A1Item) s.getItem()).type; }

    /** true, если смотрим на сундук, печь, дверь и т.п. - тогда ПКМ открывает, а не целится. */
    private static boolean usable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player.isShiftKeyDown() || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return false;
        BlockState s = mc.level.getBlockState(hit.getBlockPos());
        return s.hasBlockEntity() || s.getBlock() instanceof DoorBlock || s.getBlock() instanceof TrapDoorBlock
                || s.getBlock() instanceof FenceGateBlock || s.getBlock() instanceof CraftingTableBlock;
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.m4mod." + name, InputConstants.Type.KEYSYM, code, "itemGroup.m4mod");
    }

    @Mod.EventBusSubscriber(modid = M4Mod.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Keys {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent e) {
            e.register(RELOAD);
            e.register(MODE);
            e.register(INSPECT);
        }
    }

    private static boolean holding(LocalPlayer p) {
        return p != null && p.getMainHandItem().getItem() instanceof M4A1Item;
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (!holding(p)) return;
        // ЛКМ - огонь; ПКМ - прицел (стоя и в приседе)
        if (e.isAttack() || (e.isUseItem() && !usable())) {
            e.setSwingHand(false);
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.isPaused()) return;

        GunState.aimO = GunState.aim;
        GunState.sprintO = GunState.sprint;
        GunState.recoilO = GunState.recoil;
        GunState.recoil *= 0.55f;
        if (GunState.flash > 0) GunState.flash--;
        if (GunState.boltTicks > 0) GunState.boltTicks--;
        if (GunState.inspect > 0) GunState.inspect--;
        if (GunState.cycle > 0) {
            GunState.cycle--;
            if (GunState.cycle == GunState.CYCLE_TICKS * 2 / 3) p.playSound(M4Mod.CHARGE.get(), 1, .9f);
        }
        if (!holding(p)) GunState.cycle = 0;
        GunState.shells.removeIf(s -> ++s[0] > 12);
        if (cooldown > 0) cooldown--;

        boolean has = holding(p);
        ItemStack gun = p.getMainHandItem();
        boolean reloading = has && M4A1Item.reload(gun) > 0;
        boolean trigger = has && mc.screen == null && mc.options.keyAttack.isDown();
        boolean aiming = has && mc.screen == null && mc.options.keyUse.isDown() && !usable() && !reloading;
        boolean running = has && p.isSprinting() && !aiming && !trigger && !reloading;
        GunState.aim = approach(GunState.aim, aiming ? 1 : 0, .25f);
        GunState.sprint = approach(GunState.sprint, running ? 1 : 0, .2f);

        while (RELOAD.consumeClick()) if (has) { Net.CHANNEL.sendToServer(new Net.Action(1, false)); GunState.inspect = 0; burst = 0; }
        while (MODE.consumeClick()) if (has) {
            mode = (mode + 1) % type(gun).modes.length;
            burst = 0;
            p.playSound(M4Mod.EMPTY.get(), .6f, 1.4f);
        }
        boolean knife = p.getMainHandItem().getItem() instanceof com.example.m4mod.KnifeItem;
        while (INSPECT.consumeClick()) if (knife || has && !reloading && !aiming) GunState.inspect = GunState.INSPECT_TICKS;
        if (!has || reloading) { burst = 0; if (!knife) GunState.inspect = 0; wasDown = trigger; return; }

        GunType type = type(gun);
        String current = type.modes[mode % type.modes.length];
        boolean pressed = trigger && !wasDown;
        wasDown = trigger;
        if (pressed && current.equals("burst") && burst == 0) burst = 3;
        boolean want = current.equals("auto") ? trigger : current.equals("burst") ? burst > 0 : pressed;
        if (!want || cooldown > 0) return;

        if (M4A1Item.ammo(gun) <= 0) {
            burst = 0;
            if (pressed) {
                p.playSound(M4Mod.EMPTY.get(), 1, 1);
                Net.CHANNEL.sendToServer(new Net.Action(1, false));
            }
            return;
        }
        Net.CHANNEL.sendToServer(new Net.Action(0, aiming));
        cooldown = type.cooldown;
        if (burst > 0) burst--;
        effects(p, aiming, type);
    }

    private static void effects(LocalPlayer p, boolean aiming, GunType type) {
        GunState.recoil = Math.min(GunState.recoil + .4f + type.recoil * .6f, 2.2f);
        GunState.recoilO = GunState.recoil;
        GunState.flash = 1;
        GunState.flashRoll = p.getRandom().nextFloat() * 360;
        GunState.boltTicks = 1;
        boolean boltAction = type == GunType.AWP;
        if (boltAction) GunState.cycle = GunState.CYCLE_TICKS;
        GunState.inspect = 0;
        GunState.shells.add(new int[]{boltAction ? -12 : 0, p.getRandom().nextInt(7) - 3});
        float k = aiming ? .5f : 1;
        p.setXRot(p.getXRot() - type.recoil * k);
        p.setYRot(p.getYRot() + (p.getRandom().nextFloat() - .5f) * .6f * k);
        // дым у дула
        Vec3 look = p.getLookAngle();
        Vec3 side = look.cross(new Vec3(0, 1, 0)).normalize().scale(aiming ? 0 : .22);
        Vec3 m = p.getEyePosition().add(look.scale(1.3)).add(side).add(0, -.15, 0);
        p.level().addParticle(ParticleTypes.SMOKE, m.x, m.y, m.z, look.x * .03, .02, look.z * .03);
    }

    private static float approach(float v, float target, float step) {
        return v < target ? Math.min(target, v + step) : Math.max(target, v - step);
    }

    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent e) {
        if (GunState.aim > 0) e.setNewFovModifier(e.getNewFovModifier() * (1 - zoom() * GunState.aim));
    }

    private static float zoom() {
        LocalPlayer p = Minecraft.getInstance().player;
        return holding(p) ? type(p.getMainHandItem()).zoom : 0;
    }

    /** Оптический прицел: чёрная рамка с круглым окном и перекрестие. */
    @SubscribeEvent
    public static void scopeOverlay(RenderGuiEvent.Pre e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (!holding(p) || !type(p.getMainHandItem()).scope || GunState.aim <= .85f
                || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        var g = e.getGuiGraphics();
        int w = e.getWindow().getGuiScaledWidth(), h = e.getWindow().getGuiScaledHeight();
        int cx = w / 2, cy = h / 2, r = h * 46 / 100;
        for (int y = 0; y < h; y++) {
            int dy = y - cy;
            int half = Math.abs(dy) < r ? (int) Math.sqrt(r * r - dy * dy) : 0;
            g.fill(0, y, cx - half, y + 1, 0xFF000000);
            g.fill(cx + half, y, w, y + 1, 0xFF000000);
        }
        g.fill(cx - r, cy, cx + r, cy + 1, 0xFF000000);
        g.fill(cx, cy - r, cx + 1, cy + r, 0xFF000000);
        for (int i = 1; i <= 4; i++) g.fill(cx - 3, cy + i * r / 8, cx + 4, cy + i * r / 8 + 1, 0xFF000000);
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFF2020);
    }

    @SubscribeEvent
    public static void hideCrosshair(RenderGuiOverlayEvent.Pre e) {
        if (GunState.aim > .5f && e.getOverlay() == VanillaGuiOverlay.CROSSHAIR.type()) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void hud(RenderGuiOverlayEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.getOverlay() != VanillaGuiOverlay.HOTBAR.type() || !holding(mc.player)) return;
        ItemStack gun = mc.player.getMainHandItem();
        int w = e.getWindow().getGuiScaledWidth(), h = e.getWindow().getGuiScaledHeight();
        int ammo = M4A1Item.ammo(gun);
        String text = ammo + " / " + mc.player.getInventory().countItem(type(gun).ammo.get());
        e.getGuiGraphics().drawString(mc.font, text, w - 80, h - 40, ammo <= 5 ? 0xFF5555 : 0xFFFFFF);
        Component state = Component.translatable(M4A1Item.reload(gun) > 0 ? "hud.m4mod.reload" : "hud.m4mod." + type(gun).modes[mode % type(gun).modes.length]);
        e.getGuiGraphics().drawString(mc.font, state, w - 80, h - 28, 0xFFCC55);
    }
}
