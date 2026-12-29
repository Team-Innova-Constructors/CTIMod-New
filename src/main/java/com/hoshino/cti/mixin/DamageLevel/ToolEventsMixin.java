package com.hoshino.cti.mixin.DamageLevel;

import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.hoshino.cti.util.Damage.TinkerProtection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.armor.ProtectionModifierHook;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.logic.ToolEvents;

@Mixin(value = ToolEvents.class, remap = false)
public abstract class ToolEventsMixin {
    @Redirect(method = "livingHurt", require = 1, at = @At(value = "INVOKE",
            target = "Lslimeknights/tconstruct/library/modifiers/hook/armor/ProtectionModifierHook;getProtectionModifier(" +
                    "Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lslimeknights/tconstruct/library/modifiers/ModifierEntry;" +
                    "Lslimeknights/tconstruct/library/tools/context/EquipmentContext;Lnet/minecraft/world/entity/EquipmentSlot;" +
                    "Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private static float cti$scaleProtection(ProtectionModifierHook hook, IToolStackView tool, ModifierEntry entry,
                                             EquipmentContext context, EquipmentSlot slot, DamageSource source, float current) {
        int defense = TinkerProtection.defenseLevel(entry.getId());
        if (defense == 0) return hook.getProtectionModifier(tool, entry, context, slot, source, current);

        float efficiency = DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(source), defense);
        if (efficiency == 0F) return current;
        // 仅给匠魂的类型判定使用副本，避免 CAN_PROTECT 提前过滤仍有部分免伤的伤害。
        DamageSource checked = source.isBypassMagic() ? DamageSourceUtil.copyWithDamageLevel(source, 2) : source;
        float result = hook.getProtectionModifier(tool, entry, context, slot, checked, current);
        return efficiency == 1F ? result : current + (result - current) * efficiency;
    }
}
