package com.hoshino.cti.mixin.TconMixin;

import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/**
 * 修复匠魂工具流体槽在为空时充装会原地篡改调用方 FluidStack 数量的问题。
 * <p>
 * TankModule#fill 在工具为空时直接将调用方传入的 resource 交给 ToolTankHelper#setFluid，
 * 而 setFluid 在 fluid.getAmount() > capacity 时原地调用 fluid.setAmount(capacity)，
 * 违反了 IFluidHandler#fill 不得修改入参 FluidStack 的契约，导致 Mekanism 流体储罐内部的
 * stored 流体栈被直接截断并在后续扣减中被整罐清空。
 */
@Mixin(value = ToolTankHelper.class, remap = false)
public abstract class ToolTankHelperMixin {

    @Shadow
    public abstract int getCapacity(IToolStackView tool);

    @ModifyVariable(
            method = "setFluid(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lnet/minecraftforge/fluids/FluidStack;)Lnet/minecraftforge/fluids/FluidStack;",
            at = @At("HEAD"),
            argsOnly = true,
            require = 1
    )
    private FluidStack cti$copyBeforeClamp(FluidStack fluid, IToolStackView tool) {
        if (fluid.isEmpty()) {
            return fluid;
        }
        int capacity = this.getCapacity(tool);
        if (capacity <= 0) {
            return FluidStack.EMPTY;
        }
        if (fluid.getAmount() > capacity) {
            return new FluidStack(fluid, capacity);
        }
        return fluid;
    }
}
