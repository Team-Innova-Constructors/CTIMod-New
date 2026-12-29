package com.hoshino.cti.mixin.TIMixin;

import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.xiaoyue.tinkers_ingenuity.modifiers.armor.Reactive;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

@Mixin(value = Reactive.class, remap = false)
public class ReactiveMixin {
    @ModifyConstant(method = "onModifyTakeDamage", constant = @Constant(floatValue = 0.04F), require = 1)
    private float cti$scaleReduction(float original, IToolStackView tool, int level, EquipmentContext context,
                                     EquipmentSlot slot, DamageSource source, float amount, boolean direct) {
        return 0.02F * DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(source), 1);
    }
}
