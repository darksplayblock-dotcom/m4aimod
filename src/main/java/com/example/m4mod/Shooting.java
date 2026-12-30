package com.example.m4mod;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Shooting {

    static void shoot(ServerPlayer p, boolean aiming) {
        ItemStack gun = p.getMainHandItem();
        if (!(gun.getItem() instanceof M4A1Item item) || M4A1Item.reload(gun) > 0) return;
        ServerLevel level = (ServerLevel) p.level();
        int ammo = M4A1Item.ammo(gun);
        if (ammo <= 0) return;
        long now = level.getGameTime();
        GunType type = item.type;
        // защита от слишком частой стрельбы (с запасом на лаг сети)
        if (Math.abs(now - gun.getOrCreateTag().getLong("last")) < Math.max(1, type.cooldown - 2)) return;
        gun.getOrCreateTag().putLong("last", now);
        gun.getOrCreateTag().putInt("ammo", ammo - 1);

        double spread = aiming ? type.aimSpread : type.hipSpread;
        Vec3 look = p.getLookAngle();
        Vec3 dir = look.add(p.getRandom().nextGaussian() * spread,
                p.getRandom().nextGaussian() * spread,
                p.getRandom().nextGaussian() * spread).normalize();
        Vec3 start = p.getEyePosition();
        Vec3 end = start.add(dir.scale(type.scope ? 200 : 96));

        BlockHitResult block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
        AABB box = p.getBoundingBox().expandTowards(end.subtract(start)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, p, start, end, box,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());

        if (hit != null) {
            end = hit.getLocation();
            Entity target = hit.getEntity();
            target.invulnerableTime = 0;
            target.hurt(level.damageSources().playerAttack(p), type.damage);
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, end.x, end.y, end.z, 3, 0.1, 0.1, 0.1, 0.1);
        } else if (block.getType() != HitResult.Type.MISS) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(block.getBlockPos())),
                    end.x, end.y, end.z, 14, 0.05, 0.05, 0.05, 0.1);
            level.sendParticles(ParticleTypes.SMOKE, end.x, end.y, end.z, 4, 0.03, 0.03, 0.03, 0.01);
            level.sendParticles(ParticleTypes.LAVA, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        }

        // трассер
        double len = end.distanceTo(start);
        for (double d = 3; d < len; d += 1.5) {
            Vec3 v = start.add(dir.scale(d));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, v.x, v.y - 0.1, v.z, 1, 0, 0, 0, 0);
        }
        level.playSound(null, p.getX(), p.getY(), p.getZ(), M4Mod.SHOT.get(), SoundSource.PLAYERS,
                type.scope ? 5f : 3f, type.pitch * (0.95f + p.getRandom().nextFloat() * 0.1f));
    }
}
