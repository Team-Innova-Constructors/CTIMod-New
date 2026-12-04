package com.hoshino.cti.util;

import com.aizistral.enigmaticlegacy.api.capabilities.IPlaytimeCounter;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.ServerCursePacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CurseUtil {
    private record RingSyncState(int punishTime, int deathFre, int resoluteTime) {}
    private static final ConcurrentHashMap<UUID, RingSyncState> LAST_RING_SYNC = new ConcurrentHashMap<>();

    public static void syncCurseRingIfChanged(ServerPlayer player, int punishTime, int deathFre, int resoluteTime) {
        RingSyncState next = new RingSyncState(punishTime, deathFre, resoluteTime);
        RingSyncState prev = LAST_RING_SYNC.put(player.getUUID(), next);
        if (!next.equals(prev)) {
            CtiPacketHandler.sendToPlayer(new ServerCursePacket(punishTime, deathFre, resoluteTime), player);
        }
    }

    public static void clearRingSyncCache(@Nullable UUID uuid) {
        if (uuid != null) {
            LAST_RING_SYNC.remove(uuid);
        }
    }

    public static void clearAllRingSyncCache() {
        LAST_RING_SYNC.clear();
    }

    public static long curseTime(Player player) {
        IPlaytimeCounter counter = IPlaytimeCounter.get(player);
        return counter.getTimeWithCurses();
    }

    private static @Nullable ItemStack getCurseCurioStack(Player player) {
        var handlerOpt = CuriosApi.getCuriosHelper().getCuriosHandler(player).resolve();
        if (handlerOpt.isPresent()) {
            for (ICurioStacksHandler curios : handlerOpt.get().getCurios().values()) {
                for (int i = 0; i < curios.getSlots(); ++i) {
                    ItemStack stack = curios.getStacks().getStackInSlot(i);
                    if (stack.is(EnigmaticItems.CURSED_RING)) {
                        return stack;
                    }
                }
            }
        }
        return null;
    }

    public static @Nullable CompoundTag getCurseCurioDataReadOnly(Player player) {
        ItemStack curseCurio = getCurseCurioStack(player);
        return curseCurio != null ? curseCurio.getTag() : null;
    }

    public static @Nullable CompoundTag getCurseCurioData(Player player) {
        ItemStack curseCurio = getCurseCurioStack(player);
        return curseCurio != null ? curseCurio.getOrCreateTag() : null;
    }

    public static int getPunishTime(Player player) {
        var data = getCurseCurioDataReadOnly(player);
        if (data == null) return 0;
        return data.getInt("punish_time");
    }

    public static void setPunishTime(Player player, int day) {
        var data = getCurseCurioData(player);
        if (data == null) return;
        data.putInt("punish_time", day * 300);
    }

    public static int getDeathFrequency(Player player) {
        var data = getCurseCurioDataReadOnly(player);
        if (data == null) return 0;
        return data.getInt("death_frequency");
    }

    public static void setDeathFrequency(Player player, int fre) {
        var data = getCurseCurioData(player);
        if (data == null) return;
        data.putInt("death_frequency", fre);
    }

    public static int getResoluteTime(@NotNull Player player) {
        var data = getCurseCurioDataReadOnly(player);
        if (data == null) return 0;
        return data.getInt("resolute");
    }

    public static void setResoluteTime(Player player, int resoluteTime) {
        var data = getCurseCurioData(player);
        if (data == null) return;
        data.putInt("resolute", resoluteTime);
    }

    public static void setAetherAllow(Player player, boolean c) {
        var data = getCurseCurioData(player);
        if (data == null) return;
        data.putBoolean("aether_allow", c);
    }

    public static boolean whetherAetherAllow(Player player) {
        var data = getCurseCurioDataReadOnly(player);
        if (data == null) return false;
        return data.getBoolean("aether_allow");
    }
}
