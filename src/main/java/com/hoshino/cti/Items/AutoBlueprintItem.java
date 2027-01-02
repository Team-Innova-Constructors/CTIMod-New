package com.hoshino.cti.Items;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.items.EngineersBlueprintItem;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 自动化工程师装配台(AutoWorkbenchBlockEntity)专用蓝图
 * <p>
 * 与普通工程师蓝图共用 "blueprint" NBT标签以及IE的蓝图配方系统(BlueprintCraftingRecipe):
 * <ul>
 *     <li>放入 自动化工程师装配台: 原生支持, 蓝图槽、Shift放入、配方选择、自动合成均无需额外处理</li>
 *     <li>放入 普通工程师装配台(ModWorkbench): 由 ModWorkbenchSlotMixin 拦截其蓝图槽的mayPlace, 直接拒绝</li>
 * </ul>
 * 配方内容待定, 后续添加配方时的用法:
 * <ol>
 *     <li>像普通IE蓝图配方一样添加数据包配方(data/&lt;namespace&gt;/recipes/blueprint/xxx.json, 指定category)</li>
 *     <li>在模组初始化时调用 {@link #registerAutoOnlyCategory(String)} 将该category注册为"自动化装配台专用"</li>
 * </ol>
 * 注册后: 本物品在创造模式物品栏中只会列出这些专用category;
 * 即使玩家通过指令/创造模式给普通工程师蓝图附上该category的NBT, 也同样无法在普通工程师装配台使用该配方。
 */
public class AutoBlueprintItem extends EngineersBlueprintItem
{
	private static final Set<String> AUTO_ONLY_CATEGORIES = new HashSet<>();

	public AutoBlueprintItem()
	{
		//EngineersBlueprintItem 只提供无参构造, 物品会进入IE的创造模式物品栏
		super();
	}

	/**
	 * 将一个蓝图category注册为"自动化装配台专用"
	 * 普通工程师蓝图即便带有该category的NBT, 也无法在普通工程师装配台使用
	 */
	public static void registerAutoOnlyCategory(String category)
	{
		if(category!=null&&!category.isEmpty())
			AUTO_ONLY_CATEGORIES.add(category);
	}

	public static boolean isCategoryAutoOnly(String category)
	{
		return category!=null&&!category.isEmpty()&&AUTO_ONLY_CATEGORIES.contains(category);
	}

	/**
	 * 该物品堆是否只允许被自动化工程师装配台使用
	 */
	public static boolean isAutoWorkbenchOnly(ItemStack stack)
	{
		if(stack.isEmpty())
			return false;
		if(stack.getItem() instanceof AutoBlueprintItem)
			return true;
		return stack.getItem() instanceof EngineersBlueprintItem&&isCategoryAutoOnly(getCategory(stack));
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> list, TooltipFlag flag)
	{
		super.appendHoverText(stack, world, list, flag);
		list.add(Component.translatable("cti.tooltip.item.auto_blueprint.only_auto").withStyle(ChatFormatting.GOLD));
	}

	@Override
	public void fillItemCategory(CreativeModeTab tab, NonNullList<ItemStack> list)
	{
		final Level level = ImmersiveEngineering.proxy.getClientWorld();
		if(!this.allowedIn(tab)||level==null)
			return;
		for(String key : BlueprintCraftingRecipe.getCategoriesWithRecipes(level))
		{
			if(!isCategoryAutoOnly(key))
				continue;
			ItemStack stack = new ItemStack(this);
			ItemNBTHelper.putString(stack, "blueprint", key);
			list.add(stack);
		}
	}
}
