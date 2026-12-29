package com.hoshino.cti.Modifier.Replace;

import dev.xkmc.l2hostility.content.logic.DifficultyLevel;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Arrogance extends Modifier implements MeleeDamageModifierHook, TooltipModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.MELEE_DAMAGE, ModifierHooks.TOOLTIP);
    }

    public int getPriority() {
        return 100;
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                float baseDamage, float damage) {
        LivingEntity livingTarget = context.getLivingTarget();
        if (livingTarget == null) return damage;
        LivingEntity attacker = context.getAttacker();
        if (attacker instanceof Player player && livingTarget instanceof Mob mob) {
            float var10001 = DifficultyLevel.ofAny(player);
            float var10002 = DifficultyLevel.ofAny(mob);
            if (var10002 > var10001) {
                return damage + baseDamage * Math.min((var10002 - var10001) / 50, 10);
            }
        }
        // AboutAttack#getMeleeDamage 直接以返回值作为新伤害，不满足条件时须原样返回 damage，
        // 返回 baseDamage 会清零排在前面的所有 MELEE_DAMAGE 加成
        return damage;
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> list, TooltipKey key, TooltipFlag tooltipFlag) {
        if (player != null) {
            float var10001 = DifficultyLevel.ofAny(player);
            list.add(Component.literal("当前玩家等级：" + var10001).withStyle(ChatFormatting.GRAY));
        }
    }
}
