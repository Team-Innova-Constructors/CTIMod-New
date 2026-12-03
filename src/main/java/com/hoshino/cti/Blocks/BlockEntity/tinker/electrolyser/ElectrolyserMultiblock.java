package com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser;

import com.hoshino.cti.register.CtiBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.HeatingStructureMultiblock;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.MultiblockCuboid.CuboidSide;

/**
 * 电解炉(阴极/阳极)的多方块结构检测
 * 炉壁由硅碳砖/硅碳玻璃/硅碳排液孔/硅碳疏导孔/硅碳电子传导孔构成,
 * 硅碳电池作为能量储存方块绑定控制器(绑定方式同普通匠魂炉的燃料储罐)
 */
public class ElectrolyserMultiblock extends HeatingStructureMultiblock<ElectrolyserControllerBlockEntity> {
    public ElectrolyserMultiblock(ElectrolyserControllerBlockEntity parent) {
        // 需要封顶的常规方形炉子(有地板/有棱框/有顶盖)
        super(parent, true, true, true);
    }

    @Override
    protected boolean isValidBlock(Level world, BlockPos pos, CuboidSide side, boolean isFrame) {
        // 硅碳电子传导孔只能放置在侧面(不能在棱、角、顶、底)
        if (world.getBlockState(pos).getBlock() == CtiBlock.SILICATED_ELECTRON_PORT.get() && (isFrame || side != CuboidSide.WALL)) {
            return false;
        }
        return super.isValidBlock(world, pos, side, isFrame);
    }

    @Override
    protected boolean isValidBlock(Block block) {
        // 本结构的控制器自身或任意墙体/地板/电池方块
        return (block == CtiBlock.ELECTROLYSER_CATHODE_CONTROLLER.get() && parent.getSide().isCathode())
                || (block == CtiBlock.ELECTROLYSER_ANODE_CONTROLLER.get() && parent.getSide().isAnode())
                || isValidWall(block) || isValidFloor(block) || isValidTank(block);
    }

    @Override
    protected boolean isValidFloor(Block block) {
        return block == CtiBlock.SILICATED_BRICK.get();
    }

    @Override
    protected boolean isValidTank(Block block) {
        // 硅碳电池/强化硅碳电池均视作"储罐"位置,供控制器从中消耗能量
        return block == CtiBlock.SILICATED_ENERGY_STORAGE.get() || block == CtiBlock.REINFORCED_SILICATED_ENERGY_STORAGE.get();
    }

    @Override
    protected boolean isValidWall(Block block) {
        return block == CtiBlock.SILICATED_BRICK.get()
                || block == CtiBlock.SILICATED_GLASS.get()
                || block == CtiBlock.SILICATED_DRAIN.get()
                || block == CtiBlock.CONSTRAINED_SILICATED_DRAIN.get()
                || block == CtiBlock.SILICATED_DUCT.get()
                || block == CtiBlock.SILICATED_ELECTRON_PORT.get()
                || block == CtiBlock.SILICATED_CHUTE.get();
    }
}
