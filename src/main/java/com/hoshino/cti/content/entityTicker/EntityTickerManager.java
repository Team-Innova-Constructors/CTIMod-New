package com.hoshino.cti.content.entityTicker;

import com.hoshino.cti.content.entityTicker.tickers.ReflectTicker;
import com.hoshino.cti.mixin.EntityAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.FakePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

//EntityTicker的总控，可以很方便的来添加/减少Ticker。
public class EntityTickerManager {
    private static final UUID EMPTY_UUID = new UUID(0L, 0L);
    public static final ConcurrentHashMap<UUID, ConcurrentHashMap<EntityTicker, EntityTickerInstance>> TICKER_MAP = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<UUID, ConcurrentHashMap<UUID, ConcurrentHashMap<EntityTicker, EntityTickerInstance>>> PLAYER_SPECIFIC_TICKER_MAP = new ConcurrentHashMap<>();

    public static EntityTickerManagerInstance getInstance(Entity entity) {
        if (entity == null || entity.level.isClientSide || entity instanceof FakePlayer) {
            return new FakePlayerTickerManagerInstance(entity);
        }
        return new EntityTickerManagerInstance(entity);
    }

    public static EntityTickerManagerInstance getInstancePlayerSpecific(Entity entity, UUID playerUUID) {
        if (entity == null || playerUUID == null || entity.level.isClientSide) {
            return new FakePlayerTickerManagerInstance(entity);
        }
        if (entity.getServer() != null && entity.getServer().getPlayerList().getPlayer(playerUUID) instanceof FakePlayer) {
            return new FakePlayerTickerManagerInstance(entity);
        }
        return new EntityTickerManagerInstance(entity, playerUUID);
    }

    public static boolean tick(Entity entity) {
        if (entity == null || entity.level.isClientSide) {
            return true;
        }
        UUID uuid = entity.getUUID();
        if (entity.isRemoved()) {
            TICKER_MAP.remove(uuid);
            PLAYER_SPECIFIC_TICKER_MAP.remove(uuid);
            ReflectTicker.DAMAGE_MAP.remove(uuid);
            return true;
        }
        CompoundTag rawData = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (rawData != null && (rawData.contains("cti_tickers") || rawData.contains("cti_player_tickers"))) {
            load(entity);
        }
        boolean common = tickCommon(entity, uuid);
        boolean specific = tickPlayerSpecific(entity, uuid);
        return common && specific;
    }

    public static boolean tickCommon(Entity entity, UUID uuid) {
        ConcurrentHashMap<EntityTicker, EntityTickerInstance> entityTickers = TICKER_MAP.get(uuid);
        if (entityTickers == null) return true;
        if (entityTickers.isEmpty()) {
            TICKER_MAP.remove(uuid, entityTickers);
            return true;
        }
        boolean doTick = true;
        EntityTickerManagerInstance managerInstance = getInstance(entity);
        List<EntityTickerInstance> instancesCopy = List.copyOf(entityTickers.values());
        for (EntityTickerInstance instance : instancesCopy) {
            EntityTicker ticker = instance.ticker;
            if (!ticker.isInfinite()) instance.duration--;
            boolean res = ticker.tick(instance.duration, instance.level, entity);
            doTick = doTick && res;
            if (entityTickers.get(ticker) == instance && instance.duration <= 0) {
                managerInstance.removeTicker(ticker);
            }
        }
        if (entity instanceof Player) return true;
        return doTick;
    }

    public static boolean tickPlayerSpecific(Entity entity, UUID uuid) {
        var map = PLAYER_SPECIFIC_TICKER_MAP.get(uuid);
        if (map == null) return true;
        if (map.isEmpty()) {
            PLAYER_SPECIFIC_TICKER_MAP.remove(uuid, map);
            return true;
        }
        var uuids = List.copyOf(map.keySet());
        boolean doTick = true;
        for (UUID playerID : uuids) {
            var entityTickers = map.get(playerID);
            if (entityTickers == null || entityTickers.isEmpty()) {
                map.remove(playerID);
                continue;
            }
            EntityTickerManagerInstance managerInstance = getInstancePlayerSpecific(entity, playerID);
            List<EntityTickerInstance> instancesCopy = List.copyOf(entityTickers.values());
            for (EntityTickerInstance instance : instancesCopy) {
                EntityTicker ticker = instance.ticker;
                if (!ticker.isInfinite()) instance.duration--;
                if (entity.getServer() != null) {
                    var player = entity.getServer().getPlayerList().getPlayer(playerID);
                    if (player != null) {
                        boolean res = ticker.tickPlayerSpecific(instance.duration, instance.level, entity, player);
                        doTick = doTick && res;
                    }
                }
                if (entityTickers.get(ticker) == instance && instance.duration <= 0) {
                    managerInstance.removeTicker(ticker);
                }
            }
        }
        if (map.isEmpty()) {
            PLAYER_SPECIFIC_TICKER_MAP.remove(uuid, map);
        }
        if (entity instanceof Player) return true;
        return doTick;
    }

    public static void saveAll(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                UUID uuid = entity.getUUID();
                if (TICKER_MAP.containsKey(uuid) || PLAYER_SPECIFIC_TICKER_MAP.containsKey(uuid)) {
                    EntityTickerManager.save(entity);
                }
            }
        }
        TICKER_MAP.clear();
        PLAYER_SPECIFIC_TICKER_MAP.clear();
        ReflectTicker.DAMAGE_MAP.clear();
    }

    public static void load(Entity entity) {
        if (entity == null || entity.level.isClientSide) return;
        CompoundTag rawData = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (rawData == null) return;
        if (rawData.contains("cti_tickers")) {
            loadCommon(entity);
        }
        if (rawData.contains("cti_player_tickers")) {
            loadPlayerSpecific(entity);
        }
    }

    public static void loadCommon(Entity entity) {
        CompoundTag rawData = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (rawData == null) return;
        CompoundTag nbt = rawData.getCompound("cti_tickers");
        ConcurrentHashMap<EntityTicker, EntityTickerInstance> instances = new ConcurrentHashMap<>();
        if (!nbt.isEmpty()) {
            nbt.getAllKeys().forEach(string -> {
                if (nbt.contains(string, CompoundTag.TAG_COMPOUND)) {
                    ResourceLocation rl = ResourceLocation.tryParse(string);
                    if (rl != null) {
                        EntityTickerInstance instance = EntityTickerInstance.readFromNbt(nbt.getCompound(string), rl);
                        if (instance != null) instances.put(instance.ticker, instance);
                    }
                }
            });
        }
        if (!instances.isEmpty()) {
            TICKER_MAP.put(entity.getUUID(), instances);
        } else {
            TICKER_MAP.remove(entity.getUUID());
        }
        rawData.remove("cti_tickers");
    }

    public static void loadPlayerSpecific(Entity entity) {
        CompoundTag rawData = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (rawData == null) return;
        CompoundTag outerNbt = rawData.getCompound("cti_player_tickers");
        ConcurrentHashMap<UUID, ConcurrentHashMap<EntityTicker, EntityTickerInstance>> outerMap = new ConcurrentHashMap<>();
        for (String playerKey : outerNbt.getAllKeys()) {
            if (!outerNbt.contains(playerKey, CompoundTag.TAG_COMPOUND)) continue;
            UUID playerId;
            try {
                playerId = UUID.fromString(playerKey);
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            CompoundTag playerNbt = outerNbt.getCompound(playerKey);
            ConcurrentHashMap<EntityTicker, EntityTickerInstance> instances = new ConcurrentHashMap<>();
            for (String tickerKey : playerNbt.getAllKeys()) {
                if (playerNbt.contains(tickerKey, CompoundTag.TAG_COMPOUND)) {
                    ResourceLocation rl = ResourceLocation.tryParse(tickerKey);
                    if (rl != null) {
                        EntityTickerInstance instance = EntityTickerInstance.readFromNbt(playerNbt.getCompound(tickerKey), rl);
                        if (instance != null) instances.put(instance.ticker, instance);
                    }
                }
            }
            if (!instances.isEmpty()) {
                outerMap.put(playerId, instances);
            }
        }
        if (!outerMap.isEmpty()) {
            PLAYER_SPECIFIC_TICKER_MAP.put(entity.getUUID(), outerMap);
        } else {
            PLAYER_SPECIFIC_TICKER_MAP.remove(entity.getUUID());
        }
        rawData.remove("cti_player_tickers");
    }

    public static void save(Entity entity) {
        saveCommon(entity);
        savePlayerSpecific(entity);
    }

    public static void saveCommon(Entity entity) {
        if (entity == null) return;
        CompoundTag nbt = serializeCommon(entity.getUUID());
        if (nbt != null) {
            entity.getPersistentData().put("cti_tickers", nbt);
        }
    }

    public static void savePlayerSpecific(Entity entity) {
        if (entity == null) return;
        CompoundTag outerNbt = serializePlayerSpecific(entity.getUUID());
        if (outerNbt != null) {
            entity.getPersistentData().put("cti_player_tickers", outerNbt);
        }
    }

    /**
     * 把内存中的 ticker 写进实体存档 NBT 里的 ForgeData 副本，由 EntityMixin 在 saveWithoutId 返回前调用。
     * <p>
     * 原先只在 EntityLeaveLevelEvent 时写回，但玩家下线时 PlayerList 先存盘再移除玩家、区块卸载时先序列化实体再卸载，
     * 离开事件都晚于写盘，导致 ticker 随下线/区块卸载丢失；自动存档也从不写 ticker。
     * 这里挂在序列化本身上，覆盖玩家存盘、自动存档、区块卸载以及跨维度复制实体(restoreFrom)等所有路径。
     * 只写入输出的 NBT，不改动实体自身的 persistentData，避免触发 tick() 中的懒加载重读。
     */
    public static void writeToSaveTag(Entity entity, CompoundTag saveTag) {
        if (entity == null || saveTag == null || entity.level.isClientSide || entity instanceof FakePlayer) return;
        UUID uuid = entity.getUUID();
        CompoundTag common = serializeCommon(uuid);
        CompoundTag specific = serializePlayerSpecific(uuid);
        if (common == null && specific == null) return;
        CompoundTag forgeData = saveTag.getCompound("ForgeData");
        if (common != null) forgeData.put("cti_tickers", common);
        if (specific != null) forgeData.put("cti_player_tickers", specific);
        saveTag.put("ForgeData", forgeData);
    }

    private static @Nullable CompoundTag serializeCommon(UUID uuid) {
        ConcurrentHashMap<EntityTicker, EntityTickerInstance> instances = TICKER_MAP.get(uuid);
        if (instances == null || instances.isEmpty()) return null;
        CompoundTag nbt = new CompoundTag();
        instances.values().forEach(instance -> instance.writeToNbt(nbt));
        return nbt.isEmpty() ? null : nbt;
    }

    private static @Nullable CompoundTag serializePlayerSpecific(UUID uuid) {
        var map = PLAYER_SPECIFIC_TICKER_MAP.get(uuid);
        if (map == null || map.isEmpty()) return null;
        CompoundTag outerNbt = new CompoundTag();
        map.forEach((playerId, instances) -> {
            if (instances != null && !instances.isEmpty()) {
                CompoundTag playerNbt = new CompoundTag();
                instances.values().forEach(instance -> instance.writeToNbt(playerNbt));
                if (!playerNbt.isEmpty()) {
                    outerNbt.put(playerId.toString(), playerNbt);
                }
            }
        });
        return outerNbt.isEmpty() ? null : outerNbt;
    }

    public static class EntityTickerManagerInstance {

        protected @Nullable ConcurrentHashMap<EntityTicker, EntityTickerInstance> instanceMap;
        public final Entity entity;
        public final UUID uuid;
        public final @Nullable UUID playerUUID;

        protected EntityTickerManagerInstance(Entity entity) {
            this.entity = entity;
            this.uuid = entity != null ? entity.getUUID() : EMPTY_UUID;
            if (entity != null && !entity.level.isClientSide && !(entity instanceof FakePlayer)) {
                CompoundTag rawData = ((EntityAccessor) entity).cti$getRawPersistentData();
                if (rawData != null && (rawData.contains("cti_tickers") || rawData.contains("cti_player_tickers"))) {
                    EntityTickerManager.load(entity);
                }
            }
            this.instanceMap = entity != null && !entity.level.isClientSide ? TICKER_MAP.get(this.uuid) : null;
            this.playerUUID = null;
        }

        protected EntityTickerManagerInstance(Entity entity, @NotNull UUID playerUUID) {
            this.entity = entity;
            this.uuid = entity.getUUID();
            if (!entity.level.isClientSide && !(entity instanceof FakePlayer)) {
                CompoundTag rawData = ((EntityAccessor) entity).cti$getRawPersistentData();
                if (rawData != null && (rawData.contains("cti_tickers") || rawData.contains("cti_player_tickers"))) {
                    EntityTickerManager.load(entity);
                }
            }
            var outer = PLAYER_SPECIFIC_TICKER_MAP.get(this.uuid);
            this.instanceMap = outer != null ? outer.get(playerUUID) : null;
            this.playerUUID = playerUUID;
        }

        public boolean isPlayerSpecific() {
            return this.playerUUID != null;
        }

        public boolean hasTicker(EntityTicker ticker) {
            return this.instanceMap != null && instanceMap.containsKey(ticker);
        }

        public @NotNull Optional<EntityTickerInstance> getOptional(EntityTicker type) {
            return Optional.ofNullable(this.getTicker(type));
        }

        public @Nullable EntityTickerInstance getTicker(EntityTicker type) {
            return (this.instanceMap == null) ? null : this.instanceMap.get(type);
        }

        public Collection<EntityTickerInstance> getAllTickers() {
            return this.instanceMap != null ? this.instanceMap.values() : List.of();
        }

        public void setTicker(EntityTickerInstance instance) {
            if (!this.hasTicker(instance.ticker)) {
                instance.ticker.onTickerStart(instance.duration, instance.level, this.entity);
            }
            if (this.instanceMap == null) {
                this.instanceMap = new ConcurrentHashMap<>();
                this.instanceMap.put(instance.ticker, instance);
                if (this.isPlayerSpecific()) {
                    PLAYER_SPECIFIC_TICKER_MAP.computeIfAbsent(this.uuid, k -> new ConcurrentHashMap<>()).put(this.playerUUID, this.instanceMap);
                } else {
                    TICKER_MAP.put(this.uuid, this.instanceMap);
                }
            } else {
                this.instanceMap.put(instance.ticker, instance);
            }
        }

        public void addTicker(EntityTickerInstance instance, BiFunction<Integer, Integer, Integer> levelFunction, BiFunction<Integer, Integer, Integer> timeFunction) {
            if (this.instanceMap == null) {
                this.instanceMap = new ConcurrentHashMap<>();
                if (this.isPlayerSpecific()) {
                    PLAYER_SPECIFIC_TICKER_MAP.computeIfAbsent(this.uuid, k -> new ConcurrentHashMap<>()).put(this.playerUUID, this.instanceMap);
                } else {
                    TICKER_MAP.put(this.uuid, this.instanceMap);
                }
            }
            EntityTickerInstance existing = this.instanceMap.get(instance.ticker);
            int existingLevel = existing != null ? existing.level : 0;
            int existingTime = existing != null ? existing.duration : 0;

            EntityTickerInstance merged = new EntityTickerInstance(instance.ticker, levelFunction.apply(existingLevel, instance.level), timeFunction.apply(existingTime, instance.duration));
            this.setTicker(merged);
        }

        public void addTickerSimple(EntityTickerInstance instance) {
            addTicker(instance, Integer::max, Integer::max);
        }

        public void removeTicker(EntityTicker ticker) {
            if (this.instanceMap != null) {
                EntityTickerInstance removed = this.instanceMap.remove(ticker);
                if (removed != null) {
                    ticker.onTickerEnd(removed.level, this.entity);
                    if (this.instanceMap.isEmpty()) {
                        if (this.isPlayerSpecific()) {
                            var outer = PLAYER_SPECIFIC_TICKER_MAP.get(this.uuid);
                            if (outer != null) {
                                outer.remove(this.playerUUID, this.instanceMap);
                                if (outer.isEmpty()) {
                                    PLAYER_SPECIFIC_TICKER_MAP.remove(this.uuid, outer);
                                }
                            }
                        } else {
                            TICKER_MAP.remove(this.uuid, this.instanceMap);
                        }
                    }
                }
            }
        }
    }

    public static class FakePlayerTickerManagerInstance extends EntityTickerManagerInstance {
        protected FakePlayerTickerManagerInstance(Entity entity) {
            super(entity);
            this.instanceMap = null;
        }

        @Override
        public Collection<EntityTickerInstance> getAllTickers() {
            return List.of();
        }
        public boolean hasTicker(EntityTicker ticker) {
            return false;
        }

        public @Nullable EntityTickerInstance getTicker(EntityTicker type) {
            return null;
        }

        public void setTicker(EntityTickerInstance instance) {
        }

        public void addTicker(EntityTickerInstance instance, BiFunction<Integer, Integer, Integer> levelFunction, BiFunction<Integer, Integer, Integer> timeFunction) {
        }

        public void addTickerSimple(EntityTickerInstance instance) {
        }

        public void removeTicker(EntityTicker ticker) {
        }
    }
}
