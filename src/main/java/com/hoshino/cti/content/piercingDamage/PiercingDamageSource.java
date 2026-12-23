package com.hoshino.cti.content.piercingDamage;

import net.minecraft.world.damagesource.DamageSource;

public class PiercingDamageSource extends DamageSource implements IPiercingSource {
    public PiercingDamageSource(String messageId) {
        super(messageId);
    }

    public static PiercingDamageSource selfDamage() {
        return new PiercingDamageSource("cti.self_damage");
    }
}
