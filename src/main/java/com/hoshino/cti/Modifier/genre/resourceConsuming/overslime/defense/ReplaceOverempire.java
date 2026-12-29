package com.hoshino.cti.Modifier.genre.resourceConsuming.overslime.defense;

import com.hoshino.cti.Modifier.genre.resourceConsuming.overslime.base.BasicOverslimeModifier;
import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.TinkerModifiers;

public class ReplaceOverempire extends BasicOverslimeModifier implements ModifyDamageModifierHook {
    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        var os = TinkerModifiers.overslime.get();
        int stacks = os.getShield(tool) / 160;
        if (stacks > 0) {
            float efficiency = DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(source), 2);
            int cap = Math.min(15 * modifier.getLevel(), 30);
            os.addOverslime(tool, modifier, -5 * Math.min(stacks, cap));
            amount -= amount * 0.02f * Math.min(stacks * efficiency, cap);
        }
        return Math.max(0f, amount);
    }
}
