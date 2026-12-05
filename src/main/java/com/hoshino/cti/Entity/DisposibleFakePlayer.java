package com.hoshino.cti.Entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.util.FakePlayer;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DisposibleFakePlayer extends FakePlayer {
    private static final GameProfile RAILGUN_PROFILE = new GameProfile(
            UUID.fromString("6b8f5c72-9d41-4a2b-8e33-1c5a9f0d2e44"),
            "[CTI-Railgun]"
    );
    /**
     * 每个 ServerLevel 复用一个假玩家。注意不能依赖 WeakHashMap 自动回收：假玩家通过 level/server 字段
     * 强引用着作为键的 ServerLevel，条目永远不会被回收，单人游戏退出存档后整个旧服务端会滞留内存。
     * 因此改为在关卡卸载时显式移除，见 {@link #onLevelUnload(ServerLevel)}。
     */
    private static final Map<ServerLevel, DisposibleFakePlayer> LEVEL_CACHE =
            Collections.synchronizedMap(new HashMap<>());

    public DisposibleFakePlayer(ServerLevel level, GameProfile name) {
        super(level, name);
    }

    public static DisposibleFakePlayer getOrCreate(ServerLevel level) {
        synchronized (LEVEL_CACHE) {
            DisposibleFakePlayer cached = LEVEL_CACHE.get(level);
            if (cached == null || cached.level != level || cached.isRemoved()) {
                cached = new DisposibleFakePlayer(level, RAILGUN_PROFILE);
                LEVEL_CACHE.put(level, cached);
            }
            return cached;
        }
    }

    public static void onLevelUnload(ServerLevel level) {
        LEVEL_CACHE.remove(level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount >= 50) {
            this.discard();
        }
    }
}
