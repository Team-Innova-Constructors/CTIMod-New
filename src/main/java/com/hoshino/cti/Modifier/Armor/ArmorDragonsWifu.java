package com.hoshino.cti.Modifier.Armor;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.DamageBlockModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.armor.ElytraFlightModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import static com.c2h6s.etshtinker.util.vecCalc.getMold;

public class ArmorDragonsWifu extends NoLevelsModifier implements ElytraFlightModifierHook, DamageBlockModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        // 此前漏注册 DAMAGE_BLOCK，“免疫末影龙龙息伤害”从不生效
        builder.addHook(this, ModifierHooks.ELYTRA_FLIGHT, ModifierHooks.DAMAGE_BLOCK);
    }

    @Override
    public boolean elytraFlightTick(IToolStackView iToolStackView, ModifierEntry modifierEntry, LivingEntity livingEntity, int flightTicks) {
        if (livingEntity instanceof Player player && player.isShiftKeyDown()) {
            double speed = getMold(player.getDeltaMovement());
            double scale = Math.min(60 / speed, 1.2);
            player.setDeltaMovement(player.getLookAngle().scale(scale));
        }
        if (!livingEntity.level.isClientSide) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 3, false, false));
        }
        return false;
    }


    @Override
    public boolean isDamageBlocked(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount) {
        if (source == DamageSource.DRAGON_BREATH) return true;
        // 原版从不使用 DamageSource.DRAGON_BREATH：龙息弹与龙趴伏喷吐都生成带龙息粒子的药水云，
        // 通过瞬间伤害效果以 indirectMagic(药水云, 末影龙) 造成伤害
        return source.getDirectEntity() instanceof AreaEffectCloud cloud && cloud.getParticle().getType() == ParticleTypes.DRAGON_BREATH;
    }
}
