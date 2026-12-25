package com.hoshino.cti.content.piercingDamage;

import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.hoshino.cti.util.Damage.DamageImmunity;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.hoshino.cti.util.Damage.StrictDamageHooks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeHooks;

public final class PiercingDamageHooks {
    private PiercingDamageHooks() {}

    /** Mixin 和直接入口均已完成伤害准备，后续只发布攻击与结算事件。 */
    public static boolean onPiercingAttack(LivingEntity target, DamageSource source, float amount) {
        return onPiercingAttack(target, source, amount, false);
    }

    private static boolean onPiercingAttack(LivingEntity target, DamageSource source, float amount, boolean bypassRespawn) {
        if (target instanceof Player player) {
            ForgeHooks.onPlayerAttack(player, source, amount);
        }
        return StrictDamageHooks.hurtPrepared(target, source, amount, bypassRespawn);
    }

    public static boolean hurt(LivingEntity target, DamageSource source, float amount) {
        return hurt(target, source, amount, false);
    }

    public static boolean hurt(LivingEntity target, DamageSource source, float amount, boolean bypassRespawn) {
        if (!DamageSourceUtil.isPiercingDamage(source)) {
            if (!bypassRespawn) return target.hurt(source, amount);
            source = DamageSourceUtil.copyWithDamageLevel(source, DamageSourceUtil.PIERCING_LEVEL);
        }
        if (DamageImmunity.isAbsolute(target)) return false;
        return onPiercingAttack(target, DamageSourcePrepareEvent.prepare(target, source, amount), amount, bypassRespawn);
    }
}
