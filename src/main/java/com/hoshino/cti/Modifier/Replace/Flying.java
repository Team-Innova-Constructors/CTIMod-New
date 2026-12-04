package com.hoshino.cti.Modifier.Replace;

import com.marth7th.solidarytinker.extend.superclass.ArmorModifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.EquipmentChangeContext;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Flying extends ArmorModifier {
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
