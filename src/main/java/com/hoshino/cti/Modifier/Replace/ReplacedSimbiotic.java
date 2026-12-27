package com.hoshino.cti.Modifier.Replace;

import com.c2h6s.etshtinker.Modifiers.modifiers.EtSTBaseModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ReplacedSimbiotic extends EtSTBaseModifier {
    @Override
    public void modifierOnInventoryTick(IToolStackView tool, ModifierEntry modifier, Level level, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack itemStack) {
        if (tool.getDamage()<tool.getCurrentDurability()/9&&level.getGameTime()%20==0&&isCorrectSlot){
            if (holder.getMaxHealth()>holder.getHealth()) {
                var amount = holder.getMaxHealth() * 0.0125f * modifier.getLevel();
                if (holder.getHealth()<holder.getMaxHealth()*0.5f)
                    amount*=2;
                holder.heal(amount);
            }
        }
    }

    @Override
    public float modifierDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        if (context.getEntity().getHealth()>context.getEntity().getMaxHealth()*0.9)
            amount*=0.8f;
        else if (context.getEntity().getHealth()>context.getEntity().getMaxHealth()*0.9)
            amount*=0.9f;
        return amount;
    }
}
