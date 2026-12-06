package com.hoshino.cti.Screen.menu;

import com.hoshino.cti.Blocks.BlockEntity.tinker.caster.BatchedCasterControllerBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.util.sync.ValidZeroDataSlot;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.menu.HeatingStructureContainerMenu;

import javax.annotation.Nullable;

/**
 * 铸造炉GUI菜单
 * 与普通匠魂炉一致(以便使用 HeatingStructureScreen),额外同步冷却剂模块;
 * 正在执行配方的槽位内物品无法被取出,也无法shift快速转移
 */
public class BatchedCasterMenu extends HeatingStructureContainerMenu {
    public BatchedCasterMenu(int id, @Nullable Inventory inv, @Nullable HeatingStructureBlockEntity structure) {
        super(id, inv, structure);
        if (inv != null && structure instanceof BatchedCasterControllerBlockEntity caster) {
            ValidZeroDataSlot.trackIntArray(this::addDataSlot, caster.getCoolantModule());
        }
    }

    public BatchedCasterMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getTileEntityFromBuf(buf, HeatingStructureBlockEntity.class));
    }

    /** 父类固定使用匠魂冶炼炉的菜单类型,这里改为铸造炉自己的类型,使客户端打开铸造炉的界面 */
    @Override
    public MenuType<?> getType() {
        return CtiMenu.BATCHED_CASTER_MENU.get();
    }

    /** 侧边栏中的槽位是否被锁定(正在执行配方) */
    private boolean isLockedSlot(int index) {
        if (getSideInventory() == null || index < 0 || index >= getSideInventory().getSlotCount()) {
            return false;
        }
        if (getTile() instanceof BatchedCasterControllerBlockEntity caster) {
            Slot slot = this.slots.get(index);
            return slot.hasItem() && caster.getCasterInventory().isLocked(slot.getSlotIndex());
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        // 正在执行配方的槽位无法shift快速转移
        if (isLockedSlot(index)) {
            return ItemStack.EMPTY;
        }
        return super.quickMoveStack(player, index);
    }
}
