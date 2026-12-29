package com.hoshino.cti.mixin.L2;

import com.hoshino.cti.util.Damage.DamageSourceUtil;
import dev.xkmc.l2complements.init.registrate.LCItems;
import dev.xkmc.l2hostility.content.entity.BulletType;
import dev.xkmc.l2hostility.content.entity.HostilityBullet;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(HostilityBullet.class)
public abstract class HostilityBulletMixin extends ShulkerBullet {
    @Shadow(remap = false)
    private BulletType type;

    public HostilityBulletMixin(EntityType<? extends ShulkerBullet> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    // 两种弹体都有直击伤害，榴弹的范围伤害另由 BulletType.onHit 创建。
    @ModifyArg(method = "m_5790_", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            index = 0, remap = false, require = 1)
    private DamageSource cti$bulletPenetration(DamageSource source) {
        return DamageSourceUtil.copyWithDamageLevel(source, type == BulletType.EXPLODE ? 1 : 2);
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (pSource.isExplosion()) {
            return false;
        }
        if (type== BulletType.PLAIN) return super.hurt(pSource, pAmount);
        if (pSource.getDirectEntity() instanceof Projectile) {
            if (!this.level.isClientSide()) {
                ItemEntity shard = new ItemEntity(this.level, this.getX(), this.getY(), this.getZ(), new ItemStack(LCItems.EXPLOSION_SHARD.get()));
                this.level.addFreshEntity(shard);
                this.discard();
            }
            return true;
        }

        return super.hurt(pSource, pAmount);
    }
}
