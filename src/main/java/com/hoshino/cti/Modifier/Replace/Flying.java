package com.hoshino.cti.Modifier.Replace;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.EquipmentChangeModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentChangeContext;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Flying extends Modifier implements EquipmentChangeModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.EQUIPMENT_CHANGE);
    }

    @Override
    public void onEquip(IToolStackView tool, ModifierEntry modifier, EquipmentChangeContext context) {
        if (context.getChangedSlot().getType() != EquipmentSlot.Type.ARMOR) return;
        if (context.getEntity() instanceof Player player && !player.level.isClientSide && !player.isCreative() && !player.isSpectator()) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
            }
        }
    }

    @Override
    public void onUnequip(IToolStackView tool, ModifierEntry modifier, EquipmentChangeContext context) {
        if (context.getChangedSlot().getType() != EquipmentSlot.Type.ARMOR) return;
        if (context.getEntity() instanceof Player player && !player.level.isClientSide && !player.isCreative() && !player.isSpectator()) {
            if (!player.getAbilities().mayfly) return;
            // NBT 更新也会触发卸装回调，同槽位仍提供飞行时保留当前飞行状态。
            if (ModifierUtil.getModifierLevel(context.getReplacement(), this.getId()) > 0) return;
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.ARMOR && slot != context.getChangedSlot()) {
                    if (ModifierUtil.getModifierLevel(player.getItemBySlot(slot), this.getId()) > 0) {
                        return;
                    }
                }
            }
            player.getAbilities().flying = false;
            player.getAbilities().mayfly = false;
            player.onUpdateAbilities();
        }
    }
}
