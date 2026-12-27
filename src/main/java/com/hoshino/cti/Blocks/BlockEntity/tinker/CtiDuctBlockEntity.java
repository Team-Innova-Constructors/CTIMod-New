package com.hoshino.cti.Blocks.BlockEntity.tinker;

import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.smeltery.block.entity.component.DuctBlockEntity;

/**
 * 硅碳/熔魂疏导孔的方块实体。
 * 逻辑与原版 {@link DuctBlockEntity} 完全一致,但使用CTI自己的 {@link BlockEntityType}:
 * 原版 duct 类型的 validBlocks 只包含原版烧制/烧焦方块,结构成型/破坏时 updateMaster 切换
 * IN_STRUCTURE 状态的 setBlock 会因方块实体类型校验失败而静默销毁重建方块实体,
 * 疏导孔内的过滤物品会被直接吞掉(不参与掉落)
 */
public class CtiDuctBlockEntity extends DuctBlockEntity {
    public CtiDuctBlockEntity(BlockPos pos, BlockState state) {
        this(CtiBlockEntityType.DUCT.get(), pos, state);
    }

    protected CtiDuctBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
