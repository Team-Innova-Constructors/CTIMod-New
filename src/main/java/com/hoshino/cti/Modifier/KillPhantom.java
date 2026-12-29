package com.hoshino.cti.Modifier;

import java.util.List;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class KillPhantom extends NoLevelsModifier implements InventoryTickModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (!world.isClientSide && entity instanceof Player player && isCorrectSlot && entity.tickCount % 10 == 0) {
            List<Phantom> phantoms = entity.level.getEntitiesOfClass(Phantom.class, new AABB(entity.getX() + 30, entity.getY() + 30, entity.getZ() + 30, entity.getX() - 30, entity.getY() - 30, entity.getZ() - 30));
            for (Phantom phantom : phantoms) {
                phantom.die(DamageSource.playerAttack(player));
                phantom.remove(Entity.RemovalReason.KILLED);
            }
        }
    }
}
