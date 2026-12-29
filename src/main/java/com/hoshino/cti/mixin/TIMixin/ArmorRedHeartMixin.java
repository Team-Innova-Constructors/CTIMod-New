package com.hoshino.cti.mixin.TIMixin;

import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.xiaoyue.tinkers_ingenuity.modifiers.armor.ArmorRedHeart;
import com.xiaoyue.tinkers_ingenuity.content.library.context.ArmorAttackContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ArmorRedHeart.class, remap = false)
public class ArmorRedHeartMixin {
    @Inject(method = "getBonus", at = @At("HEAD"), cancellable = true, require = 1)
    private void cti$scaleBonus(ArmorAttackContext context, CallbackInfoReturnable<Float> cir) {
        float efficiency = DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(context.source()), 2);
        cir.setReturnValue(Math.min(0.15F, context.entity().getHealth() * 0.005F * efficiency));
    }
}
