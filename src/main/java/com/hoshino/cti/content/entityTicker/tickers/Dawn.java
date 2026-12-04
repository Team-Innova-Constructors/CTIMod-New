package com.hoshino.cti.content.entityTicker.tickers;

import com.hoshino.cti.content.entityTicker.EntityTicker;
import com.hoshino.cti.util.HealthSync;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

public class Dawn extends EntityTicker {
    public Dawn() {
        super(MobEffectCategory.BENEFICIAL);
    }

    @Override
    public boolean tick(int duration, int level, Entity entity) {
        // 治疗只在服务端结算，客户端血量由 PHealthSyncS2C 同步，避免两端各算一次导致血条抖动
        if(entity.level.isClientSide)return true;
        if(entity.tickCount%5==0){
            if(!(entity instanceof LivingEntity living))return true;
            if(living.isDeadOrDying())return true;
            if(!living.isAlive())return true;
            if(living instanceof Player player){
                var healAmount=player.getMaxHealth() * 0.066f;
                ForgeEventFactory.onLivingHeal(player, healAmount);
                float health=Math.min(player.getMaxHealth(),player.getHealth()+healAmount);
                if(player instanceof ServerPlayer serverPlayer){
                    // 与 EjianTrait 相同：服务端写入权威血量后立即发包让客户端同步 setHealth
                    HealthSync.setHealth(serverPlayer, health);
                }else {
                    player.setHealth(health);
                }
                return true;
            } else {
                var healAmount=living.getMaxHealth() * 0.08f;
                ForgeEventFactory.onLivingHeal(living, healAmount);
                living.setHealth(Math.min(living.getMaxHealth(),living.getHealth()+healAmount));
            }
        }
        return true;
    }
}
