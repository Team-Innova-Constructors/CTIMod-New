package com.hoshino.cti.Modifier.Armor;

import com.hoshino.cti.util.EntityUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.modifiers.modules.armor.EffectImmunityModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.text.DecimalFormat;
import java.util.List;

public class AntiStunGoggles extends NoLevelsModifier implements InventoryTickModifierHook {

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK);
        hookBuilder.addModule(new EffectImmunityModule(MobEffects.CONFUSION));
        hookBuilder.addModule(new EffectImmunityModule(MobEffects.BLINDNESS));
    }

    @Override
    public void onInventoryTick(IToolStackView iToolStackView, ModifierEntry modifierEntry, Level level, LivingEntity livingEntity, int i, boolean b, boolean b1, ItemStack itemStack) {
        if (level.isClientSide || !b1) return;
        if (livingEntity.hasEffect(MobEffects.CONFUSION)) {
            livingEntity.removeEffect(MobEffects.CONFUSION);
        }
        if (livingEntity.hasEffect(MobEffects.BLINDNESS)) {
            livingEntity.removeEffect(MobEffects.BLINDNESS);
        }
    }
}
