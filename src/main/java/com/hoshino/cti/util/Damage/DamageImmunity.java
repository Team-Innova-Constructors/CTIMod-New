package com.hoshino.cti.util.Damage;

import com.hoshino.cti.util.method.GetModifierLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.ModifierId;

/** 独立于来源、穿透等级和复活规则。只在穿戴或手持时生效。 */
public final class DamageImmunity {
    private static final ModifierId EVENTUALLY = new ModifierId("cti:eventually");
    private static final ModifierId ALL = new ModifierId("cti:all");

    private DamageImmunity() {}

    public static boolean isAbsolute(LivingEntity target) {
        if (!(target instanceof Player player)) return false;
        return GetModifierLevel.equipHasModifierLevel(player, EVENTUALLY)||GetModifierLevel.equipHasModifierLevel(player, ALL);
    }
}
