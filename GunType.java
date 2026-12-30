package com.example.m4mod;

import net.minecraft.world.item.Item;
import java.util.function.Supplier;

/** Характеристики всех стволов. Координаты (muzzle, sight, hand, mag) - в пикселях модели. */
public enum GunType {
    //    id     патроны                 маг перез урон пауза бедро  прицел отдача зум   оптика дуло  мушка рука   магазин pitch режимы
    M4A1("m4a1", () -> M4Mod.AMMO.get(),     30, 50,  6, 2,  .030, .004, .7f, .30f, false, -23f,   4.4f, -11.3f, -3.5f, 1.0f,  "auto", "burst", "semi"),
    AK47("ak47", () -> M4Mod.AMMO_762.get(), 30, 56,  8, 3,  .040, .007, 1.3f,.25f, false, -23f,   3.9f, -11f,   -3.8f, .85f,  "auto", "semi"),
    MP5("mp5",   () -> M4Mod.AMMO_9.get(),   30, 44,  4, 2,  .035, .010, .4f, .20f, false, -16f,   4.2f, -9.5f,  -3.5f, 1.35f, "auto", "burst", "semi"),
    AWP("awp",   () -> M4Mod.AMMO_338.get(),  5, 70, 34, 30, .120, .000, 3.5f,.80f, true,  -30f,   4.6f, -10f,   -3.3f, .6f,   "semi"),
    SVD("svd",   () -> M4Mod.AMMO_762.get(), 10, 60, 16, 9,  .080, .001, 2.2f,.70f, true,  -30f,   4.6f, -11f,   -3.5f, .72f,  "semi");

    public final String id;
    public final Supplier<Item> ammo;
    public final int mag, reloadTicks, cooldown;
    public final float damage, recoil, zoom, muzzle, sight, hand, magZ, pitch;
    public final double hipSpread, aimSpread;
    public final boolean scope;
    public final String[] modes;

    GunType(String id, Supplier<Item> ammo, int mag, int reloadTicks, float damage, int cooldown, double hip, double aim,
            float recoil, float zoom, boolean scope, float muzzle, float sight, float hand, float magZ, float pitch,
            String... modes) {
        this.id = id; this.ammo = ammo; this.mag = mag; this.reloadTicks = reloadTicks; this.damage = damage;
        this.cooldown = cooldown; this.hipSpread = hip; this.aimSpread = aim; this.recoil = recoil; this.zoom = zoom;
        this.scope = scope; this.muzzle = muzzle; this.sight = sight; this.hand = hand; this.magZ = magZ;
        this.pitch = pitch; this.modes = modes;
    }
}
