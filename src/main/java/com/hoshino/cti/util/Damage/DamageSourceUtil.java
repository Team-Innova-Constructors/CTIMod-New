package com.hoshino.cti.util.Damage;

import com.hoshino.cti.content.environmentSystem.EDamageSource;
import com.hoshino.cti.content.environmentSystem.IEnvironmentalSource;
import com.hoshino.cti.content.piercingDamage.IPiercingSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.damagesource.IndirectEntityDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public class DamageSourceUtil {
    public static final int PIERCING_LEVEL = 6;

    // 受伤入口只需判断 6 级，避免每次都遍历四种穿透标记。
    private static int getOverrideOrPiercingLevel(DamageSource source) {
        int override = ((DamageLevelAccess) source).cti$getDamageLevelOverride();
        if (override != 0) return override;
        return source instanceof IPiercingSource ? PIERCING_LEVEL : 0;
    }

    /** 仅判断环境类型，显式降级不会移除危害信息。 */
    public static boolean isEnvironmentalDamage(DamageSource source) {
        return source instanceof IEnvironmentalSource;
    }

    public static boolean isPiercingDamage(DamageSource source) {
        return getOverrideOrPiercingLevel(source) >= PIERCING_LEVEL;
    }

    /**
     * 返回伤害类型等级（1～6），显式覆盖优先，否则取最高标记。
     * 1 普通，2 穿甲，3 穿魔，4 穿附魔和黄心，5 穿无敌，6 穿刺伤害。每级继承前面所有能力。
     * 环境伤害默认 6 级，与环境危害等级 {@link IEnvironmentalSource#getLevel()} 独立。
     */
    public static int getDamageLevel(DamageSource source) {
        int level = getOverrideOrPiercingLevel(source);
        if (level != 0) return level;
        if (source.isBypassInvul()) return 5;
        if (source.isBypassEnchantments()) return 4;
        if (source.isBypassMagic()) return 3;
        if (source.isBypassArmor()) return 2;
        return 1;
    }

    /**
     * 返回独立的伤害源副本，必须使用返回值。原实例始终保持不变。
     * 副本保留等级，单次攻击推荐直接调用 hurtWithDamageLevel。
     */
    @org.jetbrains.annotations.Contract("_, _ -> new")
    @SuppressWarnings("unchecked")
    public static <T extends DamageSource> T setDamageLevel(T source, int level) {
        if (level < 1 || level > PIERCING_LEVEL) {
            throw new IllegalArgumentException("Damage level must be 1..6: " + level);
        }
        // Object.clone() 保证副本与原对象具有相同的运行时类型。
        return (T) ((DamageLevelAccess) source).cti$copyWithDamageLevel(level);
    }

    /** 恢复按当前原始标记和伤害类型判级。 */
    public static void resetDamageLevel(DamageSource source) {
        ((DamageLevelAccess) source).cti$resetDamageLevelOverride();
    }

    /** 每次攻击使用独立副本，同源的并发或嵌套攻击不会继承本次等级。 */
    public static boolean hurtWithDamageLevel(Entity target, DamageSource source, float amount, int level) {
        return target.hurt(setDamageLevel(source, level), amount);
    }

    /** 重新指定直接来源和攻击者，保留当前有效穿透等级。 */
    public static EntityDamageSource sourced(DamageSource source, Entity entity, @Nullable LivingEntity cause) {
        if (source instanceof IEnvironmentalSource hazard) {
            var attributed = new EDamageSource.Attributed(source.msgId, entity, cause, hazard);
            int override = ((DamageLevelAccess) source).cti$getDamageLevelOverride();
            return override == 0 ? attributed : setDamageLevel(attributed, override);
        }
        var attributed = new IndirectEntityDamageSource(source.msgId, entity, cause);
        int level = getDamageLevel(source);
        return level == 1 ? attributed : setDamageLevel(attributed, level);
    }

    /**
     * 为气态熔岩构造独立的伤害源实例，避免直接修改原版静态单例 DamageSource.LAVA。
     */
    public static DamageSource lavaArmorMagicBypass() {
        return setDamageLevel(DamageSource.LAVA, 3);
    }
}
