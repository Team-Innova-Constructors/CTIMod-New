package com.hoshino.cti.Modifier.Contributors;

import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.util.method.GetModifierLevel;
import com.marth7th.solidarytinker.extend.superclass.ArmorModifier;
import com.marth7th.solidarytinker.register.TinkerCuriosModifier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ArcaneProtect extends ArmorModifier {
    @Override
    public boolean havenolevel() {
        return true;
    }

    public static void setfakeInvurabletime(int time, Player player) {
        player.getPersistentData().putInt("fakeInvurabletime", time);
    }

    public static int getfakeInvurabletime(Player player) {
        CompoundTag raw = ((EntityAccessor) player).cti$getRawPersistentData();
        return raw != null ? raw.getInt("fakeInvurabletime") : 60;
    }

    public ArcaneProtect() {
        MinecraftForge.EVENT_BUS.addListener(this::LivingMagicDamage);
    }

    private void LivingMagicDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof Player player && !player.level.isClientSide && GetModifierLevel.equipHasModifierLevel(player, this.getId())) {
            if (event.getSource().isMagic()) {
                event.setAmount(1);
            }
            if (GetModifierLevel.getTotalArmorModifierlevel(player, this.getId()) <= 0) return;
            if (getfakeInvurabletime(player) >= 60) {
                setfakeInvurabletime(0, player);
                EntityTickerManager.getInstance(player).addTickerSimple(
                        new EntityTickerInstance(CtiEntityTickers.INVULNERABLE.get(), 1, 60)
                );
            }
        }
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
