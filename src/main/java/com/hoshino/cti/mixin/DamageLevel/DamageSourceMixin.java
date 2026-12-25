package com.hoshino.cti.mixin.DamageLevel;

import com.hoshino.cti.content.piercingDamage.IPiercingSource;
import com.hoshino.cti.util.Damage.DamageLevelAccess;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DamageSource.class)
public abstract class DamageSourceMixin implements DamageLevelAccess {
    @Unique private int cti$damageLevelOverride = DamageLevelAccess.NO_OVERRIDE;
    @Unique private boolean cti$bypassRespawn;

    @Override
    public int cti$getDamageLevelOverride() {
        return cti$damageLevelOverride;
    }

    @Override
    public void cti$initializeDamageLevel(int level) {
        cti$damageLevelOverride = level;
    }

    @Override
    public boolean cti$isBypassRespawn() {
        return cti$bypassRespawn;
    }

    @Override
    public DamageLevelAccess cti$copyWithDamageLevel(int level, boolean bypassRespawn) {
        try {
            DamageSourceMixin copy = (DamageSourceMixin) super.clone();
            copy.cti$damageLevelOverride = level;
            copy.cti$bypassRespawn = bypassRespawn;
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public void cti$resetDamageLevelOverride() {
        cti$damageLevelOverride = DamageLevelAccess.NO_OVERRIDE;
    }

    // 只向上查询相邻等级，避免调用 getDamageLevel 时递归，也不修改共享伤害源。
    @Inject(method = "isBypassArmor", at = @At("RETURN"), cancellable = true)
    private void cti$inheritArmor(CallbackInfoReturnable<Boolean> cir) {
        if (cti$damageLevelOverride != DamageLevelAccess.NO_OVERRIDE) {
            cir.setReturnValue(cti$damageLevelOverride >= 2);
        } else if (!cir.getReturnValueZ() && ((DamageSource) (Object) this).isBypassMagic()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isBypassMagic", at = @At("RETURN"), cancellable = true)
    private void cti$inheritMagic(CallbackInfoReturnable<Boolean> cir) {
        if (cti$damageLevelOverride != DamageLevelAccess.NO_OVERRIDE) {
            cir.setReturnValue(cti$damageLevelOverride >= 3);
        } else if (!cir.getReturnValueZ() && ((DamageSource) (Object) this).isBypassEnchantments()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isBypassEnchantments", at = @At("RETURN"), cancellable = true)
    private void cti$inheritEnchantments(CallbackInfoReturnable<Boolean> cir) {
        if (cti$damageLevelOverride != DamageLevelAccess.NO_OVERRIDE) {
            cir.setReturnValue(cti$damageLevelOverride >= 4);
        } else if (!cir.getReturnValueZ() && ((DamageSource) (Object) this).isBypassInvul()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isBypassInvul", at = @At("RETURN"), cancellable = true)
    private void cti$inheritInvul(CallbackInfoReturnable<Boolean> cir) {
        if (cti$damageLevelOverride != DamageLevelAccess.NO_OVERRIDE) {
            cir.setReturnValue(cti$damageLevelOverride >= 5);
        } else if (this instanceof IPiercingSource) {
            cir.setReturnValue(true);
        }
    }
}
