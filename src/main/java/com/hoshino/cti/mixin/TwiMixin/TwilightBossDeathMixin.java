package com.hoshino.cti.mixin.TwiMixin;

import com.hoshino.cti.mixin.LivingEntityAccessor;
import com.hoshino.cti.util.Damage.TwilightBossDeath;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.hoshino.cti.util.Damage.StrictDeathHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.entity.boss.AlphaYeti;
import twilightforest.entity.boss.Hydra;
import twilightforest.entity.boss.KnightPhantom;
import twilightforest.entity.boss.Lich;
import twilightforest.entity.boss.Minoshroom;
import twilightforest.entity.boss.Naga;
import twilightforest.entity.boss.SnowQueen;
import twilightforest.entity.boss.UrGhast;

@Mixin({AlphaYeti.class, Hydra.class, KnightPhantom.class, Lich.class,
        Minoshroom.class, Naga.class, SnowQueen.class, UrGhast.class})
public abstract class TwilightBossDeathMixin implements TwilightBossDeath {
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void cti$skipRepeatedDeath(DamageSource source, CallbackInfo ci) {
        LivingEntity boss = (LivingEntity) (Object) this;
        if (boss.isRemoved() || ((LivingEntityAccessor) boss).getDead()) ci.cancel();
    }

    // TF 4389567: the first branch in all eight overrides is the server-side
    // check immediately after super.die(). KnightPhantom uses instanceof here.
    // Forge cancellation returns from the parent only, leaving dead == false.
    @Inject(method = "die", at = @At(value = "JUMP", ordinal = 0), cancellable = true)
    private void cti$requireConfirmedDeath(DamageSource source, CallbackInfo ci) {
        LivingEntity boss = (LivingEntity) (Object) this;
        LivingEntityAccessor state = (LivingEntityAccessor) boss;
        if (!boss.level.isClientSide && DamageSourceUtil.isBypassRespawn(source)
                && DamageSourceUtil.getDamageLevel(source) == DamageSourceUtil.PIERCING_LEVEL) {
            // A third-party listener may ignore the bypass flag. Do not post the event twice.
            if (!state.getDead()) StrictDeathHandler.finishDeath(boss, source, true);
            else if (boss.getHealth() > 0) boss.setHealth(0);
        }
        if (!state.getDead()) ci.cancel();
    }
}
