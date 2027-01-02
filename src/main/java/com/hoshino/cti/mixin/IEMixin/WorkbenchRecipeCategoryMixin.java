package com.hoshino.cti.mixin.IEMixin;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.compat.jei.workbench.WorkbenchRecipeCategory;
import com.hoshino.cti.Items.AutoBlueprintItem;
import com.hoshino.cti.register.CtiItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * JEI蓝图配方界面(WorkbenchRecipeCategory)中,
 * 将"自动化装配台专用"category的配方所需的蓝图显示为 自动化蓝图(cti:auto_blueprint),
 * 而不是普通工程师蓝图
 */
@Mixin(value = WorkbenchRecipeCategory.class, remap = false)
public abstract class WorkbenchRecipeCategoryMixin
{
	@Redirect(
			method = "setRecipe",
			at = @At(value = "INVOKE", target = "Lblusunrize/immersiveengineering/api/crafting/BlueprintCraftingRecipe;getTypedBlueprint(Ljava/lang/String;)Lnet/minecraft/world/item/ItemStack;"),
			remap = false
	)
	private ItemStack cti$displayAutoBlueprint(String category)
	{
		if(AutoBlueprintItem.isCategoryAutoOnly(category))
		{
			ItemStack stack = new ItemStack(CtiItem.auto_blueprint.get());
			ItemNBTHelper.putString(stack, "blueprint", category);
			return stack;
		}
		return BlueprintCraftingRecipe.getTypedBlueprint(category);
	}
}
