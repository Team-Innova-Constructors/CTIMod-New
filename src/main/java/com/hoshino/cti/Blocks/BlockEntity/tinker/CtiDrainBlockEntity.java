package com.hoshino.cti.Blocks.BlockEntity.tinker;

import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.smeltery.block.entity.component.DrainBlockEntity;

public class CtiDrainBlockEntity extends DrainBlockEntity {
    public CtiDrainBlockEntity(BlockPos pos, BlockState state) {
        super(CtiBlockEntityType.DRAIN.get(), pos, state);
    }
}
