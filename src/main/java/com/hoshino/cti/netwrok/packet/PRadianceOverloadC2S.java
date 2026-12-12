package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.content.radianceSystem.RadianceHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.function.Supplier;

/**
 * 客户端按下掣光过载快捷键（X）时发往服务端：请求释放主手工具上的掣光过载。
 * <p>
 * 服务端只在掣光值已满时成功释放；未满时给玩家一条动作栏提示。
 */
public class PRadianceOverloadC2S {
    public PRadianceOverloadC2S() {
    }

    public PRadianceOverloadC2S(FriendlyByteBuf buf) {
    }

    public void toByte(FriendlyByteBuf buf) {
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer player = context.getSender();
        if (player != null && !player.level.isClientSide) {
            if (!RadianceHandler.tryOverload(player)) {
                ItemStack stack = player.getMainHandItem();
                if (stack.getItem() instanceof IModifiable) {
                    IToolStackView tool = ToolStack.from(stack);
                    if (RadianceHandler.hasRadianceModifier(tool)
                            && RadianceHandler.getRadiance(tool) < RadianceHandler.getMaxRadiance(tool)) {
                        player.displayClientMessage(Component.translatable("cti.message.radiance.not_ready"), true);
                    }
                }
            }
        }
        context.setPacketHandled(true);
        return true;
    }
}
