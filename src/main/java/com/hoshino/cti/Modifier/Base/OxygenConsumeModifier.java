package com.hoshino.cti.Modifier.Base;

import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public interface OxygenConsumeModifier {
    boolean hasOxygen(IToolStackView tool, ModifierEntry modifier);
    boolean tankHasOxygen(LivingEntity living, ModifierEntry modifier);
    void consumeOxygen(IToolStackView tool, ModifierEntry modifier);
    void consumeTankOxygen(LivingEntity living, ModifierEntry modifier);
}
