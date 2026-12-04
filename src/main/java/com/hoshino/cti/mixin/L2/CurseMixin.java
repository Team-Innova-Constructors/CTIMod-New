package com.hoshino.cti.mixin.L2;

import com.hoshino.cti.util.method.GetModifierLevel;
import dev.xkmc.l2complements.events.MagicEventHandler;
import dev.xkmc.l2complements.init.registrate.LCEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.modifiers.ModifierId;

@Mixin(MagicEventHandler.class)
public class CurseMixin {
    @Unique
    private static final ModifierId CTI_HEAL_HALO = new ModifierId("solidarytinker", "healhalo");

    @Inject(method = "onHeal",at = @At("HEAD"), cancellable = true,remap = false)
    private static void chose(LivingHealEvent event, CallbackInfo ci){
        var entity=event.getEntity();
        if(entity instanceof Player player){
            boolean shouldCancel= GetModifierLevel.equipHasModifierLevel(player, CTI_HEAL_HALO);
            if(shouldCancel){
                ci.cancel();
                return;
            }
        }
        if (event.getEntity().hasEffect(LCEffects.CURSE.get())) {
            event.setAmount(event.getAmount() * 0.45f);
        }
        ci.cancel();
    }
}
