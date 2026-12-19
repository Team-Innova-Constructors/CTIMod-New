package com.hoshino.cti.integration.sophisticatedbackpacks;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.api.CapabilityBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

import java.util.List;

/**
 * 精致背包（Sophisticated Backpacks）的可选兼容。
 * <p>
 * 本类直接引用了精致背包的 API，因此只允许在 {@code ModList.get().isLoaded("sophisticatedbackpacks")}
 * 为真时调用，否则会因类加载失败而崩溃。
 */
public final class BackpackInventoryHelper {

    private BackpackInventoryHelper() {
    }

    /**
     * 收集玩家身上所有可访问的背包物品栏：主背包、副手、护甲位，以及 Curios 等模组注册的额外栏位。
     * 只会加入真正带有背包能力、且背包已初始化的物品。
     */
    public static void collectAccessibleInventories(Player player, List<IItemHandler> out) {
        PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, identifier, uuid, slot) -> {
            IBackpackWrapper wrapper = backpack.getCapability(CapabilityBackpackWrapper.getCapabilityInstance()).orElse(null);
            if (wrapper != null) {
                out.add(wrapper.getInventoryForInputOutput());
            }
            // 返回 false 表示继续遍历其余背包
            return false;
        });
    }
}
