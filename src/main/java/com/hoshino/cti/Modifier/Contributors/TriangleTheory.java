package com.hoshino.cti.Modifier.Contributors;

import com.hoshino.cti.Cti;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierRemovalHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class TriangleTheory extends NoLevelsModifier implements ModifierRemovalHook, InventoryTickModifierHook, ModifyDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.REMOVE, ModifierHooks.INVENTORY_TICK, ModifierHooks.MODIFY_HURT);
    }

    private static final ResourceLocation triangle_theory_time = Cti.getResource("triangle_theory_time");

    @Override
    public @Nullable Component onRemoved(IToolStackView iToolStackView, Modifier modifier) {
        iToolStackView.getPersistentData().remove(triangle_theory_time);
        return null;
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context,
                                   EquipmentSlot slot, DamageSource source, float amount, boolean isDirectDamage) {
        if (!(context.getEntity() instanceof ServerPlayer) || source.getEntity() == null
                || slot.getType() != EquipmentSlot.Type.ARMOR || !(tool.getItem() instanceof ModifiableArmorItem)) {
            return amount;
        }
        ModDataNBT data = tool.getPersistentData();
        int hits = data.getInt(triangle_theory_time);
        data.putInt(triangle_theory_time, hits < 2 ? hits + 1 : 0);
        return hits < 2 ? 0F : amount;
    }

    @Override
    public void onInventoryTick(IToolStackView iToolStackView, ModifierEntry modifierEntry, Level level, LivingEntity entity, int index, boolean b, boolean b1, ItemStack itemStack) {
        if (!b1 || !(entity instanceof ServerPlayer player)) {
            return;
        }
        ModDataNBT data = iToolStackView.getPersistentData();
        if (data.getInt(triangle_theory_time) <= 0) {
            return;
        }
        int i = 0;
        for (ItemStack stack : player.getInventory().armor) {
            if (stack.getItem() instanceof ModifiableArmorItem) {
                ToolStack tool = ToolStack.from(stack);
                int c = tool.getModifierLevel(this);
                if (c > 0) {
                    i += tool.getPersistentData().getInt(triangle_theory_time);
                }
            }
        }
        if (i >= 3) {
            data.putInt(triangle_theory_time, 0);
        }
    }
}
