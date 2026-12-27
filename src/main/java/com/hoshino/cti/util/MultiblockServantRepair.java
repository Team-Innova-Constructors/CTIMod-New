package com.hoshino.cti.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.common.multiblock.IMasterLogic;
import slimeknights.tconstruct.common.multiblock.IServantLogic;
import slimeknights.tconstruct.smeltery.block.component.SearedBlock;

/**
 * 匠魂多方块主从绑定的维护工具
 * <p>
 * 匠魂的绑定流程有一个隐含假设:成型结构内的位置不会被原位替换成另一个合法结构方块。
 * 一旦发生原位替换(交换类工具、同tick内的破坏与放置等),{@code shouldUpdate} 对"合法方块→合法方块"的变化
 * 不触发结构重检;而新方块实体所在位置仍在旧结构中,会被 {@code assignMaster} 的
 * {@code shouldUpdate = pos -> !oldStructure.contains(pos)} 跳过,永远不会被 {@code setPotentialMaster} 绑定。
 * 表现为接口方块(排液孔/疏导孔/滑槽/电荷传导孔/物品端口等)与控制器"解绑",代理能力失效、
 * IN_STRUCTURE 状态停留在 false,且此后该位置的变动再也通知不到控制器。
 * 这里按 {@code MultiblockStructureData#updateMaster} 的公开逻辑对单个位置做补偿:
 * 认领无主从属并纠正 IN_STRUCTURE 状态,由主控在遍历自身结构位置时定期调用。
 */
public final class MultiblockServantRepair {
    /** 推荐的结构维护间隔(tick),即5秒 */
    public static final int MAINTENANCE_INTERVAL = 100;

    private MultiblockServantRepair() {}

    /**
     * 修复结构位置上的从属绑定:无主的从属方块实体重新认领给主控,并把 IN_STRUCTURE 方块状态置回 true。
     * 与匠魂 {@code MultiblockStructureData#updateMaster} 的绑定逻辑一致,
     * 对已绑定的从属(无论绑定给谁)无副作用,不会抢占其它控制器的从属。
     * 只应由主控对已确认在自己结构数据内的位置调用
     * @param level   世界
     * @param pos     结构内的位置(可为forEachContained传入的可变坐标)
     * @param master  多方块主控
     */
    public static void repairBinding(Level level, BlockPos pos, IMasterLogic master) {
        BlockState state = level.getBlockState(pos);
        if (state.hasProperty(SearedBlock.IN_STRUCTURE) && !state.getValue(SearedBlock.IN_STRUCTURE)) {
            level.setBlock(pos, state.setValue(SearedBlock.IN_STRUCTURE, true), Block.UPDATE_CLIENTS);
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof IServantLogic servant && servant.getMasterPos() == null) {
            servant.setPotentialMaster(master);
        }
    }
}
