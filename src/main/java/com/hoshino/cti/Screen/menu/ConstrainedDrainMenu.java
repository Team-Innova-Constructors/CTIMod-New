package com.hoshino.cti.Screen.menu;

import appeng.menu.AEBaseMenu;
import com.hoshino.cti.Blocks.BlockEntity.tinker.ConstrainedDrainBlockEntity;
import com.hoshino.cti.register.CtiBlock;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

/**
 * 约束硅碳排液孔的设置界面菜单, 用于修改存入炉内流体的阈值
 */
public class ConstrainedDrainMenu extends AEBaseMenu {
    private static final String ACTION_SET_THRESHOLD = "setThreshold";

    private final ConstrainedDrainBlockEntity host;
    private int threshold;

    public ConstrainedDrainMenu(int id, Inventory playerInventory, ConstrainedDrainBlockEntity host) {
        super(CtiMenu.CONSTRAINED_DRAIN_MENU.get(), id, playerInventory, host);
        this.host = host;
        this.threshold = host == null ? ConstrainedDrainBlockEntity.DEFAULT_THRESHOLD : host.getThreshold();
        registerClientAction(ACTION_SET_THRESHOLD, Integer.class, this::setThreshold);
    }

    /**
     * 客户端从网络包构造菜单
     */
    public static ConstrainedDrainMenu fromNetwork(int id, Inventory playerInventory, FriendlyByteBuf buf) {
        return new ConstrainedDrainMenu(id, playerInventory,
                (ConstrainedDrainBlockEntity) playerInventory.player.level.getBlockEntity(buf.readBlockPos()));
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int value) {
        value = Mth.clamp(value, 0, ConstrainedDrainBlockEntity.DEFAULT_THRESHOLD);
        if (value != threshold) {
            if (isClientSide()) {
                this.threshold = value;
                sendClientAction(ACTION_SET_THRESHOLD, value);
            } else if (host != null) {
                this.host.setThreshold(value);
                this.threshold = value;
            }
        }
    }
}
