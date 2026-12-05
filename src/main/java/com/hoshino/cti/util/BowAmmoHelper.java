package com.hoshino.cti.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.items.ItemHandlerHelper;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.BowAmmoModifierHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.TinkerModifiers;

import java.util.function.Predicate;

/**
 * 修正版的匠魂找箭逻辑，由 Mixin 替换匠魂弓与弩对 {@link BowAmmoModifierHook#findAmmo(IToolStackView, ItemStack, Player, Predicate)} 的调用。
 * <p>
 * 匠魂 3.8.4 的多重射击补箭循环有两处缺陷：
 * <ul>
 *     <li>词条在循环中提供弹药时只调用 shrinkAmmo，不把弹药计入结果。etsh 系列词条默认返回标准弹药，
 *     于是背包里的同类箭被一组组吞掉；而 shrinkAmmo 不扣弹药的词条(星辰箭有充能、法力射击、超通量、通量射击等)
 *     每轮都返回同一组弹药，循环永不结束，服务端卡死。</li>
 *     <li>"整组消耗"的判断写反：所需数量不超过这组箭时整组吞掉并全部计入(一次射出几十支)，
 *     超过时反而按所需数量计入(白给不存在的箭)。</li>
 * </ul>
 * 其余流程(首轮查找、创造模式、客户端处理)与匠魂原实现一致。
 */
public final class BowAmmoHelper {
    private BowAmmoHelper() {
    }

    public static ItemStack findAmmo(IToolStackView tool, ItemStack bow, Player player, Predicate<ItemStack> predicate) {
        int projectilesDesired = 1 + (2 * tool.getModifierLevel(TinkerModifiers.multishot.getId()));
        // 客户端按创造模式处理，无需在客户端扣除物品
        boolean creative = player.getAbilities().instabuild || player.level.isClientSide;

        // 首轮：确定要使用的弹药种类
        ItemStack standardAmmo = player.getProjectile(bow);
        ItemStack resultStack = ItemStack.EMPTY;
        for (ModifierEntry entry : tool.getModifierList()) {
            BowAmmoModifierHook hook = entry.getHook(ModifierHooks.BOW_AMMO);
            ItemStack ammo = hook.findAmmo(tool, entry, player, standardAmmo, predicate);
            if (!ammo.isEmpty()) {
                if (creative) {
                    return ItemHandlerHelper.copyStackWithSize(ammo, projectilesDesired);
                }
                resultStack = ItemHandlerHelper.copyStackWithSize(ammo, Math.min(projectilesDesired, ammo.getCount()));
                hook.shrinkAmmo(tool, entry, player, ammo, resultStack.getCount());
                break;
            }
        }

        // 没有词条提供弹药，使用背包中的标准弹药
        if (resultStack.isEmpty()) {
            if (standardAmmo.isEmpty()) {
                return ItemStack.EMPTY;
            }
            if (creative) {
                return ItemHandlerHelper.copyStackWithSize(standardAmmo, projectilesDesired);
            }
            resultStack = standardAmmo.split(projectilesDesired);
            if (standardAmmo.isEmpty()) {
                player.getInventory().removeItem(standardAmmo);
            }
        }

        if (resultStack.getCount() >= projectilesDesired || player.level.isClientSide) {
            return resultStack;
        }

        // 数量不足时继续补充同种弹药。每轮要么让结果至少增加 1，要么退出，循环必然结束
        ItemStack match = resultStack;
        Predicate<ItemStack> sameAmmo = stack -> ItemStack.isSameItemSameTags(stack, match);
        hasEnough:
        do {
            if (standardAmmo.isEmpty()) {
                standardAmmo = findMatchingAmmo(bow, player, sameAmmo);
            }
            int needed = projectilesDesired - resultStack.getCount();
            for (ModifierEntry entry : tool.getModifierList()) {
                BowAmmoModifierHook hook = entry.getHook(ModifierHooks.BOW_AMMO);
                ItemStack ammo = hook.findAmmo(tool, entry, player, standardAmmo, sameAmmo);
                // 忽略不按谓词返回其他种类弹药的词条，避免把不同的箭混进同一组
                if (!ammo.isEmpty() && sameAmmo.test(ammo)) {
                    int gained = Math.min(needed, ammo.getCount());
                    hook.shrinkAmmo(tool, entry, player, ammo, gained);
                    resultStack.grow(gained);
                    continue hasEnough;
                }
            }
            if (standardAmmo.isEmpty()) {
                break;
            }
            if (needed >= standardAmmo.getCount()) {
                // 这组不够或刚好够：整组取走
                resultStack.grow(standardAmmo.getCount());
                player.getInventory().removeItem(standardAmmo);
                standardAmmo = ItemStack.EMPTY;
            } else {
                // 这组有富余：只取所需数量
                standardAmmo.shrink(needed);
                resultStack.grow(needed);
                break;
            }
        } while (resultStack.getCount() < projectilesDesired);

        return resultStack;
    }

    /** 同匠魂 BowAmmoModifierHook#findMatchingAmmo(私有方法)：先查双手，再查背包 */
    private static ItemStack findMatchingAmmo(ItemStack bow, LivingEntity living, Predicate<ItemStack> predicate) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = living.getItemInHand(hand);
            if (stack != bow && predicate.test(stack)) {
                return ForgeHooks.getProjectile(living, bow, stack);
            }
        }
        if (living instanceof Player player) {
            Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty() && predicate.test(stack)) {
                    return ForgeHooks.getProjectile(player, bow, stack);
                }
            }
        }
        return ItemStack.EMPTY;
    }
}
