package com.hoshino.cti.mixin.TIMixin;

import com.xiaoyue.tinkers_ingenuity.utils.ToolUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.Iterator;
import java.util.Objects;

@Mixin(value = ToolUtils.class, remap = false)
public class ToolUtilsMixin {
    @Inject(at = {@At("RETURN")}, method = {"hasMetaIn"}, cancellable = true)
    private static void addSplendid(ToolStack tool, String id, CallbackInfoReturnable<Boolean> cir) {
        if (id.equals("tinkers_ingenuity:splendid")) {
            cir.setReturnValue(false);
            return;
        }
        for (MaterialVariant material : tool.getMaterials().getList()) {
            if (material.get().getIdentifier().toString().equals(id)) {
                cir.setReturnValue(true);
                return;
            }
        }
        cir.setReturnValue(false);
    }
}
