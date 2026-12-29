package com.hoshino.cti.mixin.L2;

import com.hoshino.cti.util.Damage.DamageSourceUtil;
import dev.xkmc.l2hostility.content.entity.BulletType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BulletType.class)
public class BulletTypeMixin {
    @ModifyArg(method = "onHit", at = @At(value = "INVOKE",
            target = "Ldev/xkmc/l2hostility/backport/explosion/VanillaExplosionContext;<init>(" +
                    "Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;" +
                    "Lnet/minecraft/world/level/ExplosionDamageCalculator;ZLnet/minecraft/world/level/Explosion$BlockInteraction;)V"),
            index = 1, remap = false, require = 1)
    private DamageSource cti$grenadePenetration(Entity projectile, DamageSource source,
                                                ExplosionDamageCalculator calculator, boolean fire,
                                                Explosion.BlockInteraction interaction) {
        if (!(projectile instanceof ShulkerBullet bullet)) return source;
        LivingEntity owner = bullet.getOwner() instanceof LivingEntity living ? living : null;
        return DamageSourceUtil.copyWithDamageLevel(source == null ? DamageSource.explosion(owner) : source, 1);
    }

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
