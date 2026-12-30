package com.example.m4mod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

@Mod(M4Mod.ID)
public class M4Mod {
    public static final String ID = "m4mod";

    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final List<RegistryObject<Item>> GUNS = new ArrayList<>();
    static {
        for (GunType t : GunType.values())
            GUNS.add(ITEMS.register(t.id, () -> new M4A1Item(t, new Item.Properties().stacksTo(1))));
    }
    public static final RegistryObject<Item> AMMO = ITEMS.register("ammo_556", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> AMMO_762 = ITEMS.register("ammo_762", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> AMMO_9 = ITEMS.register("ammo_9mm", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> AMMO_338 = ITEMS.register("ammo_338", () -> new Item(new Item.Properties()));

    public static final RegistryObject<SoundEvent> SHOT = sound("shot");
    public static final RegistryObject<SoundEvent> EMPTY = sound("empty");
    public static final RegistryObject<SoundEvent> MAG_OUT = sound("mag_out");
    public static final RegistryObject<SoundEvent> MAG_IN = sound("mag_in");
    public static final RegistryObject<SoundEvent> CHARGE = sound("charge");

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.m4mod"))
                .icon(() -> new ItemStack(GUNS.get(0).get()))
                .displayItems((params, out) -> {
                    GUNS.forEach(g -> out.accept(g.get()));
                    out.accept(AMMO.get());
                    out.accept(AMMO_762.get());
                    out.accept(AMMO_9.get());
                    out.accept(AMMO_338.get());
                    Gear.ALL.forEach(g -> out.accept(g.get()));
                }).build());
    }

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, name)));
    }

    public M4Mod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Gear.init();
        ITEMS.register(bus);
        SOUNDS.register(bus);
        TABS.register(bus);
        Net.register();
    }
}
