package com.hoshino.cti.L2;

import com.hoshino.cti.register.CtiHostilityTrait;
import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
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
        if (target instanceof Mob mob) {
            LazyOptional<MobTraitCap> optional = mob.getCapability(MobTraitCap.CAPABILITY);
            if (optional.resolve().isPresent()) {
                MobTraitCap cap = optional.resolve().get();
                var level = cap.getTraitLevel(CtiHostilityTrait.HARD_SKIN.get());
                if (level <= 0) return;
                int defense = level >= 4 ? 4 : 3;
                float efficiency = DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(source), defense);
                if (efficiency == 0F) return;
                int armor = target.getArmorValue();
                float base = Math.min(target.getMaxHealth() * 0.05F, armor) + armor * 0.5F * level;
                float blockAmount = Math.min(500F, base * efficiency);
                // 格挡后至少保留 1 点伤害，让后续伤害事件继续处理。
                event.setAmount(Math.max(1.0F, event.getAmount() - blockAmount));
            }
        }
    }
}
