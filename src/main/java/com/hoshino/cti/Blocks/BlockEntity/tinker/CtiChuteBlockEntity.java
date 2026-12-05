package com.hoshino.cti.Blocks.BlockEntity.tinker;

import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryInputOutputBlockEntity;

public class CtiChuteBlockEntity extends SmelteryInputOutputBlockEntity.ChuteBlockEntity {
    public CtiChuteBlockEntity(BlockPos pos, BlockState state) {
        super(CtiBlockEntityType.CHUTE.get(), pos, state);
    }
}
