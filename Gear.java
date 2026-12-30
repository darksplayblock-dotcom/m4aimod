package com.example.m4mod;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public class Gear {
    public static final List<RegistryObject<Item>> ALL = new ArrayList<>();

    static void init() {
        for (String knife : new String[]{"knife", "m9", "karambit", "butterfly"}) {
            int bonus = knife.equals("knife") ? 1 : 2;
            ALL.add(M4Mod.ITEMS.register(knife, () -> new KnifeItem(knife, bonus, new Item.Properties())));
        }
        for (Camo camo : Camo.values())
            for (ArmorItem.Type type : ArmorItem.Type.values())
                ALL.add(M4Mod.ITEMS.register(camo.id + "_" + type.getName(),
                        () -> new TacticalArmorItem(camo, type, new Item.Properties())));
    }

    public enum Camo implements ArmorMaterial {
        FOREST("forest"), DESERT("desert"), SWAT("swat");

        public final String id;
        Camo(String id) { this.id = id; }

        @Override public int getDurabilityForType(ArmorItem.Type t) { return ArmorMaterials.DIAMOND.getDurabilityForType(t); }
        @Override public int getDefenseForType(ArmorItem.Type t) { return ArmorMaterials.DIAMOND.getDefenseForType(t); }
        @Override public int getEnchantmentValue() { return 10; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.IRON_INGOT); }
        @Override public String getName() { return M4Mod.ID + ":" + id; }
        @Override public float getToughness() { return 1.5f; }
        @Override public float getKnockbackResistance() { return 0f; }
    }
}
