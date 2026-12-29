package com.hoshino.cti.Modifier.Contributors;

import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.util.method.GetModifierLevel;
import com.marth7th.solidarytinker.register.TinkerCuriosModifier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ArcaneProtect extends NoLevelsModifier implements InventoryTickModifierHook, ModifyDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.INVENTORY_TICK, ModifierHooks.MODIFY_DAMAGE);
    }

    public static void setfakeInvurabletime(int time, Player player) {
        player.getPersistentData().putInt("fakeInvurabletime", time);
    }

    public static int getfakeInvurabletime(Player player) {
        CompoundTag raw = ((EntityAccessor) player).cti$getRawPersistentData();
        return raw != null ? raw.getInt("fakeInvurabletime") : 60;
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context,
                                   EquipmentSlot slot, DamageSource source, float amount, boolean isDirectDamage) {
        if (!(context.getEntity() instanceof Player player) || player.level.isClientSide) return amount;
        if (slot.getType() == EquipmentSlot.Type.ARMOR && getfakeInvurabletime(player) >= 60) {
            setfakeInvurabletime(0, player);
            EntityTickerManager.getInstance(player).addTickerSimple(
                    new EntityTickerInstance(CtiEntityTickers.INVULNERABLE.get(), 1, 60));
        }
        return source.isMagic() && GetModifierLevel.isFirstModifierSlot(context, slot, this) ? 1F : amount;
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (!world.isClientSide && isCorrectSlot && entity instanceof Player player) {
            int cd = getfakeInvurabletime(player);
            if (cd < 60) {
                int next = cd + 1;
                setfakeInvurabletime(next, player);
                if (next == 60 && player.isInvulnerable() && !player.isCreative() && !player.isSpectator()
                        && !GetModifierLevel.curioHasModifierLevel(player, TinkerCuriosModifier.NATIVED_STATIC_MODIFIER.getId())) {
                    player.setInvulnerable(false);
                }
            }
        }
    }
}
