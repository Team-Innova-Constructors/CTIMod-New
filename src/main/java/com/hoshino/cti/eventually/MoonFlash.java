package com.hoshino.cti.eventually;

import com.hoshino.cti.Cti;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.method.GetModifierLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = Cti.MOD_ID)
public record MoonFlash(int playerId) {
    private static final Map<ServerPlayer, Integer> LAST_FLASH = new WeakHashMap<>();

    static boolean wearsFull(Player player) {
        var id = CtiModifiers.FULL_STATIC_MODIFIER.getId();
        return GetModifierLevel.equipHasModifierLevel(player, id)
                || GetModifierLevel.curioHasModifierLevel(player, id);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onKill(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob)
                || (!(mob instanceof Enemy) && mob.getType().getCategory().isFriendly())
                || !(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount - LAST_FLASH.getOrDefault(player, -5) < 5 || !wearsFull(player)) return;
        LAST_FLASH.put(player, player.tickCount);
        CtiPacketHandler.sendToTrackingAndPlayer(new MoonFlash(player.getId()), player);
    }

    public MoonFlash(FriendlyByteBuf buf) {
        this(buf.readVarInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(playerId);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> EventuallyClient.flash(playerId));
        context.get().setPacketHandled(true);
    }
}
