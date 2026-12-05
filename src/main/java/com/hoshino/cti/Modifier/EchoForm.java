package com.hoshino.cti.Modifier;

import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.content.entityTicker.tickers.EchoFormTicker;
import com.hoshino.cti.library.modifier.CtiModifierHook;
import com.hoshino.cti.library.modifier.hooks.LeftClickModifierHook;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.util.CommonUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

public class EchoForm extends NoLevelsModifier implements LeftClickModifierHook, ToolStatsModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, CtiModifierHook.LEFT_CLICK, ModifierHooks.TOOL_STATS);
    }

    @Override
    public void onLeftClickEmpty(IToolStackView tool, ModifierEntry entry, Player player, Level level, EquipmentSlot equipmentSlot) {
        // 回响回放触发的左键不再生成新的回响，否则会无限自我续期
        if (!level.isClientSide&&!EchoFormTicker.isReplaying()&&player.getAttackStrengthScale(0)>0.8){
            var manager = EntityTickerManager.getInstance(player);
            if (!manager.hasTicker(CtiEntityTickers.ECHO_FORM.get())){
                manager.addTickerSimple(new EntityTickerInstance(CtiEntityTickers.ECHO_FORM.get(),player.attackStrengthTicker, (int) (CommonUtil.getPlayerAttackDelay(player) *0.33f)));
            }
        }
    }


    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ToolStats.ATTACK_SPEED.multiply(builder,0.8f);
        ToolStats.ATTACK_DAMAGE.multiply(builder,0.8f);
    }
}
