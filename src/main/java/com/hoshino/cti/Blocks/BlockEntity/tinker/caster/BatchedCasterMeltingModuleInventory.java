package com.hoshino.cti.Blocks.BlockEntity.tinker.caster;

import com.hoshino.cti.mixin.TconMixin.MeltingModuleInventoryAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModule;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

/**
 * 铸造炉的槽位库存,所有槽位模块均为 {@link BatchedCasterMeltingModule}
 * 正在执行配方的槽位内物品无法被取出
 */
public class BatchedCasterMeltingModuleInventory extends MeltingModuleInventory {
    private static final String TAG_SLOT = "slot";
    private static final String TAG_ITEMS = "items";
    private static final String TAG_SIZE = "size";

    private final BatchedCasterControllerBlockEntity owner;

    public BatchedCasterMeltingModuleInventory(BatchedCasterControllerBlockEntity parent, IFluidHandler fluidHandler) {
        // 不执行矿石翻倍逻辑
        super(parent, fluidHandler, (rate, amount) -> amount);
        this.owner = parent;
    }

    private MeltingModule[] modules() {
        return ((MeltingModuleInventoryAccessor) this).cti$getModules();
    }

    @Override
    public BatchedCasterMeltingModule getModule(int slot) {
        if (!validSlot(slot)) {
            throw new IndexOutOfBoundsException();
        }
        MeltingModule[] modules = modules();
        if (modules[slot] == null) {
            modules[slot] = new BatchedCasterMeltingModule(owner, slot);
        }
        return (BatchedCasterMeltingModule) modules[slot];
    }

    /** 已创建的槽位模块,不存在时返回null(只读访问时避免创建模块) */
    public BatchedCasterMeltingModule getModuleIfPresent(int slot) {
        if (!validSlot(slot)) {
            return null;
        }
        return (BatchedCasterMeltingModule) modules()[slot];
    }

    /** 槽位是否正在执行配方(此时物品无法被取出) */
    public boolean isLocked(int slot) {
        BatchedCasterMeltingModule module = getModuleIfPresent(slot);
        return module != null && module.isWorking();
    }

    /** 是否有槽位正在执行配方并需要冷却 */
    public boolean hasCoolingRecipe() {
        for (MeltingModule module : modules()) {
            if (module instanceof BatchedCasterMeltingModule caster && caster.needsCooling()) {
                return true;
            }
        }
        return false;
    }

    @Nonnull
    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        // 正在执行配方的槽位无法取出物品(对玩家、漏斗、管道均有效)
        if (isLocked(slot)) {
            return ItemStack.EMPTY;
        }
        return super.extractItem(slot, amount, simulate);
    }

    @Override
    public void resize(int newSize, Consumer<ItemStack> stackConsumer) {
        // 缩小时被移除的槽位若正在执行配方,先把槽内流体还给炉子
        MeltingModule[] modules = modules();
        boolean clientSide = owner.getLevel() != null && owner.getLevel().isClientSide;
        if (newSize < modules.length && !clientSide) {
            for (int i = Math.max(0, newSize); i < modules.length; i++) {
                if (modules[i] instanceof BatchedCasterMeltingModule module && module.isWorking()) {
                    FluidStack fluid = module.abortRecipe();
                    if (!fluid.isEmpty()) {
                        fluidHandler.fill(fluid, FluidAction.EXECUTE);
                    }
                }
            }
        }
        super.resize(newSize, stackConsumer);
    }

    /* 熔炼相关逻辑在铸造炉中不使用 */

    @Override
    public boolean canHeat(int temperature) {
        return false;
    }

    @Override
    public void heatItems(int temperature) {}

    @Override
    public void coolItems() {}

    /* NBT:基类以byte记录槽位与容量,超过255个槽位会出错,这里改用int */

    @Override
    public CompoundTag writeToTag() {
        CompoundTag nbt = new CompoundTag();
        ListTag list = new ListTag();
        MeltingModule[] modules = modules();
        for (int i = 0; i < modules.length; i++) {
            if (modules[i] != null && !modules[i].getStack().isEmpty()) {
                CompoundTag moduleTag = modules[i].writeToTag();
                moduleTag.putInt(TAG_SLOT, i);
                list.add(moduleTag);
            }
        }
        if (!list.isEmpty()) {
            nbt.put(TAG_ITEMS, list);
        }
        nbt.putInt(TAG_SIZE, modules.length);
        return nbt;
    }

    @Override
    public void readFromTag(CompoundTag nbt) {
        int newSize = nbt.getInt(TAG_SIZE);
        // 清除旧数据
        for (MeltingModule module : modules()) {
            if (module != null) {
                module.setStack(ItemStack.EMPTY);
            }
        }
        if (newSize != getSlots()) {
            super.resize(newSize, stack -> {});
        }
        ListTag list = nbt.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            if (item.contains(TAG_SLOT, Tag.TAG_ANY_NUMERIC)) {
                int slot = item.getInt(TAG_SLOT);
                if (validSlot(slot)) {
                    getModule(slot).readFromTag(item);
                }
            }
        }
    }
}
