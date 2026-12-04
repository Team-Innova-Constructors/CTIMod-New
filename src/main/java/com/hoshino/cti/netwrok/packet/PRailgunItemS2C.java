package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.Entity.Projectiles.TinkerRailgunProjectile;
import com.hoshino.cti.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PRailgunItemS2C {
    private final int entityId;
    private final ItemStack stack;

    public PRailgunItemS2C(TinkerRailgunProjectile projectile, ItemStack stack) {
        this.entityId = projectile.getId();
        this.stack = stack;
    }

    public PRailgunItemS2C(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.stack = buf.readItem();
    }

    public void toByte(FriendlyByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeItem(this.stack);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleRailgunItem(entityId, stack)));
        return true;
    }
}
