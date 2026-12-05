package com.hoshino.cti.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;


public class ProjectileUtil {
    //一个简单的弹射物追踪方法
    public static void homingToward(Entity projectile, Entity target, float strength, float baseRadius){
        if (projectile == null || target == null || strength <= -1.0f || !Float.isFinite(strength) || !Float.isFinite(baseRadius)) {
            return;
        }
        Vec3 currentDelta = projectile.getDeltaMovement();
        double velocity = currentDelta.length();
        if (velocity < 1.0E-6 || !Double.isFinite(velocity)) {
            return;
        }
        Vec3 offset = new Vec3(
                target.getX() - projectile.getX(),
                target.getY() + target.getBbHeight() * 0.5 - projectile.getY() - projectile.getBbHeight() * 0.5,
                target.getZ() - projectile.getZ()
        );
        if (offset.lengthSqr() < 1.0E-8) {
            return;
        }
        float distance = Math.max(projectile.distanceTo(target), 1.0E-4f);
        Vec3 movementDirection = currentDelta.normalize().scale(1.0 / (1.0 + strength));
        Vec3 chasingAccelerate = offset.normalize().scale(1.0 + Math.max(0.0f, baseRadius) / distance);
        Vec3 combined = movementDirection.add(chasingAccelerate);
        if (combined.lengthSqr() < 1.0E-8) {
            return;
        }
        Vec3 newMovement = combined.normalize().scale(velocity);
        if (Double.isFinite(newMovement.x) && Double.isFinite(newMovement.y) && Double.isFinite(newMovement.z)) {
            projectile.setDeltaMovement(newMovement);
        }
    }
}
