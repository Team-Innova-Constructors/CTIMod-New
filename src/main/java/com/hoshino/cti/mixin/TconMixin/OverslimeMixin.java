package com.hoshino.cti.mixin.TconMixin;

import com.hoshino.cti.Modifier.aetherCompact.AmbrosiumPowered;
import com.hoshino.cti.Modifier.genre.resourceConsuming.overslime.OverAetheric;
import com.hoshino.cti.register.CtiModifiers;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.impl.DurabilityShieldModifier;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.modifiers.slotless.OverslimeModifier;

@Mixin(value = OverslimeModifier.class,remap = false)
public abstract class OverslimeMixin extends DurabilityShieldModifier {
    @Shadow public abstract int getShieldCapacity(IToolStackView tool, ModifierEntry modifier);

    @ModifyConstant(method = "<clinit>",constant = @Constant(floatValue = Short.MAX_VALUE))
    @Unique
    private static float modifyOverslimeMaxValue(float constant) {
        return Integer.MAX_VALUE;
    }

    @Inject(at = @At(value = "HEAD"), method = "addOverslime")
    private void onOverslimeChange(IToolStackView tool, ModifierEntry entry, int amount, CallbackInfo ci) {
        if (amount < 0 && tool.getModifierLevel(CtiModifiers.OVER_AETHERIC.getId()) > 0) {
            int current = getShield(tool);
            int deducted = Math.min(current, -amount);
            if (deducted > 0) {
                var data = tool.getPersistentData();
                data.putInt(OverAetheric.KEY_CHARGE, data.getInt(OverAetheric.KEY_CHARGE) + 16 * deducted);
            }
        }
    }
}
