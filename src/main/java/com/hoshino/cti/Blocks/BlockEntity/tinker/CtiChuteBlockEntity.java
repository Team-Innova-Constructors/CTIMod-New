package com.hoshino.cti.Blocks.BlockEntity.tinker;

import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryInputOutputBlockEntity;

/**
 * 硅碳/熔魂滑槽的方块实体。
 * 逻辑与原版 {@link SmelteryInputOutputBlockEntity.ChuteBlockEntity} 完全一致,但使用CTI自己的
 * {@link BlockEntityType}:原版 chute 类型的 validBlocks 只包含原版烧制/烧焦方块,
 * 结构成型/破坏时 updateMaster 切换 IN_STRUCTURE 状态的 setBlock 会因方块实体类型校验失败
 * 而静默销毁重建方块实体,导致缓存数据被清空
 */
public class CtiChuteBlockEntity extends SmelteryInputOutputBlockEntity.ChuteBlockEntity {
    public CtiChuteBlockEntity(BlockPos pos, BlockState state) {
        this(CtiBlockEntityType.CHUTE.get(), pos, state);
    }

    protected CtiChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
