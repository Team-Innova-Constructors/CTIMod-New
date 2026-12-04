package com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser;

import com.hoshino.cti.mixin.TconMixin.MeltingModuleInventoryAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModule;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;

/**
 * 电解炉的电极槽库存
 * 可以自由存入电极,但只能取出带有已损耗电极标记的槽内物品;
 * 取出带有损耗值的电极时物品会被销毁而非取出
 */
public class ElectrolyserMeltingInventory extends MeltingModuleInventory {
    /** 持有本库存的控制器(基类的parent为private,这里额外保存一份引用供子模块使用) */
    private final ElectrolyserControllerBlockEntity owner;

    public ElectrolyserMeltingInventory(MantleBlockEntity parent, IFluidHandler fluidHandler) {
        // 不执行矿石翻倍逻辑
        super(parent, fluidHandler, (rate, amount) -> amount);
        this.owner =(ElectrolyserControllerBlockEntity) parent;
    }

    @Override
    public ElectrolyserMeltingModule getModule(int slot) {
        if (!validSlot(slot)) {
            throw new IndexOutOfBoundsException();
        }
        MeltingModule[] modules = ((MeltingModuleInventoryAccessor) this).cti$getModules();
        if (modules[slot] == null) {
            // 电解配方由控制器统一处理,槽位自身的输出回调不会被调用
            modules[slot] = new ElectrolyserMeltingModule(owner, recipe -> false, (rate, amount) -> amount, slot);
        }
        return (ElectrolyserMeltingModule) modules[slot];
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (validSlot(slot)) {
            if (stack.isEmpty()) {
                MeltingModule[] modules = ((MeltingModuleInventoryAccessor) this).cti$getModules();
                if (modules[slot] != null) {
                    modules[slot].setStack(ItemStack.EMPTY);
                }
            } else {
                getModule(slot).setStack(stack);
            }
        }
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0 || !validSlot(slot)) {
            return ItemStack.EMPTY;
        }
        ItemStack existing = getStackInSlot(slot);
        if (existing.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ElectrolyserMeltingModule module = getModule(slot);
        // 带有已损耗电极标记或者非电极的槽内物品优先允许正常取出(避免电镀产物残留wear被误销毁)
        if (module.isSpent() || owner.findWearRecipe(existing) == null) {
            int toExtract = Math.min(amount, existing.getCount());
            ItemStack extracted = existing.copy();
            extracted.setCount(toExtract);
            if (!simulate) {
                if (toExtract >= existing.getCount()) {
                    setStackInSlot(slot, ItemStack.EMPTY);
                } else {
                    ItemStack remainder = existing.copy();
                    remainder.shrink(toExtract);
                    boolean wasSpent = module.isSpent();
                    setStackInSlot(slot, remainder);
                    if (wasSpent) {
                        module.markSpent();
                    }
                }
            }
            return extracted;
        }
        // 带有损耗值的电极:取出时直接销毁而非取出
        if (module.getWear() > 0) {
            if (!simulate) {
                setStackInSlot(slot, ItemStack.EMPTY);
            }
            return ItemStack.EMPTY;
        }
        // 未使用的电极不允许取出
        return ItemStack.EMPTY;
    }
}
