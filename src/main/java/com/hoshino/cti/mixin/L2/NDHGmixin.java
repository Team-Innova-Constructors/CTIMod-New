package com.hoshino.cti.mixin.L2;

import com.hoshino.cti.util.CtiTagkey;
import dev.xkmc.l2hostility.events.MobEvents;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.tools.item.IModifiable;

@Mixin(value = MobEvents.class, remap = false)
public class NDHGmixin {
    @Redirect(
            method = "onMobDrop",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_41764_(I)V")
    )
    private static void cti$skipBlacklistedDropMultiply(ItemStack stack, int count) {
        // 仅跳过黑名单物品的尼德霍格翻倍，不中断后续合法掉落物的循环
        var item = stack.getItem();
        if (item instanceof BackpackItem || item instanceof IModifiable || stack.is(CtiTagkey.NDHGBLACKLIST)) {
            return;
        }
        stack.setCount(count);
    }
}
