package com.hoshino.cti.util.Damage;

import com.hoshino.cti.content.environmentSystem.EDamageSource;
import com.hoshino.cti.content.environmentSystem.IEnvironmentalSource;
import com.hoshino.cti.content.piercingDamage.IPiercingSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.damagesource.IndirectEntityDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DamageSourceUtil {
    public static final int PIERCING_LEVEL = 6;
    public static final int UNMITIGATED_LEVEL = 7;
    public static final int MAX_DAMAGE_LEVEL = UNMITIGATED_LEVEL;

    /** 先准备伤害等级，保留目标的 hurt 行为，6 级及以上锁定传入伤害并在必要时补偿。 */
    public static boolean hurtWithLevel(Entity target, DamageSource source, float amount) {
        return DamageAttackContext.hurt(target, source, amount);
    }

    public static int clampDamageLevel(long level) {
        return (int) Math.max(0L, Math.min(MAX_DAMAGE_LEVEL, level));
    }

    // 受伤入口只需判断 6 级，避免每次都遍历四种穿透标记。
    private static int getOverrideOrPiercingLevel(DamageSource source) {
        int override = ((DamageLevelAccess) source).cti$getDamageLevelOverride();
        if (override != DamageLevelAccess.NO_OVERRIDE) return override;
        return source instanceof IPiercingSource ? PIERCING_LEVEL : DamageLevelAccess.NO_OVERRIDE;
    }

    /** 仅判断环境类型，显式降级不会移除危害信息。 */
    public static boolean isEnvironmentalDamage(DamageSource source) {
        return source instanceof IEnvironmentalSource;
    }

    public static boolean isPiercingDamage(DamageSource source) {
        return getOverrideOrPiercingLevel(source) >= PIERCING_LEVEL;
    }

    public static boolean isUnmitigatedDamage(DamageSource source) {
        return getOverrideOrPiercingLevel(source) >= UNMITIGATED_LEVEL;
    }

    /** 免死监听器应在消耗次数或设置冷却前检查死亡事件的伤害源。 */
    public static boolean isBypassRespawn(DamageSource source) {
        return isUnmitigatedDamage(source) || ((DamageLevelAccess) source).cti$isBypassRespawn();
    }

    static DamageSource forDeathEvent(DamageSource source, boolean bypassRespawn) {
        DamageLevelAccess access = (DamageLevelAccess) source;
        if (isBypassRespawn(source) == bypassRespawn) return source;
        return (DamageSource) access.cti$copyWithDamageLevel(access.cti$getDamageLevelOverride(), bypassRespawn);
    }

    /**
     * 返回伤害类型等级（0～7），显式覆盖优先，否则取最高标记。7 级穿刺按原值结算，忽略无敌帧和死亡事件免死。
     * 0 普通，1 无视盾牌格挡，2 穿甲，3 穿魔，4 穿附魔和黄心，5 穿无敌，6 穿刺伤害。每级继承前面所有能力。
     * 环境伤害默认 6 级，与环境危害等级 {@link IEnvironmentalSource#getLevel()} 独立。
     */
    public static int getDamageLevel(DamageSource source) {
        int level = getOverrideOrPiercingLevel(source);
        if (level != DamageLevelAccess.NO_OVERRIDE) return level;
        if (source.isBypassInvul()) return 5;
        if (source.isBypassEnchantments()) return 4;
        if (source.isBypassMagic()) return 3;
        if (source.isBypassArmor()) return 2;
        return 0;
    }

    /** 仅初始化刚构造的实例，已有伤害源请使用 copyWithDamageLevel。 */
    private static <T extends DamageSource> T initializeLevel(T source, int level) {
        ((DamageLevelAccess) source).cti$initializeDamageLevel(clampDamageLevel(level));
        return source;
    }

    public static DamageSource newDamageSourceWithLevel(String messageId, int level) {
        return initializeLevel(new DamageSource(messageId), level);
    }

    public static EntityDamageSource newDamageSourceWithLevel(String messageId, @NotNull Entity attacker, int level) {
        return initializeLevel(new EntityDamageSource(messageId, attacker), level);
    }

    public static IndirectEntityDamageSource newDamageSourceWithLevel(String messageId, @NotNull Entity directEntity,
                                                                     @Nullable Entity attacker, int level) {
        return initializeLevel(new IndirectEntityDamageSource(messageId, directEntity, attacker), level);
    }

    /**
     * 返回独立的伤害源副本，必须使用返回值。原实例始终保持不变。
     * 副本保留等级，单次攻击推荐直接调用 hurtWithDamageLevel。
     */
    @org.jetbrains.annotations.Contract("_, _ -> new")
    @SuppressWarnings("unchecked")
    public static <T extends DamageSource> T copyWithDamageLevel(T source, int level) {
        // Object.clone() 保证副本与原对象具有相同的运行时类型。
        return (T) ((DamageLevelAccess) source).cti$copyWithDamageLevel(clampDamageLevel(level));
    }

    /** 恢复按当前原始标记和伤害类型判级。 */
    public static void resetDamageLevel(DamageSource source) {
        ((DamageLevelAccess) source).cti$resetDamageLevelOverride();
    }

    /** 每次攻击使用独立副本，同源的并发或嵌套攻击不会继承本次等级。 */
    public static boolean hurtWithDamageLevel(Entity target, DamageSource source, float amount, int level) {
        if (target instanceof LivingEntity living && DamageImmunity.isAbsolute(living)) return false;
        return target.hurt(copyWithDamageLevel(source, level), amount);
    }

    /** 重新指定直接来源和攻击者，保留当前有效穿透等级。 */
    public static EntityDamageSource sourced(DamageSource source, Entity entity, @Nullable LivingEntity cause) {
        if (source instanceof IEnvironmentalSource hazard) {
            var attributed = new EDamageSource.Attributed(source.msgId, entity, cause, hazard);
            int override = ((DamageLevelAccess) source).cti$getDamageLevelOverride();
            return override == DamageLevelAccess.NO_OVERRIDE ? attributed : initializeLevel(attributed, override);
        }
        var attributed = new IndirectEntityDamageSource(source.msgId, entity, cause);
        int level = getDamageLevel(source);
        return level == 0 && ((DamageLevelAccess) source).cti$getDamageLevelOverride() == DamageLevelAccess.NO_OVERRIDE
                ? attributed : initializeLevel(attributed, level);
    }

    /**
     * 为气态熔岩构造独立的伤害源实例，避免直接修改原版静态单例 DamageSource.LAVA。
     */
    public static DamageSource lavaArmorMagicBypass() {
        return copyWithDamageLevel(DamageSource.LAVA, 3);
    }
}
