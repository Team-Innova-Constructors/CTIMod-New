package com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser;

import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 强化硅碳电池:容量100M FE,同样可以作为电解炉结构的组成部分为控制器供能
 */
public class ReinforcedSilicatedEnergyStorageBlockEntity extends SilicatedEnergyStorageBlockEntity {
    /** 容量100M FE */
    public static final int CAPACITY = 100_000_000;

    public ReinforcedSilicatedEnergyStorageBlockEntity(BlockPos pos, BlockState state) {
        super(CtiBlockEntityType.REINFORCED_SILICATED_ENERGY_STORAGE.get(), pos, state, CAPACITY);
    }
}
