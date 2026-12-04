package com.hoshino.cti.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityAccessor {
    @Invoker("markHurt")
    void markHurt();

    @Invoker("reapplyPosition")
    void reapplyPosition();

    @Accessor(value = "persistentData", remap = false)
    @Nullable
    CompoundTag cti$getRawPersistentData();
}
