package com.hoshino.cti.util.Damage;

import com.hoshino.cti.util.method.GetModifierLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

/** 独立于来源、穿透等级和复活规则。只在穿戴或手持时生效。 */
public final class DamageImmunity {
    private static final Set<String> ABSOLUTE = Set.of("cti:eventually", "cti:all");

    private DamageImmunity() {}

    public static boolean isAbsolute(LivingEntity target) {
        return target instanceof Player player && GetModifierLevel.equipHasAnyModifier(player, ABSOLUTE);
    }
}
