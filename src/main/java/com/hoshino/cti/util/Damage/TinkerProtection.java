package com.hoshino.cti.util.Damage;

import slimeknights.tconstruct.library.modifiers.ModifierId;

public final class TinkerProtection {
    private TinkerProtection() {}

    public static int defenseLevel(ModifierId id) {
        return switch (id.toString()) {
            case "tconstruct:blast_protection", "tconstruct:melee_protection", "tconstruct:projectile_protection" -> 2;
            case "tconstruct:magic_protection", "tconstruct:fire_protection" -> 3;
            case "tconstruct:protection" -> 5;
            default -> 0;
        };
    }
}
