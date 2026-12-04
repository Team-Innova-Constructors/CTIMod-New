package com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.tconstruct.library.recipe.melting.IMeltingRecipe;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModule;

import java.util.function.Predicate;

/**
 * 电解炉的自定义电极槽模块
 * 其"进度"不是熔炼时长而是电极的损耗值:每执行一次电解损耗值+1,
 * 达到电极在对应类型炉的使用寿命时执行损耗配方,将槽内物品替换为损耗产物并标记为已损耗电极
 */
public class ElectrolyserMeltingModule extends MeltingModule {
    private static final String TAG_SPENT = "spent";
    private static final String TAG_LIFETIME = "cti_lifetime";
    /** 已损耗电极标记的同步下标(在基类3个同步值之后) */
    private static final int SPENT = 3;

    /** 持有本模块的控制器(基类的parent为private,这里额外保存一份引用) */
    private final MantleBlockEntity owner;
    private boolean spent = false;

    public ElectrolyserMeltingModule(MantleBlockEntity owner, Predicate<IMeltingRecipe> outputFunction, IOreRate oreRate, int slotIndex) {
        super(owner, outputFunction, oreRate, slotIndex);
        this.owner = owner;
    }

    private ElectrolyserControllerBlockEntity controller() {
        return owner instanceof ElectrolyserControllerBlockEntity controller ? controller : null;
    }

    /**
     * 当前电极的损耗值(电解次数),复用基类的 currentTime 同步位
     */
    public int getWear() {
        return get(0);
    }

    /**
     * 电极在当前炉侧的使用寿命,复用基类的 requiredTime 同步位(GUI 的进度条即损耗进度)
     */
    public int getLifetime() {
        int current = get(1);
        if (current <= 0 && !getStack().isEmpty()) {
            ElectrolyserControllerBlockEntity controller = controller();
            if (controller != null && controller.getLevel() != null) {
                var wearRecipe = controller.findWearRecipe(getStack());
                if (wearRecipe != null) {
                    current = wearRecipe.getLifetime(controller.getSide());
                    set(1, current);
                }
            }
        }
        return current;
    }

    /**
     * 该槽是否带有已损耗电极标记
     */
    public boolean isSpent() {
        return spent;
    }

    /**
     * 标记该槽为已损耗电极
     */
    public void markSpent() {
        this.spent = true;
        set(0, 0);
        set(1, 0);
        owner.setChangedFast();
    }

    /**
     * 积累一次损耗值
     */
    public void addWear() {
        set(0, get(0) + 1);
        owner.setChangedFast();
    }

    @Override
    public void setStack(ItemStack newStack) {
        super.setStack(newStack);
        // 槽内物品被修改时移除已损耗电极标记
        this.spent = false;
        // 修正进度条语义:requiredTime = 电极在当前炉侧的使用寿命,而非熔炼时长
        int lifetime = 0;
        ElectrolyserControllerBlockEntity controller = controller();
        if (controller != null && !newStack.isEmpty()) {
            var wearRecipe = controller.findWearRecipe(newStack);
            if (wearRecipe != null) {
                lifetime = wearRecipe.getLifetime(controller.getSide());
            }
        }
        set(1, lifetime);
        set(2, 0);
        owner.setChangedFast();
    }

    @Override
    public CompoundTag writeToTag() {
        CompoundTag nbt = super.writeToTag();
        if (spent) {
            nbt.putBoolean(TAG_SPENT, true);
        }
        int lifetime = get(1);
        if (lifetime > 0) {
            nbt.putInt(TAG_LIFETIME, lifetime);
        }
        return nbt;
    }

    @Override
    public void readFromTag(CompoundTag nbt) {
        super.readFromTag(nbt);
        this.spent = nbt.getBoolean(TAG_SPENT);
        set(1, nbt.getInt(TAG_LIFETIME));
        set(2, 0);
    }

    /* 额外同步已损耗电极标记,供GUI tooltip使用 */

    @Override
    public int getCount() {
        return 4;
    }

    @Override
    public int get(int index) {
        return index == SPENT ? (spent ? 1 : 0) : super.get(index);
    }

    @Override
    public void set(int index, int value) {
        if (index == SPENT) {
            this.spent = value != 0;
        } else {
            super.set(index, value);
        }
    }
}
