package com.hoshino.cti.content.entityTicker.tickers;

import com.c2h6s.etshtinker.tools.item.tinker.ConstrainedPlasmaSaber;
import com.hoshino.cti.content.entityTicker.EntityTicker;
import com.hoshino.cti.library.modifier.hooks.LeftClickModifierHook;
import com.obscuria.aquamirae.registry.AquamiraeSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import org.jetbrains.annotations.Nullable;

public class EchoFormTicker extends EntityTicker {
    /**
     * 回放期间置为 true。removeTicker 先把本 ticker 移出表再调用 onTickerEnd，
     * 回放的左键会再次进入 EchoForm#onLeftClickEmpty，此时 hasTicker 为 false 且攻击强度被临时设为满，
     * 若不拦截就会重新添加回响 ticker，只要手持武器就无限自我续期（高攻速下每 tick 回放一次）。
     */
    private static final ThreadLocal<Boolean> REPLAYING = ThreadLocal.withInitial(() -> false);

    public EchoFormTicker() {
        super(MobEffectCategory.BENEFICIAL);
    }

    public static boolean isReplaying() {
        return REPLAYING.get();
    }

    @Override
    public void onTickerEnd(int level, Entity entity) {
        if (entity instanceof ServerPlayer serverPlayer) {
            var strength = serverPlayer.attackStrengthTicker;
            serverPlayer.attackStrengthTicker = level;
            REPLAYING.set(true);
            try {
                LeftClickModifierHook.handleLeftClick(serverPlayer.getMainHandItem(),serverPlayer, EquipmentSlot.MAINHAND);
                if (serverPlayer.getMainHandItem().getItem() instanceof ConstrainedPlasmaSaber)
                    ConstrainedPlasmaSaber.createSlash(serverPlayer);
            } finally {
                REPLAYING.set(false);
                serverPlayer.attackStrengthTicker = strength;
            }
            serverPlayer.getLevel().playSound(null,serverPlayer, AquamiraeSounds.ENTITY_GOLDEN_MOTH_CATCH.get(), SoundSource.PLAYERS,1,1.2f);
        }
    }
}
