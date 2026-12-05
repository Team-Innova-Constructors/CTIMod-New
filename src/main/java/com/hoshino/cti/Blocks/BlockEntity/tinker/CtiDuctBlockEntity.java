package com.hoshino.cti.Blocks.BlockEntity.tinker;

import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.smeltery.block.entity.component.DuctBlockEntity;

public class CtiDuctBlockEntity extends DuctBlockEntity {
    public CtiDuctBlockEntity(BlockPos pos, BlockState state) {
        super(CtiBlockEntityType.DUCT.get(), pos, state);
    }
}
