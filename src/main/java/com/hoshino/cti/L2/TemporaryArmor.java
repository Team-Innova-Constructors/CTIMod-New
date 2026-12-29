package com.hoshino.cti.L2;

import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import dev.xkmc.l2hostility.content.traits.legendary.LegendaryTrait;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class TemporaryArmor extends LegendaryTrait {
    public static String KEY_REDUCTION = "reactive_reduction";
    public TemporaryArmor(ChatFormatting format) {
        super(format);
    }

    @Override
    public void initialize(LivingEntity mob, int level) {
        mob.getPersistentData().putInt(KEY_REDUCTION,100);
    }

    @Override
    public void onHurtByOthers(int level, LivingEntity entity, LivingHurtEvent event) {
        CompoundTag nbt = entity.getPersistentData();
        int remaining = nbt.getInt(KEY_REDUCTION);
        if (remaining <= 0) return;
        int damageLevel = DamageSourceUtil.getDamageLevel(event.getSource());
        float efficiency = DamageReductionUtil.getEfficiency(damageLevel, 4);
        if (efficiency == 0F) return;
        int cost = switch (damageLevel) {
            case 0, 1 -> 1;
            case 2, 3 -> 2;
            case 4 -> 4;
            default -> 8;
        };
        event.setAmount(event.getAmount() * (1F - 0.01F * remaining * efficiency));
        nbt.putInt(KEY_REDUCTION, Math.max(0, remaining - cost));
    }
}
