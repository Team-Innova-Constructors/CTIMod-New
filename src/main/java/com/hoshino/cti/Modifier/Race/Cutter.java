package com.hoshino.cti.Modifier.Race;

import com.hoshino.cti.util.CommonUtil;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Cutter extends Modifier implements MeleeHitModifierHook , MeleeDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.isFullyCharged()) {
            var target = context.getLivingTarget();
            var attacker = context.getPlayerAttacker();
            if (target == null || attacker == null) return;
            if(target instanceof Player)return;
            if(target.getArmorValue()<5)return;

            var maxArmorAttr = target.getAttribute(Attributes.ARMOR);
            if (maxArmorAttr != null) {
                var modifierId = CommonUtil.UUIDFromAnyString("cutter");
                var nbt = target.getPersistentData();
                int currentStacks = nbt.getInt("CutterArmorDebuffStacks") + modifier.getLevel();
                nbt.putInt("CutterArmorDebuffStacks", currentStacks);
                double totalReduction = -0.06 * currentStacks;
                if(totalReduction<-1){
                    totalReduction=-1;
                }
                if (maxArmorAttr.getModifier(modifierId) != null) {
                    maxArmorAttr.removeModifier(modifierId);
                }
                var attModifier = new AttributeModifier(modifierId, "cutter", totalReduction, AttributeModifier.Operation.MULTIPLY_TOTAL);
                maxArmorAttr.addTransientModifier(attModifier);
            }
        }
    }

    @Override
    public float getMeleeDamage(IToolStackView iToolStackView, ModifierEntry modifierEntry, ToolAttackContext toolAttackContext, float v, float v1) {
        return v1+15 * modifierEntry.getLevel();
    }
}
