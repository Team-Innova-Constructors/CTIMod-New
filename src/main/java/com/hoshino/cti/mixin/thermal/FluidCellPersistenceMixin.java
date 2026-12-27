package com.hoshino.cti.mixin.thermal;

import cofh.lib.fluid.FluidStorageCoFH;
import cofh.thermal.core.block.entity.storage.FluidCellBlockEntity;
import cofh.thermal.lib.block.entity.StorageCellBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;

@Mixin(value = FluidCellBlockEntity.class, remap = false)
public abstract class FluidCellPersistenceMixin extends StorageCellBlockEntity {
    @Shadow protected FluidStorageCoFH fluidStorage;

    protected FluidCellPersistenceMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void finalizeAttributes(Map<Enchantment, Integer> enchantments) {
        // Thermal clamps the existing stack before Thermal Parallel expands the tank.
        // Both capacity calculations finish inside the parent call.
        FluidStack fluid = fluidStorage.getFluidStack();
        int before = fluid.getAmount();
        boolean creative = fluidStorage.isCreative();

        super.finalizeAttributes(enchantments);

        if (creative || fluidStorage.isCreative() || fluid != fluidStorage.getFluidStack()) return;
        int retained = Math.min(before, fluidStorage.getCapacity());
        if (retained > fluid.getAmount()) {
            fluid.setAmount(retained);
        }
    }
}
