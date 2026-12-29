package com.hoshino.cti.Modifier;

import cofh.thermal.innovation.item.FluidReservoirItem;
import com.hoshino.cti.Modifier.Base.OxygenConsumeModifier;
import com.hoshino.cti.mixin.ThermalMixin.FluidReservoirItemMixin;
import com.hoshino.cti.register.CtiToolStats;
import com.hoshino.cti.util.method.FluidContainerHelper;
import com.hoshino.cti.util.method.GetModifierLevel;
import earth.terrarium.ad_astra.common.util.ModUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.capability.IFluidHandler;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.build.ModifierTraitModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.tools.data.ModifierIds;

public class OxygeliumBudHelmet extends Modifier implements
        OxygenConsumeModifier, ToolStatsModifierHook, InventoryTickModifierHook, ModifyDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.TOOL_STATS, ModifierHooks.INVENTORY_TICK, ModifierHooks.MODIFY_HURT);
        builder.addModule(new ModifierTraitModule(ModifierIds.tank, 1, true));
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        CtiToolStats.FROZEN_RESISTANCE.add(builder, 1);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide || !isCorrectSlot || !(entity instanceof Player player)) return;
        if (player.tickCount % 10 != 0) return;
        var fluidContainerStack = FluidContainerHelper.findFluidContainerCurio(player);
        if (fluidContainerStack == null) {
            var tank = ToolTankHelper.TANK_HELPER.getFluid(tool);
            int amount = tank.getAmount();
            if (tank.getFluid() == Fluids.WATER && amount > 1 && player.getAirSupply() < player.getMaxAirSupply()) {
                tank.setAmount(tank.getAmount() - 1);
                ToolTankHelper.TANK_HELPER.setFluid(tool, tank);
                player.setAirSupply(player.getMaxAirSupply());
            }
        } else if (tankHasOxygen(player, modifier)&& player.getAirSupply() < player.getMaxAirSupply()) {
            consumeTankOxygen(player, modifier);
            player.setAirSupply(player.getMaxAirSupply());
        }
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context,
                                   EquipmentSlot slot, DamageSource source, float amount, boolean isDirectDamage) {
        if (!(context.getEntity() instanceof Player player) || source.getEntity() == null
                || !GetModifierLevel.isFirstModifierSlot(context, slot, this)) return amount;
        return ModUtils.isPlanet(player.level) ? amount * 0.72F : amount;
    }

    @Override
    public boolean hasOxygen(IToolStackView tool, ModifierEntry modifier) {
        var tank = ToolTankHelper.TANK_HELPER.getFluid(tool);
        int amount = tank.getAmount();
        return tank.getFluid() == Fluids.WATER && amount > 1;
    }

    @Override
    public boolean tankHasOxygen(LivingEntity living, ModifierEntry modifier) {
        if (living instanceof Player player) {
            var fluidContainerStack = FluidContainerHelper.findFluidContainerCurio(player);
            if (fluidContainerStack == null) return false;
            if (fluidContainerStack.getItem() instanceof FluidReservoirItem fluidReservoirItem) {
                return fluidReservoirItem.getFluid(fluidContainerStack).getFluid() == Fluids.WATER && fluidReservoirItem.getCapacity(fluidContainerStack) > 1;
            }
        }
        return false;
    }

    @Override
    public void consumeOxygen(IToolStackView tool, ModifierEntry modifier) {
        var tank = ToolTankHelper.TANK_HELPER.getFluid(tool);
        int amount = tank.getAmount();
        if (tank.getFluid() == Fluids.WATER && amount > 1) {
            tank.setAmount(tank.getAmount() - 1);
            ToolTankHelper.TANK_HELPER.setFluid(tool, tank);
        }
    }

    @Override
    public void consumeTankOxygen(LivingEntity living, ModifierEntry modifier) {
        if (living instanceof Player player) {
            var fluidContainerStack = FluidContainerHelper.findFluidContainerCurio(player);
            if (fluidContainerStack == null) return;
            if (fluidContainerStack.getItem() instanceof FluidReservoirItem fluidReservoirItem) {
                FluidReservoirItemMixin container=(FluidReservoirItemMixin)fluidReservoirItem;
                container.useDrainInternal(fluidContainerStack,1, IFluidHandler.FluidAction.EXECUTE);
                if (player.getHealth()<player.getMaxHealth())
                    player.heal(player.getMaxHealth() * 0.01f);
            }
        }
    }
}
