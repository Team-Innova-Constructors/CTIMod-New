package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PClientAttackS2C {
    public PClientAttackS2C(){
    }
    public PClientAttackS2C(FriendlyByteBuf buf){
    }
    public void toByte(FriendlyByteBuf byteBuf){
    }
    public void handle(Supplier<NetworkEvent.Context> supplier){
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientPacketHandler::handleClientAttack);
    }
}
