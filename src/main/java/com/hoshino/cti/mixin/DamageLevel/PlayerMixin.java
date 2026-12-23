package com.hoshino.cti.mixin.DamageLevel;

import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.hoshino.cti.content.piercingDamage.PiercingDamageHooks;
import com.hoshino.cti.util.Damage.DamageImmunity;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true, require = 1)
    private void cti$checkImmunity(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (DamageImmunity.isAbsolute((Player) (Object) this)) cir.setReturnValue(false);
    }

    @ModifyVariable(method = "hurt", at = @At(value = "LOAD", ordinal = 0), argsOnly = true, ordinal = 0, require = 1)
    private DamageSource cti$preparePlayerAttack(DamageSource source, DamageSource original, float amount) {
        LivingEntity target = (LivingEntity) (Object) this;
        return DamageSourcePrepareEvent.prepare(target, source, amount);
    }

    @Inject(method = "hurt", cancellable = true, require = 1, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraftforge/common/ForgeHooks;onPlayerAttack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private void cti$routePlayerPiercingDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (DamageSourceUtil.isPiercingDamage(source)) {
            cir.setReturnValue(PiercingDamageHooks.onPiercingAttack((Player) (Object) this, source, amount));
        }
    }

    @Redirect(method = "actuallyHurt", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/entity/player/Player;getAbsorptionAmount()F"), require = 1)
    private float cti$PlayerAbsorption(Player target, DamageSource source, float amount) {
        return source.isBypassEnchantments() ? 0.0F : target.getAbsorptionAmount();
    }

    @Redirect(method = "actuallyHurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setAbsorptionAmount(F)V"), require = 1)
    private void cti$PlayerSetAbsorption(Player target, float value, DamageSource source, float amount) {
        if (!source.isBypassEnchantments()) target.setAbsorptionAmount(value);
    }
}
