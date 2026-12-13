package com.hoshino.cti.L2;

import com.hoshino.cti.register.CtiHostilityTrait;
import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import dev.xkmc.l2hostility.content.traits.base.MobTrait;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;

public class HardSkin extends MobTrait {
    public HardSkin() {
        super(() -> 0x5149a2);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, this::LivingDamageEvent);
    }

    private void LivingDamageEvent(LivingHurtEvent event) {
        var source = event.getSource();
        var target = event.getEntity();
        if(source.isBypassInvul())return;
        if (target instanceof Mob mob) {
            LazyOptional<MobTraitCap> optional = mob.getCapability(MobTraitCap.CAPABILITY);
            if (optional.resolve().isPresent()) {
                MobTraitCap cap = optional.resolve().get();
                var level = cap.getTraitLevel(CtiHostilityTrait.HARD_SKIN.get());
                var blockAmount = Math.min(target.getMaxHealth() * 0.05f,target.getArmorValue()) + target.getArmorValue() * 0.5f * level;
                if(level==0)return;
                if (source.isBypassArmor()) {
                    blockAmount /= 4;
                }
                if(blockAmount>500){
                    blockAmount=500;
                }
                event.setAmount(Math.max(0,event.getAmount() - blockAmount));
            }
        }
    }
}
