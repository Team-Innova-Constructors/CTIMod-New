package com.hoshino.cti.Blocks.BlockEntity.tinker.caster;

import com.hoshino.cti.register.CtiBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.smeltery.block.component.SearedTankBlock;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.HeatingStructureMultiblock;

/**
 * 铸造炉的多方块结构检测
 * 炉壁由硅碳砖/硅碳玻璃/硅碳储罐/硅碳排液孔/约束硅碳排液孔/硅碳疏导孔/硅碳滑槽/硅碳物品端口构成;
 * 硅碳物品端口可以放置在炉子的面、棱和角;
 * 冷却单元只能放置在炉子的内部空间中,作为合法的内部方块参与结构
 */
public class BatchedCasterMultiblock extends HeatingStructureMultiblock<BatchedCasterControllerBlockEntity> {
    public BatchedCasterMultiblock(BatchedCasterControllerBlockEntity parent) {
        // 需要封顶的常规方形炉子(有地板/有棱框/有顶盖)
        super(parent, true, true, true);
    }

    /** 是否为冷却单元 */
    public static boolean isCoolingUnit(Block block) {
        return block == CtiBlock.HEPATIZON_COOLING_UNIT.get() || block == CtiBlock.ZIRCONIUM_COOLING_UNIT.get();
    }

    /** 是否为冷却单元 */
    public static boolean isCoolingUnit(BlockState state) {
        return isCoolingUnit(state.getBlock());
    }

    @Override
    public boolean isInnerBlock(Level world, BlockPos pos) {
        // 内部空间允许空气或冷却单元
        return super.isInnerBlock(world, pos) || isCoolingUnit(world.getBlockState(pos));
    }

    @Override
    protected boolean isValidBlock(Block block) {
        // 控制器、炉壁/地板/储罐,以及位于内部空间的冷却单元
        return block == CtiBlock.BATCHED_CASTER_CONTROLLER.get()
                || isValidWall(block) || isValidFloor(block) || isValidTank(block)
                || isCoolingUnit(block);
    }

    @Override
    protected boolean isValidFloor(Block block) {
        return block == CtiBlock.SILICATED_BRICK.get() || block == CtiBlock.SILICATED_ITEM_OUTPUT.get();
    }

    @Override
    protected boolean isValidTank(Block block) {
        return block == CtiBlock.SILICATED_TANK.get(SearedTankBlock.TankType.FUEL_GAUGE)
                || block == CtiBlock.SILICATED_TANK.get(SearedTankBlock.TankType.INGOT_GAUGE);
    }

    @Override
    protected boolean isValidWall(Block block) {
        return isValidTank(block)
                || block == CtiBlock.SILICATED_BRICK.get()
                || block == CtiBlock.SILICATED_GLASS.get()
                || block == CtiBlock.SILICATED_DRAIN.get()
                || block == CtiBlock.CONSTRAINED_SILICATED_DRAIN.get()
                || block == CtiBlock.SILICATED_DUCT.get()
                || block == CtiBlock.SILICATED_CHUTE.get()
                || block == CtiBlock.SILICATED_ITEM_OUTPUT.get();
    }
}
