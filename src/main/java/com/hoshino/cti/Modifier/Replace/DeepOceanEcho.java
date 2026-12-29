package com.hoshino.cti.Modifier.Replace;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.modifiers.hook.build.VolatileDataModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import com.gjhi.tinkersinnovation.register.TinkersInnovationModifiers;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.register.CtiSlots;
import com.hoshino.cti.util.DynamicColorEnum;
import com.james.tinkerscalibration.Utils;
import com.xiaoyue.tinkers_ingenuity.register.TIModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.*;
import tcintegrations.items.TCIntegrationsModifiers;

import java.util.List;

public class DeepOceanEcho extends Modifier implements
        MeleeDamageModifierHook, ProjectileHitModifierHook, VolatileDataModifierHook, TooltipModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this,
                ModifierHooks.MELEE_DAMAGE,
                ModifierHooks.PROJECTILE_HIT,
                ModifierHooks.VOLATILE_DATA,
                ModifierHooks.TOOLTIP);
    }

    private int SeaLevel(ItemStack tool) {
        return ModifierUtil.getModifierLevel(tool, TIModifiers.SEA_DREAM.getId()) + ModifierUtil.getModifierLevel(tool, TCIntegrationsModifiers.WATER_POWERED_MODIFIER.getId())
                + ModifierUtil.getModifierLevel(tool, TIModifiers.DIVISION.getId()) + ModifierUtil.getModifierLevel(tool, TinkersInnovationModifiers.poseidite_weapon.getId()) + ModifierUtil.getModifierLevel(tool, Utils.hydrophilous.getId());
    }

    private int DeepAndDeepLevel(ItemStack tool) {
        return ModifierUtil.getModifierLevel(tool, CtiModifiers.DEEP_AND_DEEP_STATIC_MODIFIER.getId());
    }

    private float EchoAmount(Player player) {
        return Math.max(player.getMaxHealth() * 0.2f, 1) * Math.max(player.getArmorValue() * 0.3f, 1) * Math.max(player.totalExperience * 0.0001f, 1);
    }

    private float DamageAddAmount(Player player, ItemStack tool, int ModifierLevel) {
        return (this.EchoAmount(player)) * 0.1f * ModifierLevel * ((this.SeaLevel(tool) + 1) * 2F) * (this.DeepAndDeepLevel(tool) + 1);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                float baseDamage, float damage) {
        LivingEntity livingTarget = context.getLivingTarget();
        if (livingTarget == null) return damage;
        LivingEntity attacker = context.getAttacker();
        int level = modifier.getLevel();
        if (attacker instanceof Player player) {
            ItemStack Stack = player.getMainHandItem();
            float TrueDamageBoost = this.DamageAddAmount(player, Stack, level);
            if (livingTarget instanceof Player) {
                return damage * 0f;
            } else return damage + TrueDamageBoost;
        }
        return damage;
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier,
                                         Projectile projectile, EntityHitResult hit, LivingEntity attacker, LivingEntity target) {
        if (attacker == null || target == null || !(projectile instanceof AbstractArrow arrow)) return false;
        int level = modifier.getLevel();
        if (attacker instanceof Player player) {
            ItemStack Stack = player.getMainHandItem();
            float TrueDamageBoost = this.DamageAddAmount(player, Stack, level);
            if (target instanceof Player) {
                arrow.setBaseDamage(0);
            } else arrow.setBaseDamage(arrow.getBaseDamage() + TrueDamageBoost);
        }
        return false;
    }

    @Override
    public void addVolatileData(IToolContext iToolContext, @NotNull ModifierEntry modifierEntry, ModDataNBT modDataNBT) {
        modDataNBT.addSlots(CtiSlots.OCEAN, 5);
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> list, TooltipKey key, TooltipFlag tooltipFlag) {
        if (player != null) {
            ItemStack stack = player.getMainHandItem();
            int level = modifier.getLevel();
            float echoAmount = this.EchoAmount(player);
            int seaLevel = this.SeaLevel(stack);
            int deepLevel = this.DeepAndDeepLevel(stack);
            float perEchoDamage = 0.1f * level * ((seaLevel + 1) * 2F) * (deepLevel + 1);
            float totalDamage = echoAmount * perEchoDamage;
            list.add(DynamicColorEnum.MAGIC_ICE.buildNameComponent("当前回声点数",0,String.valueOf(echoAmount),false));
            list.add(DynamicColorEnum.MAGIC_ICE.buildNameComponent("额外生效的海洋系词条等级",0,String.valueOf(seaLevel),false));
            list.add(DynamicColorEnum.MAGIC_ICE.buildNameComponent("每点回声所增幅的伤害",0,perEchoDamage + "攻击力",false));
            list.add(DynamicColorEnum.MAGIC_ICE.buildNameComponent("实际提升的总伤害",0,totalDamage + "攻击力",false));
        }
    }
}

