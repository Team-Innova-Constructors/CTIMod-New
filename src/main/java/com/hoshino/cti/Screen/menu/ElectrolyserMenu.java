package com.hoshino.cti.Screen.menu;

import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.ElectrolyserControllerBlockEntity;
import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.util.sync.ValidZeroDataSlot;
import slimeknights.tconstruct.shared.inventory.TriggeringMultiModuleContainerMenu;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;
import slimeknights.tconstruct.tables.menu.module.SideInventoryContainer;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/**
 * 电解炉GUI菜单:与普通匠魂炉一致,但额外同步硅碳电池内的能量(替代燃料栏)
 */
public class ElectrolyserMenu extends TriggeringMultiModuleContainerMenu<HeatingStructureBlockEntity> {
    @Getter
    private final SideInventoryContainer<HeatingStructureBlockEntity> sideInventory;
    /** 客户端同步:硅碳电池储存的能量与总容量 */
    @Getter
    private int energyStored, energyCapacity;

    public ElectrolyserMenu(int id, @Nullable Inventory inv, @Nullable HeatingStructureBlockEntity structure) {
        super(CtiMenu.ELECTROLYSER_MENU.get(), id, inv, structure);
        if (inv != null && structure != null) {
            MeltingModuleInventory inventory = structure.getMeltingInventory();
            sideInventory = new SideInventoryContainer<>(CtiMenu.ELECTROLYSER_MENU.get(), id, inv, structure, 0, 0, calcColumns(inventory.getSlots()));
            addSubContainer(sideInventory, true);

            Consumer<DataSlot> referenceConsumer = this::addDataSlot;
            if (structure instanceof ElectrolyserControllerBlockEntity controller) {
                addDataSlot(new DataSlot() {
                    @Override
                    public int get() {
                        return controller.getStoredEnergy();
                    }

                    @Override
                    public void set(int value) {
                        energyStored = value;
                    }
                });
                addDataSlot(new DataSlot() {
                    @Override
                    public int get() {
                        return controller.getEnergyCapacity();
                    }

                    @Override
                    public void set(int value) {
                        energyCapacity = value;
                    }
                });
            }
            // 电极槽损耗进度与已损耗电极标记
            inventory.trackInts(array -> ValidZeroDataSlot.trackIntArray(referenceConsumer, array));
        } else {
            sideInventory = null;
        }
        addInventorySlots();
    }

    public ElectrolyserMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getTileEntityFromBuf(buf, HeatingStructureBlockEntity.class));
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        // 取出带有损耗值的电极时销毁物品而非取出(shift点击路径绕过extractItem,需在此拦截)
        if (clickType == ClickType.QUICK_MOVE && sideInventory != null && slotId >= 0 && slotId < sideInventory.getSlotCount()
                && getTile() instanceof ElectrolyserControllerBlockEntity controller) {
            Slot slot = this.slots.get(slotId);
            if (slot.hasItem()) {
                var inventory = controller.getElectrodeInventory();
                var module = inventory.getModule(slot.getSlotIndex());
                if (!module.isSpent() && module.getWear() > 0) {
                    inventory.setStackInSlot(slot.getSlotIndex(), ItemStack.EMPTY);
                    return;
                }
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    public static int calcColumns(int slots) {
        return Math.min(4, (slots + 6) / 7);
    }
}
