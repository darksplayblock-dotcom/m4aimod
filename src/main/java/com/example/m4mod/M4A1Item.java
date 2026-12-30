package com.example.m4mod;

import com.example.m4mod.client.GunItemRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.List;
import java.util.function.Consumer;

public class M4A1Item extends Item {
    public static final int MAG = 30;
    public static final int RELOAD_TICKS = 50;

    public M4A1Item(Properties p) { super(p); }

    public static int ammo(ItemStack s) { return s.getOrCreateTag().getInt("ammo"); }
    public static int reload(ItemStack s) { return s.hasTag() ? s.getTag().getInt("reload") : 0; }

    public static void startReload(ServerPlayer player) {
        ItemStack gun = player.getMainHandItem();
        if (!(gun.getItem() instanceof M4A1Item) || reload(gun) > 0 || ammo(gun) >= MAG) return;
        if (!player.getAbilities().instabuild && player.getInventory().countItem(M4Mod.AMMO.get()) == 0) return;
        gun.getOrCreateTag().putInt("reload", RELOAD_TICKS);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) return;
        int t = reload(stack);
        if (t <= 0) return;
        if (player.getMainHandItem() != stack) {   // сменили оружие - перезарядка отменяется
            stack.getOrCreateTag().putInt("reload", 0);
            return;
        }
        int done = RELOAD_TICKS - t;
        if (done == 8) play(player, M4Mod.MAG_OUT.get());
        if (done == 28) play(player, M4Mod.MAG_IN.get());
        if (done == 39) play(player, M4Mod.CHARGE.get());
        stack.getOrCreateTag().putInt("reload", t - 1);
        if (t == 1) fill(player, stack);
    }

    private static void play(ServerPlayer p, SoundEvent s) {
        ((ServerLevel) p.level()).playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, 1f, 1f);
    }

    private static void fill(ServerPlayer player, ItemStack gun) {
        int need = MAG - ammo(gun);
        if (player.getAbilities().instabuild) {
            gun.getOrCreateTag().putInt("ammo", MAG);
            return;
        }
        int taken = 0;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && taken < need; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(M4Mod.AMMO.get())) {
                int n = Math.min(need - taken, s.getCount());
                s.shrink(n);
                taken += n;
            }
        }
        gun.getOrCreateTag().putInt("ammo", ammo(gun) + taken);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) { return true; }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) {
        int a = stack.hasTag() ? stack.getTag().getInt("ammo") : 0;
        tip.add(Component.translatable("tooltip.m4mod.ammo", a, MAG));
        tip.add(Component.translatable("tooltip.m4mod.keys"));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private GunItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new GunItemRenderer();
                return renderer;
            }

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity e, InteractionHand hand, ItemStack stack) {
                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }
        });
    }
}
