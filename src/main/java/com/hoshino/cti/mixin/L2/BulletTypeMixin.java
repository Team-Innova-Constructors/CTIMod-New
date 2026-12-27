package com.hoshino.cti.mixin.L2;

import dev.xkmc.l2hostility.content.entity.BulletType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BulletType.class)
public class BulletTypeMixin {
    @Inject(method = "onAttackedByOthers",at = @At("HEAD"),remap = false, cancellable = true)
    private void set(int level, LivingEntity entity, LivingAttackEvent event, CallbackInfo ci){
        // 保留原版的潜影弹伤害免疫
        if (event.getSource().getEntity() instanceof ShulkerBullet) {
            event.setCanceled(true);
        }
        // 不再直接免疫爆炸伤害：跳过 L2 原版对榴弹/潜影词条的爆炸伤害取消逻辑，
        // 改由 L2LivingEvents#capShulkerExplosionDamage 将最终爆炸伤害固定为 1 点
        ci.cancel();
    }
}
