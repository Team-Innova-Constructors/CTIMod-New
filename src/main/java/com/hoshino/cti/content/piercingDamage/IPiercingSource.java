package com.hoshino.cti.content.piercingDamage;

import net.minecraft.world.entity.LivingEntity;

public interface IPiercingSource {
    default float adjustPiercingAmount(LivingEntity target, float amount) {
        return amount;
    }
}
