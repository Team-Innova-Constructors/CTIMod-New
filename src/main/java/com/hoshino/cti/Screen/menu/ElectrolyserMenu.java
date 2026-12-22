package com.hoshino.cti.Screen.menu;

import com.c2h6s.etshtinker.util.C;
import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.ElectrolyserControllerBlockEntity;
import lombok.Getter;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.util.sync.ValidZeroDataSlot;
import slimeknights.tconstruct.shared.inventory.TriggeringMultiModuleContainerMenu;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;
import slimeknights.tconstruct.tables.menu.module.SideInventoryContainer;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

/**
 * 电解炉GUI菜单:与普通匠魂炉一致,但额外同步硅碳电池内的能量(替代燃料栏)
 */
public class ElectrolyserMenu extends TriggeringMultiModuleContainerMenu<HeatingStructureBlockEntity> {
    @Getter
    private final SideInventoryContainer<HeatingStructureBlockEntity> sideInventory;
    /** 客户端同步:硅碳电池储存的能量与总容量(按4个16位DataSlot拆分同步64位long,避免short截断与int溢出) */
    @Getter
    private long energyStoredLong, energyCapacityLong;

    public int getEnergyStored() {
        return (int) Math.min(Integer.MAX_VALUE, energyStoredLong);
    }

    public int getEnergyCapacity() {
        return (int) Math.min(Integer.MAX_VALUE, energyCapacityLong);
    }
    private final ContainerData data;

    public ElectrolyserMenu(int id, @Nullable Inventory inv, @Nullable HeatingStructureBlockEntity structure,ContainerData data) {
        super(CtiMenu.ELECTROLYSER_MENU.get(), id, inv, structure);
        if (inv != null && structure != null) {
            MeltingModuleInventory inventory = structure.getMeltingInventory();
            sideInventory = new SideInventoryContainer<>(CtiMenu.ELECTROLYSER_MENU.get(), id, inv, structure, 0, 0, calcColumns(inventory.getSlots()));
            addSubContainer(sideInventory, true);

            Consumer<DataSlot> referenceConsumer = this::addDataSlot;
            if (structure instanceof ElectrolyserControllerBlockEntity controller) {
                for (int part = 0; part < 4; part++) {
                    final int shift = part * 16;
                    addDataSlot(new DataSlot() {
                        @Override
                        public int get() {
                            return (int) ((controller.getStoredEnergyLong() >>> shift) & 0xFFFFL);
                        }

                        @Override
                        public void set(int value) {
                            long mask = ~(0xFFFFL << shift);
                            energyStoredLong = (energyStoredLong & mask) | (((long) value & 0xFFFFL) << shift);
                        }
                    });
                }
                for (int part = 0; part < 4; part++) {
                    final int shift = part * 16;
                    addDataSlot(new DataSlot() {
                        @Override
                        public int get() {
                            return (int) ((controller.getEnergyCapacityLong() >>> shift) & 0xFFFFL);
                        }

                        @Override
                        public void set(int value) {
                            long mask = ~(0xFFFFL << shift);
                            energyCapacityLong = (energyCapacityLong & mask) | (((long) value & 0xFFFFL) << shift);
                        }
                    });
                }
            }
            // 电极槽损耗进度与已损耗电极标记
            inventory.trackInts(array -> ValidZeroDataSlot.trackIntArray(referenceConsumer, array));
        } else {
            sideInventory = null;
        }
        addInventorySlots();
        this.data = data;
        addDataSlots(this.data);
    }

    public ElectrolyserMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getTileEntityFromBuf(buf, HeatingStructureBlockEntity.class),new SimpleContainerData(3));
    }

    public void addWorkStateTooltips(List<Component> toolTips){
        switch (this.data.get(0)){
            case 1->{
                toolTips.add(Component.literal("状态：电荷无法传导").withStyle(ChatFormatting.RED));
                toolTips.add(Component.literal(" · 可传导:"+this.data.get(1)+"/需传导:"+this.data.get(2)).withStyle(ChatFormatting.GOLD));
            }
            case 2->toolTips.add(Component.literal("状态：无可用电极").withStyle(ChatFormatting.RED));
            case 3->toolTips.add(Component.literal("状态：无可用配方").withStyle(ChatFormatting.RED));
            case 4->toolTips.add(Component.literal("状态：输入流体不足").withStyle(ChatFormatting.RED));
            case 5->toolTips.add(Component.literal("状态：输出空间不足").withStyle(ChatFormatting.RED));
            case 6->toolTips.add(Component.literal("状态：能量不足").withStyle(ChatFormatting.RED));
        }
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
