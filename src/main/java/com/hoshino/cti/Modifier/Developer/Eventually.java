package com.hoshino.cti.Modifier.Developer;

import com.hoshino.cti.Modifier.StarDragonHit;
import com.hoshino.cti.eventually.DeletionPacket;
import com.hoshino.cti.register.CtiToolStats;
import com.hoshino.cti.util.method.GetModifierLevel;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

public class Eventually extends Modifier implements MeleeDamageModifierHook, MeleeHitModifierHook, InventoryTickModifierHook, ToolStatsModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE, ModifierHooks.MELEE_HIT, ModifierHooks.INVENTORY_TICK, ModifierHooks.TOOL_STATS);
    }

    @Override
    public int getPriority() {
        return 600;
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var target = context.getLivingTarget();
        var player = context.getPlayerAttacker();
        if (target != null && player != null && !player.level.isClientSide) {
            if (target instanceof Player) {
                return;
            }
            erase(target, player, true);
        }
    }

    @Override
    public float getMeleeDamage(IToolStackView iToolStackView, ModifierEntry modifierEntry, ToolAttackContext toolAttackContext, float v, float v1) {
        if (toolAttackContext.getLivingTarget() instanceof Player) return v1;
        return Float.MAX_VALUE / 1000;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        CtiToolStats.ELECTRIC_RESISTANCE.add(builder, 14.5F);
        CtiToolStats.FROZEN_RESISTANCE.add(builder, 14.5F);
        CtiToolStats.PRESSURE_RESISTANCE.add(builder, 14.5F);
        CtiToolStats.SCORCH_RESISTANCE.add(builder, 14.5F);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide || !isCorrectSlot || !(entity instanceof Player player)
                || !GetModifierLevel.equipHasModifierLevel(player, getId())) return;
        double x = player.getX(), y = player.getY(), z = player.getZ();
        AABB area = new AABB(x - 10, y - 10, z - 10, x + 10, y + 10, z + 10);
        for (Mob target : world.getEntitiesOfClass(Mob.class, area)) {
            if (!target.getType().getCategory().isFriendly() && target.tickCount > 20) {
                erase(target, player, false);
            }
        }
    }

    private static void erase(LivingEntity target, Player player, boolean strike) {
        if (target instanceof TargetDummyEntity) return;
        DeletionPacket.send(target, strike);
        if (!strike && target instanceof Slime slime) slime.setSize(1, false);
        StarDragonHit.runSpecialKill(target, player, true);
    }
}
