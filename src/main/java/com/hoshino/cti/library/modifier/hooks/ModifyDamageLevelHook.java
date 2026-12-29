package com.hoshino.cti.library.modifier.hooks;

import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.hoshino.cti.library.modifier.CtiModifierHook;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Collection;

@FunctionalInterface
public interface ModifyDamageLevelHook {
    /**
     * 仅处理攻击者 attacker 的主手和副手，按主手、副手的顺序分发。
     * 通过 event.getDamageLevel() 读取前序结果，用 setMinDamageLevel、addDamageLevel 等修改等级。
     * 仅限特定槽位生效的词条应自行判断 slot。
     */
    void modifyDamageLevel(LivingEntity attacker, IToolStackView tool, ModifierEntry modifier, EquipmentContext context,
                           EquipmentSlot slot, DamageSourcePrepareEvent event);

    record AllMerger(Collection<ModifyDamageLevelHook> modules) implements ModifyDamageLevelHook {
        @Override
        public void modifyDamageLevel(LivingEntity attacker, IToolStackView tool, ModifierEntry modifier, EquipmentContext context,
                                      EquipmentSlot slot, DamageSourcePrepareEvent event) {
            for (var module : modules) {
                if (DamageSourceUtil.isPiercingDamage(event.getSource())) return;
                module.modifyDamageLevel(attacker, tool, modifier, context, slot, event);
            }
        }
    }

    static void dispatch(LivingEntity attacker, DamageSourcePrepareEvent event) {
        EquipmentContext context = new EquipmentContext(attacker);
        dispatchHand(attacker, context, EquipmentSlot.MAINHAND, event);
        if (!DamageSourceUtil.isPiercingDamage(event.getSource())) {
            dispatchHand(attacker, context, EquipmentSlot.OFFHAND, event);
        }
    }

    private static void dispatchHand(LivingEntity attacker, EquipmentContext context, EquipmentSlot slot,
                                     DamageSourcePrepareEvent event) {
        IToolStackView tool = context.getToolInSlot(slot);
        if (tool == null || tool.isBroken()) return;
        var hook = CtiModifierHook.MODIFY_DAMAGE_LEVEL;
        for (ModifierEntry entry : tool.getModifierList()) {
            if (!entry.getModifier().getHooks().hasHook(hook)) continue;
            entry.getHook(hook).modifyDamageLevel(attacker, tool, entry, context, slot, event);
            if (DamageSourceUtil.isPiercingDamage(event.getSource())) return;
        }
    }
}
