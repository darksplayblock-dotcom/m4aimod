package com.example.m4mod;

import com.example.m4mod.client.ArmorModels;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class TacticalArmorItem extends ArmorItem {
    public TacticalArmorItem(Gear.Camo camo, ArmorItem.Type type, Properties p) { super(camo, type, p); }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity e, ItemStack s, EquipmentSlot slot,
                                                          HumanoidModel<?> original) {
                if (slot == EquipmentSlot.HEAD) return ArmorModels.helmet();
                if (slot == EquipmentSlot.CHEST) return ArmorModels.vest();
                return original;
            }
        });
    }
}
