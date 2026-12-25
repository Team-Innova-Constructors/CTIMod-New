package com.hoshino.cti.mixin.DamageLevel;

import com.hoshino.cti.content.piercingDamage.PiercingDamageHooks;
import com.hoshino.cti.util.Damage.DamageImmunity;
import com.hoshino.cti.util.Damage.DamageLevelAccess;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import net.minecraft.world.damagesource.CombatRules;
import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    // 显式等级从 1 级起无视格挡。未覆盖的穿甲伤害和穿透箭沿用原版判定。
    @Inject(method = "isDamageSourceBlocked", at = @At("HEAD"), cancellable = true, require = 1)
    private void cti$bypassShield(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (((DamageLevelAccess) source).cti$getDamageLevelOverride() >= 1) {
            cir.setReturnValue(false);
        }
    }

    // 只拦截已入世玩家的服务端扣血，避免干扰初始化、读档、治疗及客户端同步。
    @Inject(method = "setHealth", at = @At("HEAD"), cancellable = true, require = 1)
    private void cti$preventDirectHealthLoss(float health, CallbackInfo ci) {
        if ((Object) this instanceof Player player && !player.level.isClientSide
                && player.isAddedToWorld() && health < player.getHealth() && DamageImmunity.isAbsolute(player)) {
            ci.cancel();
        }
    }

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1)
    private DamageSource cti$prepareLivingEntityAttack(DamageSource source, DamageSource original, float amount) {
        LivingEntity target = (LivingEntity) (Object) this;
        if (target instanceof Player) return source;
        return DamageSourcePrepareEvent.prepare(target, source, amount);
    }

    @Inject(method = "hurt", cancellable = true, require = 1, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraftforge/common/ForgeHooks;onLivingAttack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private void cti$routePiercingDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (DamageSourceUtil.isPiercingDamage(source)) {
            cir.setReturnValue(PiercingDamageHooks.onPiercingAttack((LivingEntity) (Object) this, source, amount));
        }
    }

    @Redirect(method = "actuallyHurt", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/entity/LivingEntity;getAbsorptionAmount()F"), require = 1)
    private float cti$LivingEntityAbsorption(LivingEntity target, DamageSource source, float amount) {
        return source.isBypassEnchantments() ? 0.0F : target.getAbsorptionAmount();
    }

    @Redirect(method = "actuallyHurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V"), require = 2)
    private void cti$LivingEntitySetAbsorption(LivingEntity target, float value, DamageSource source, float amount) {
        if (!source.isBypassEnchantments()) target.setAbsorptionAmount(value);
    }

    @Inject(method = "getDamageAfterMagicAbsorb", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;isBypassMagic()Z"))
    private void cti$applyLevelThreeProtection(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (!source.isBypassMagic() || source.isBypassEnchantments()) return;
        LivingEntity target = (LivingEntity) (Object) this;
        int protection = EnchantmentHelper.getDamageProtection(target.getArmorSlots(), source);
        cir.setReturnValue(protection > 0 ? CombatRules.getDamageAfterMagicAbsorb(amount, protection) : amount);
    }
}
