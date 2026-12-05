package com.hoshino.cti.Modifier.Contributors;

import com.marth7th.solidarytinker.extend.superclass.BattleModifier;
import com.marth7th.solidarytinker.register.SolidarytinkerEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

public class BloodThirsty extends BattleModifier {
    @Override
    public boolean havenolevel() {
        return true;
    }

    @Override
    public void LivingDamageEvent(LivingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            ItemStack stack = player.getMainHandItem();
            if (ModifierUtil.getModifierLevel(stack, this.getId()) > 0) {
                int ModifierLevel = ModifierUtil.getModifierLevel(stack, this.getId());
                int time = player.getPersistentData().getInt("bloodthirsty");
                if (time < 8) {
                    player.getPersistentData().putInt("bloodthirsty", time + 1);
                } else if (time == 8) {
                    event.setAmount(event.getAmount() * 8 * ModifierLevel);
                    player.getLevel().playSound(null, player.getOnPos(), SoundEvents.ANVIL_HIT, SoundSource.PLAYERS, 1, 1);
                    player.getPersistentData().putInt("bloodthirsty", 0);
                }
            }
        }
    }

    public float DamageBoost(LivingEntity target) {
        return (target.getMaxHealth() - target.getHealth()) * 0.08F;
    }

    @Override
    public float staticdamage(IToolStackView tool, int level, ToolAttackContext context, LivingEntity attacker, LivingEntity livingTarget, float baseDamage, float damage) {
        if (livingTarget != null && attacker instanceof Player player) {
            float amount = DamageBoost(livingTarget);
            // 描述：每次攻击消耗自身当前 8% 的生命值，最多降低至 8 血（此前固定扣 8 点且可扣到 8 以下）
            if (player.getHealth() > 8) {
                player.setHealth(Math.max(8, player.getHealth() * 0.92F));
            }
            return damage + amount;
        }
        return damage;
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.getAttacker() instanceof Player player && player.hasEffect(SolidarytinkerEffects.bloodanger.get()) && context.getLivingTarget() != null) {
            context.getLivingTarget().hurt(DamageSource.playerAttack(player), player.getAbsorptionAmount() + player.getHealth() * 0.08F);
            // 与 arrowhurt 一致按已损失生命的 8% 回复（此前运算优先级错误，几乎每击回满血）
            player.heal((player.getMaxHealth() - player.getHealth()) * 0.08F);
        }
    }

    @Override
    public void arrowhurt(ModifierNBT modifiers, NamespacedNBT persistentData, int level, Projectile projectile, EntityHitResult hit, AbstractArrow arrow, LivingEntity attacker, LivingEntity target) {
        if (attacker instanceof Player player && player.hasEffect(SolidarytinkerEffects.bloodanger.get())) {
            target.hurt(DamageSource.playerAttack(player), player.getAbsorptionAmount() + player.getHealth() * 0.08F);
            player.heal((player.getMaxHealth() - player.getHealth()) * 0.08F);
        }
    }
}
