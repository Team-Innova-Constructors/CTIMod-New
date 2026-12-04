package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.Modifier.Contributors.Nkssdtt;
import com.hoshino.cti.register.CtiModifiers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.UUID;
import java.util.function.Supplier;

public class NksszsPacket {
    private final UUID mobUUID;

    public NksszsPacket(UUID mobUUID) {
        this.mobUUID = mobUUID;
    }

    public NksszsPacket(FriendlyByteBuf buf) {
        this.mobUUID = buf.readUUID();
    }
    public void ToByte(FriendlyByteBuf buf) {
        buf.writeUUID(mobUUID);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            var sender = context.getSender();
            if (sender == null) return;
            ItemStack mainHand = sender.getMainHandItem();
            if (!(mainHand.getItem() instanceof IModifiable)) return;
            var view = ToolStack.from(mainHand);
            if (view.isBroken() || view.getModifierLevel(CtiModifiers.NKSSZS_STATIC_MODIFIER.getId()) <= 0) return;
            ModDataNBT data = view.getPersistentData();
            int waitSecond = data.getInt(Nkssdtt.NKSSTK_COOLDOWN);
            if (waitSecond > 0) {
                sender.displayClientMessage(Component.literal("钢铁断头台还在冷却" + waitSecond).withStyle(style -> style.withColor(0xff0000)), true);
                return;
            }
            var serverLevel = sender.getLevel();
            var mob = serverLevel.getEntity(mobUUID);
            if (mob instanceof LivingEntity living && mob != sender && living.isAlive() && mob.distanceToSqr(sender) <= 100.0D) {
                data.putString(Nkssdtt.NKSSTK, mob.getStringUUID());
                sender.getPersistentData().putInt("nksswait", 6);
                mob.getPersistentData().putInt("nksszs_reload", 8);
                data.putInt(Nkssdtt.NKSSTK_COOLDOWN, 60);
            }
        });
        return true;
    }
}
