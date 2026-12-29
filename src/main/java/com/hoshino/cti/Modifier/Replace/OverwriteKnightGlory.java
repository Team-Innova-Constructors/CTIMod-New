package com.hoshino.cti.Modifier.Replace;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

public class OverwriteKnightGlory extends Modifier implements
        MeleeHitModifierHook, MeleeDamageModifierHook, ProjectileHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.MELEE_DAMAGE, ModifierHooks.PROJECTILE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.getLivingTarget() != null && context.getAttacker() instanceof Player player) {
            player.setAbsorptionAmount(Mth.clamp(player.getAbsorptionAmount() + player.getMaxHealth() * 0.1F, 0, player.getMaxHealth() * (0.3F * modifier.getLevel())));
        }
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                float baseDamage, float damage) {
        LivingEntity livingTarget = context.getLivingTarget();
        if (livingTarget == null) return damage;
        LivingEntity attacker = context.getAttacker();
        int level = modifier.getLevel();
        if (attacker.getAbsorptionAmount() != 0) {
            return damage + Math.min(attacker.getAbsorptionAmount() * 1F * level, attacker.getMaxHealth() * 0.3F * level);
        }
        return damage;
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier,
                                         Projectile projectile, EntityHitResult hit, LivingEntity attacker, LivingEntity target) {
        if (attacker == null || target == null || !(projectile instanceof AbstractArrow arrow)) return false;
        int level = modifier.getLevel();
        if (attacker instanceof Player player && target != null) {
            player.setAbsorptionAmount(Mth.clamp(player.getAbsorptionAmount() + player.getMaxHealth() * 0.1F, 0, player.getMaxHealth() * (0.3F * level)));
            arrow.setBaseDamage(arrow.getBaseDamage() + Math.min(attacker.getAbsorptionAmount() * 0.5F * level, attacker.getMaxHealth() * 0.15F * level));
        }
        return false;
    }
}
