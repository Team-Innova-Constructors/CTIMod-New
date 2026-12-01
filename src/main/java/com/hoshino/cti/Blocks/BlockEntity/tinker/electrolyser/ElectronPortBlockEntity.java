package com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser;

import com.hoshino.cti.Capabilitiess.IElectronAcceptor;
import com.hoshino.cti.Capabilitiess.ctiCapabilities;
import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.LazyOptional;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryInputOutputBlockEntity;

/**
 * 硅碳电子传导孔
 * 只能安装在电解炉结构的侧面;负责代理电解炉阳极控制器接受电子(原理类似排液孔代理流体)
 */
public class ElectronPortBlockEntity extends SmelteryInputOutputBlockEntity<IElectronAcceptor> {
    public ElectronPortBlockEntity(BlockPos pos, BlockState state) {
        this(CtiBlockEntityType.ELECTRON_PORT.get(), pos, state);
    }

    protected ElectronPortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, ctiCapabilities.ELECTRON_ACCEPTOR, (count, simulate) -> 0);
    }

    @Override
    protected LazyOptional<IElectronAcceptor> getCapability(BlockEntity parent) {
        // 仅阳极炉的控制器提供电子接受能力
        if (parent instanceof ElectrolyserControllerBlockEntity controller && controller.getSide().isAnode()) {
            LazyOptional<IElectronAcceptor> handler = controller.getElectronAcceptorCapability();
            if (handler.isPresent()) {
                handler.addListener(listener);
                return LazyOptional.of(() -> handler.orElse(emptyInstance));
            }
        }
        return LazyOptional.empty();
    }
}
