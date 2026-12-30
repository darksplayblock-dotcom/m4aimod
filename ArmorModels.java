package com.example.m4mod.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.LivingEntity;

/** Шлем с креплением ПНВ и бронежилет с подсумками (объёмные детали поверх брони). */
public class ArmorModels {
    private static HumanoidModel<LivingEntity> helmet, vest;

    public static HumanoidModel<LivingEntity> helmet() {
        if (helmet == null) {
            MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1f), 0);
            PartDefinition head = mesh.getRoot().getChild("head");
            add(head, "nvg", -1, -9, -6, 2, 2, 1);
            add(head, "ear_l", 4.5f, -5, -1, 1, 3, 2);
            add(head, "ear_r", -5.5f, -5, -1, 1, 3, 2);
            add(head, "top", -1, -10, -1, 2, 1, 2);
            helmet = bake(mesh);
        }
        return helmet;
    }

    public static HumanoidModel<LivingEntity> vest() {
        if (vest == null) {
            MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1f), 0);
            PartDefinition body = mesh.getRoot().getChild("body");
            add(body, "pouch_1", -4.2f, 7, -4, 2, 4, 1);
            add(body, "pouch_2", -1, 7, -4, 2, 4, 1);
            add(body, "pouch_3", 2.2f, 7, -4, 2, 4, 1);
            add(body, "radio", 1.5f, 1, -4, 2, 3, 1);
            add(body, "pack_l", -3.5f, 2, 3, 3, 3, 1);
            add(body, "pack_r", 0.5f, 2, 3, 3, 3, 1);
            vest = bake(mesh);
        }
        return vest;
    }

    private static void add(PartDefinition parent, String name, float x, float y, float z, float w, float h, float d) {
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(56, 16).addBox(x, y, z, w, h, d), PartPose.ZERO);
    }

    private static HumanoidModel<LivingEntity> bake(MeshDefinition mesh) {
        return new HumanoidModel<>(LayerDefinition.create(mesh, 64, 32).bakeRoot());
    }
}
