package com.example.m4mod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class Net {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(M4Mod.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    /** action: 0 - выстрел, 1 - перезарядка */
    public record Action(int action, boolean aiming) {
        static void encode(Action m, FriendlyByteBuf b) { b.writeByte(m.action); b.writeBoolean(m.aiming); }
        static Action decode(FriendlyByteBuf b) { return new Action(b.readByte(), b.readBoolean()); }
        static void handle(Action m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || p.isSpectator()) return;
                if (m.action == 0) Shooting.shoot(p, m.aiming);
                else M4A1Item.startReload(p);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    static void register() {
        CHANNEL.registerMessage(0, Action.class, Action::encode, Action::decode, Action::handle);
    }
}
