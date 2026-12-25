package com.hoshino.cti.mixin.thermal;

import cofh.thermal.lib.common.ThermalAugmentRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

import static cofh.lib.util.constants.NBTTags.TAG_AUGMENT_TYPE_UPGRADE;

@Mixin(value = ThermalAugmentRules.class, remap = false)
public abstract class ThermalAugmentRulesMixin {
    @Shadow
    @Final
    private static Set<String> TYPE_EXC;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void cti$makeUpgradesExclusive(CallbackInfo ci) {
        TYPE_EXC.add(TAG_AUGMENT_TYPE_UPGRADE);
    }
}
