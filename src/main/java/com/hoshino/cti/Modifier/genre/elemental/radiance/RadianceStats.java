package com.hoshino.cti.Modifier.genre.elemental.radiance;

import com.hoshino.cti.Cti;
import slimeknights.tconstruct.library.tools.stat.FloatToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStatId;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/**
 * 掣光流派统计入口，写法与匠魂的 {@code ToolStats.XXX} 一致。
 * <p>
 * 词条在自己的 {@code addToolStats} 里直接写：
 * <pre>
 *   RadianceStats.CAPACITY.add(builder, 30);        // 基础区 +30 掣光值上限
 *   RadianceStats.CAPACITY.percent(builder, 0.1);   // 乘区 +10%
 *   RadianceStats.CAPACITY.multiply(builder, 1.1);  // 独立乘区 ×1.1
 *   RadianceStats.FLARE_COOLDOWN.multiply(builder, 0.9f); // 耀斑冷却 -10%
 * </pre>
 */
public final class RadianceStats {
    private RadianceStats() {
    }

    /** 没有任何词条加成时的掣光值上限（也是 {@link #CAPACITY} 的默认值）。 */
    public static final float DEFAULT_CAPACITY = 50f;

    /** 掣光值上限。 */
    public static final FloatToolStat CAPACITY = ToolStats.register(new FloatToolStat(
            new ToolStatId(Cti.MOD_ID, "radiance_capacity"), 0xFFFFFF, DEFAULT_CAPACITY, 0, Short.MAX_VALUE));

    /** 掣光获取效率**/
    public static final FloatToolStat GAIN = ToolStats.register(new FloatToolStat(
            new ToolStatId(Cti.MOD_ID, "radiance_gain"), 0xFFFFFF, 0f, Short.MIN_VALUE, Float.MAX_VALUE));

    /** 耀斑伤害*/
    public static final FloatToolStat FLARE_DAMAGE = ToolStats.register(new FloatToolStat(
            new ToolStatId(Cti.MOD_ID, "radiance_flare_damage"), 0xFFFFFF, 0f, Short.MIN_VALUE, Float.MAX_VALUE));

    /**
     * 耀斑冷却剩余倍率：1 = 不缩减，0.9 = -10%。
     * <p>
     * 词条用 {@code multiply(builder, 0.9f)} 写入，多个词条连乘：两个 -10% = ×0.81（-19%）。
     * 默认值为 1（所以 {@code multiply} 才是纯倍率），最终冷却在
     * {@code AbstractRadianceModifier#getFlareCooldownTicks} 里兜底最低 1 tick。
     */
    public static final FloatToolStat FLARE_COOLDOWN = ToolStats.register(new FloatToolStat(
            new ToolStatId(Cti.MOD_ID, "radiance_flare_cooldown"), 0xFFFFFF, 1f, 0f, Float.MAX_VALUE));
}
