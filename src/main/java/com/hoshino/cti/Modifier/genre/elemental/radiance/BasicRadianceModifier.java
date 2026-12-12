package com.hoshino.cti.Modifier.genre.elemental.radiance;

import com.hoshino.cti.api.interfaces.IModifierWithSpecialDesc;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

import java.util.List;

/**
 * 掣光流派的基础词条类：只负责注册流派统计钩子与流派说明，不含任何具体机制。
 * <p>
 * 流派统计的写法与匠魂 {@code ToolStats} 一致，词条在自己的
 * {@link #addToolStats(IToolContext, ModifierEntry, ModifierStatsBuilder)} 里直接写：
 * <pre>
 *   RadianceStats.CAPACITY.add(builder, 30);        // 基础区 +30 掣光值上限
 *   RadianceStats.CAPACITY.percent(builder, 0.1);   // 乘区 +10%
 *   RadianceStats.CAPACITY.multiply(builder, 1.1);  // 独立乘区 ×1.1
 * </pre>
 * 掣光值上限的三区公式：
 * <pre>
 *   最终上限 = (基础上限 + 基础区加成) × (1 + 乘区加成之和) × 独立乘区各加成之积
 * </pre>
 * <p>
 * 正式词条不要直接继承本类，而应继承 {@link AbstractRadianceModifier}；
 * 右键使用、耀斑、过载流程都在 {@link AbstractRadianceModifier} 中。
 */
public class BasicRadianceModifier extends Modifier implements IModifierWithSpecialDesc, ToolStatsModifierHook {
    @Override
    public List<String> getDesc() {
        return List.of("info.cti.radiance");
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    /** 基类不提供任何加成，子类直接在 {@code addToolStats} 里写统计。 */
    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
    }
}
