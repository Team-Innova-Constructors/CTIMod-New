package com.hoshino.cti.Modifier.Contributors;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.modifiers.hook.build.VolatileDataModifierHook;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.*;

public class NetherFire extends Modifier implements
        MeleeDamageModifierHook, ProjectileHitModifierHook, VolatileDataModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.MELEE_DAMAGE, ModifierHooks.PROJECTILE_HIT, ModifierHooks.VOLATILE_DATA);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                float baseDamage, float damage) {
        LivingEntity livingTarget = context.getLivingTarget();
        if (livingTarget == null) return damage;
        LivingEntity attacker = context.getAttacker();
        int level = modifier.getLevel();
        if (livingTarget.getTags().contains("wick")) {
            if (livingTarget.getArmorValue() > attacker.getArmorValue()) {
                return damage + livingTarget.getArmorValue() * (float) livingTarget.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * 2 * level;
            } else
                return damage + livingTarget.getArmorValue() * (float) livingTarget.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * level;
        }
        return damage;
    }

    @Override
    public void addVolatileData(IToolContext iToolContext, @NotNull ModifierEntry modifierEntry, ModDataNBT modDataNBT) {
        modDataNBT.addSlots(SlotType.DEFENSE, 3);
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier,
                                         Projectile projectile, EntityHitResult hit, LivingEntity attacker, LivingEntity target) {
        if (attacker == null || target == null || !(projectile instanceof AbstractArrow arrow)) return false;
        int level = modifier.getLevel();
        if (target != null && target.getTags().contains("wick")) {
            if (target.getArmorValue() > attacker.getArmorValue()) {
                arrow.setBaseDamage(arrow.getBaseDamage() + target.getArmorValue() * (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * 2 * level);
            } else
                arrow.setBaseDamage(arrow.getBaseDamage() + target.getArmorValue() * (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * level);
        }
        return false;
    }
}
