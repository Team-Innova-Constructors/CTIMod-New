package com.hoshino.cti.Modifier;

import com.c2h6s.etshtinker.init.etshtinkerToolStats;
import com.xiaoyue.tinkers_ingenuity.content.library.tools.TIToolStats;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

public class LaserGunBasicModifier extends Modifier implements ToolStatsModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean shouldDisplay(boolean advanced) {
        return false;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        etshtinkerToolStats.ENERGY_STORE.add(builder,builder.getStat(TIToolStats.ENERGY_STORE));
        etshtinkerToolStats.DAMAGEMULTIPLIER.update(builder,0f);
        etshtinkerToolStats.COOLDOWN.update(builder,builder.getStat(TIToolStats.COOLDOWN));
    }
}
