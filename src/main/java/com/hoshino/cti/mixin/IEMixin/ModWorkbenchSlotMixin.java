package com.hoshino.cti.mixin.IEMixin;

import blusunrize.immersiveengineering.common.gui.IESlot;
import com.hoshino.cti.Items.AutoBlueprintItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 普通工程师装配台(ModWorkbench)的蓝图槽(m_5857_ = Slot#mayPlace)
 * 拒绝 自动化装配台专用蓝图(AutoBlueprintItem)以及带有"专用category"NBT的普通蓝图,
 * 使其只能被 自动化工程师装配台(AutoWorkbenchBlockEntity)使用
 */
@Mixin(value = IESlot.ModWorkbench.class, remap = false)
public abstract class ModWorkbenchSlotMixin
{
	@Inject(method = "m_5857_", at = @At("HEAD"), cancellable = true)
	private void cti$rejectAutoBlueprint(ItemStack stack, CallbackInfoReturnable<Boolean> cir)
	{
		if(AutoBlueprintItem.isAutoWorkbenchOnly(stack))
			cir.setReturnValue(false);
	}
}
