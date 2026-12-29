package com.hoshino.cti.Modifier.Contributors;

import com.hoshino.cti.util.method.GetModifierLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;

public class Subspace extends NoLevelsModifier {
    public Subspace() {
        MinecraftForge.EVENT_BUS.addListener(this::onLivingHurt);
    }

    private void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof Player player && GetModifierLevel.equipHasModifierLevel(player, this.getId())) {
            if (event.getSource().isMagic() || event.getSource().isProjectile()) {
                event.setAmount(event.getAmount() * 0.4f);
            }
        }
    }
}
