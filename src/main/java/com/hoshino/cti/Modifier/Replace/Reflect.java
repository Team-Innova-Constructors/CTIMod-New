package com.hoshino.cti.Modifier.Replace;

import com.hoshino.cti.util.method.GetModifierLevel;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.modifiers.Modifier;

public class Reflect extends Modifier {
    public Reflect() {
        MinecraftForge.EVENT_BUS.addListener(this::onLivingHurt);
    }

    private void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity enemy) || !(event.getEntity() instanceof Player player)) return;
        if (GetModifierLevel.equipHasModifierLevel(player, this.getId()) && event.getSource() instanceof EntityDamageSource source && !source.isThorns()) {
            int level = GetModifierLevel.getTotalArmorModifierlevel(player, this.getId()) + GetModifierLevel.getEachHandsTotalModifierLevel(player, this.getId());
            enemy.invulnerableTime=0;
            enemy.hurt(new EntityDamageSource("goddamncrash", player).setThorns().setMagic(), event.getAmount() * 0.25f * level);
        }
    }
}
