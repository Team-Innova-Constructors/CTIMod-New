package com.hoshino.cti.util;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.hoshino.cti.L2.EjianTrait;
import com.hoshino.cti.content.entityTicker.tickers.Ejian;
import com.hoshino.cti.register.CtiHostilityTrait;
import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.registries.ForgeRegistries;

public class StrictDamageProcess {
    public static float getStrictDamageForEntity(LivingEntity living, float damage, DamageSource source){
        if (living instanceof EntityDragonBase) return 0;
        LazyOptional<MobTraitCap> optional = living.getCapability(MobTraitCap.CAPABILITY);
        if (optional.isPresent()){
            if (optional.resolve().isEmpty()) return damage;
            var mobTrait = optional.resolve().get();
            if (mobTrait.hasTrait(CtiHostilityTrait.EXTREME_DAMAGE_REDUCE.get())) damage*=0.2f;
            var attacker=source.getEntity();
            if(attacker==null)return damage;
            if(attacker instanceof Player player&&Ejian.hasEjian(player)){
                damage*=0.05f;
            }
        }
        return damage;
    }
}
