package com.hoshino.cti.Entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.util.FakePlayer;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class DisposibleFakePlayer extends FakePlayer {
    private static final GameProfile RAILGUN_PROFILE = new GameProfile(
            UUID.fromString("6b8f5c72-9d41-4a2b-8e33-1c5a9f0d2e44"),
            "[CTI-Railgun]"
    );
    private static final Map<ServerLevel, DisposibleFakePlayer> LEVEL_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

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

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount >= 50) {
            this.discard();
        }
    }
}
