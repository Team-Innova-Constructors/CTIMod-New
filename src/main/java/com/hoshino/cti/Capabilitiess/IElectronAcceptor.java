package com.hoshino.cti.Capabilitiess;

import net.minecraftforge.common.capabilities.AutoRegisterCapability;

/**
 * 电子接受机制的基础接口
 * 实现方在 simulate=true 时只计算可接受的电子数量,不产生任何副作用
 */
@AutoRegisterCapability
public interface IElectronAcceptor {
    /**
     * 尝试接受电子
     * @param count    尝试接受的电子数量
     * @param simulate 为 true 时仅模拟,不执行电解
     * @return 实际接受(或模拟接受)的电子数量
     */
    int acceptElectrons(int count, boolean simulate);
}
