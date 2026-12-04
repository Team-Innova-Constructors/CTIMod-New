package com.hoshino.cti.mixin.IAFMixin;

import com.github.alexthe666.iceandfire.entity.props.ChainProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.HashMap;

@Mixin(ChainProperties.class)
public class ChainPropertiesMixin {
    /**
     * @author EtSH_C2H6S
     * @reason 修复IAF获取列表元素时空指针，并移除可变CompoundTag作HashMap键导致的递归哈希与永久内存泄漏
     */
    @Overwrite(remap = false)
    private static ListTag getOrCreateChainData(CompoundTag entityData) {
        if (entityData != null && entityData.contains("ChainDataIaf", 9)) {
            return entityData.getList("ChainDataIaf", 10);
        }
        return new ListTag();
    }
}
