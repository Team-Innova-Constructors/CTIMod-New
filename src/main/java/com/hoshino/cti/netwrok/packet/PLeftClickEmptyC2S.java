package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.library.modifier.hooks.LeftClickModifierHook;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.function.Supplier;

public class PLeftClickEmptyC2S {
    public PLeftClickEmptyC2S(){

    }

    public PLeftClickEmptyC2S(FriendlyByteBuf buf){
    }

    public void toByte(FriendlyByteBuf buf){
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier){
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer serverPlayer = context.getSender();
            if (serverPlayer != null && serverPlayer.isAlive() && !serverPlayer.isSpectator()) {
                ItemStack stack = serverPlayer.getItemInHand(InteractionHand.MAIN_HAND);
                if (stack.getItem() instanceof IModifiable) {
                    if (!ToolStack.from(stack).isBroken()) {
                        LeftClickModifierHook.handleLeftClick(stack, serverPlayer, EquipmentSlot.MAINHAND);
                    }
                    serverPlayer.resetAttackStrengthTicker();
                }
            }
        });
        context.setPacketHandled(true);
        return true;
    }
}
