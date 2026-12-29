package com.hoshino.cti.Modifier.Contributors;

import com.hoshino.cti.Cti;
import com.hoshino.cti.register.CtiEffects;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierRemovalHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class SupplementaryFormula extends Modifier implements ModifierRemovalHook, InventoryTickModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.REMOVE, ModifierHooks.INVENTORY_TICK);
    }

    public SupplementaryFormula() {
    }

    private static final ResourceLocation supplementary_formula_time = Cti.getResource("supplementary_formula_time");

    @Override
    public @Nullable Component onRemoved(IToolStackView iToolStackView, Modifier modifier) {
        iToolStackView.getPersistentData().remove(supplementary_formula_time);
        return null;
    }

    @Override
    public void onInventoryTick(IToolStackView iToolStackView, ModifierEntry modifierEntry, Level level, LivingEntity entity, int index, boolean b, boolean b1, ItemStack itemStack) {
        if (level.isClientSide || !b1) return;
        if (entity instanceof ServerPlayer player) {
            ModDataNBT data = iToolStackView.getPersistentData();
            int cd = data.getInt(supplementary_formula_time);
            if (cd > 0) {
                if (player.tickCount % 20 == 0) {
                    data.putInt(supplementary_formula_time, cd - 1);
                }
                return;
            }
            int i = 0;
            for (ItemStack stack : player.getInventory().armor) {
                if (stack.getItem() instanceof ModifiableArmorItem) {
                    ToolStack tool = ToolStack.from(stack);
                    ModDataNBT a = tool.getPersistentData();
                    int c = tool.getModifierLevel(this);
                    if (c > 0) {
                        i += c;
                        a.putInt(supplementary_formula_time, 37);
                    }
                }
            }
            if (i > 0) {
                if (i > 8) i = 8;
                player.addEffect(new MobEffectInstance(CtiEffects.solid_armor.get(), 200, i));
            }
        }
    }
}
