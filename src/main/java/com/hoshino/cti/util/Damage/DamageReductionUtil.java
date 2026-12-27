package com.hoshino.cti.util.Damage;

public final class DamageReductionUtil {
    private DamageReductionUtil() {}

    /** 词条先将基础免伤乘以此系数，再应用自身的免伤上限。 */
    public static float getEfficiency(int damageLevel, int defenseLevel) {
        if (damageLevel >= DamageSourceUtil.PIERCING_LEVEL) return 0F;
        if (defenseLevel > damageLevel) return 1F;
        if (defenseLevel == damageLevel) return 0.5F;
        return damageLevel - defenseLevel == 1 ? 0.25F : 0F;
    }
}
