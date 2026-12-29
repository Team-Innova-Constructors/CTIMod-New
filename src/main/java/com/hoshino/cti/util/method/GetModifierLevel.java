package com.hoshino.cti.util.method;

import com.xiaoyue.tinkers_ingenuity.register.TIItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.Tag;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import top.theillusivec4.curios.api.CuriosApi;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


public class GetModifierLevel {
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = EquipmentSlot.values();

    // 匠魂受伤 Hook 按装备槽顺序调用。整套只生效一次的词条仅由首个未损坏的装备处理。
    public static boolean isFirstModifierSlot(EquipmentContext context, EquipmentSlot slot, Modifier modifier) {
        for (EquipmentSlot previous : EQUIPMENT_SLOTS) {
            if (previous == slot) return true;
            var tool = context.getToolInSlot(previous);
            if (tool != null && !tool.isBroken() && tool.getModifierLevel(modifier) > 0) return false;
        }
        return false;
    }

    public static int getSlotModifierLevel(LivingEntity entity, ModifierId modifierId, EquipmentSlot slot) {
        return entity instanceof Player ? getIntactLevel(entity.getItemBySlot(slot), modifierId) : 0;
    }

    private static int getIntactLevel(ItemStack stack, ModifierId modifierId) {
        return ToolDamageUtil.isBroken(stack) ? 0 : ModifierUtil.getModifierLevel(stack, modifierId);
    }

    public static int getEachHandsTotalModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return getSlotModifierLevel(entity, modifierId, EquipmentSlot.MAINHAND)
                + getSlotModifierLevel(entity, modifierId, EquipmentSlot.OFFHAND);
    }

    public static int getTotalHandsModifierLevelWithShield(LivingEntity entity, ModifierId modifierId) {
        if (!(entity instanceof Player)) return 0;
        ItemStack main = entity.getMainHandItem();
        ItemStack off = entity.getOffhandItem();
        return (main.is(TinkerTags.Items.SHIELDS) ? getIntactLevel(main, modifierId) : 0)
                + (off.is(TinkerTags.Items.SHIELDS) ? getIntactLevel(off, modifierId) : 0);
    }

    public static boolean handsHaveModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return getSlotModifierLevel(entity, modifierId, EquipmentSlot.MAINHAND) > 0
                || getSlotModifierLevel(entity, modifierId, EquipmentSlot.OFFHAND) > 0;
    }

    public static boolean inventoryHasThisModifier(LivingEntity entity, ModifierId modifierId) {
        return entity instanceof Player player && hasModifier(player.getInventory().items, modifierId);
    }

    public static boolean armorHasModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return entity instanceof Player player && hasModifier(player.getInventory().armor, modifierId);
    }

    private static boolean hasModifier(List<ItemStack> stacks, ModifierId modifierId) {
        for (ItemStack stack : stacks) {
            if (ModifierUtil.getModifierLevel(stack, modifierId) > 0) return true;
        }
        return false;
    }

    public static int getTotalArmorModifierlevel(LivingEntity entity, ModifierId modifierId) {
        int total = 0;
        if (entity instanceof Player player) {
            for (ItemStack stack : player.getInventory().armor) {
                total += ModifierUtil.getModifierLevel(stack, modifierId);
            }
        }
        return total;
    }

    public static int getAllSlotModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return getTotalArmorModifierlevel(entity, modifierId) + getEachHandsTotalModifierLevel(entity, modifierId);
    }

    public static boolean eachArmorHasModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return getSlotModifierLevel(entity, modifierId, EquipmentSlot.HEAD) > 0
                && getSlotModifierLevel(entity, modifierId, EquipmentSlot.CHEST) > 0
                && getSlotModifierLevel(entity, modifierId, EquipmentSlot.LEGS) > 0
                && getSlotModifierLevel(entity, modifierId, EquipmentSlot.FEET) > 0;
    }

    public static boolean equipHasModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return armorHasModifierLevel(entity, modifierId) || handsHaveModifierLevel(entity, modifierId);
    }

    // Match ModifierUtil's stored levels in one pass when checking several IDs together.
    public static boolean equipHasAnyModifier(Player player, Set<String> ids) {
        for (ItemStack armor : player.getInventory().armor) {
            if (hasAnyModifier(armor, ids)) return true;
        }
        ItemStack main = player.getMainHandItem();
        if (!ToolDamageUtil.isBroken(main) && hasAnyModifier(main, ids)) return true;
        ItemStack off = player.getOffhandItem();
        return !ToolDamageUtil.isBroken(off) && hasAnyModifier(off, ids);
    }

    private static boolean hasAnyModifier(ItemStack stack, Set<String> ids) {
        var tag = stack.getTag();
        if (tag == null || stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) return false;
        var entries = tag.getList(ToolStack.TAG_MODIFIERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            var entry = entries.getCompound(i);
            if (ids.contains(entry.getString(ModifierEntry.TAG_MODIFIER)) && entry.getInt(ModifierEntry.TAG_LEVEL) > 0) {
                return true;
            }
        }
        return false;
    }

    public static List<Modifier> getCurioModifierInstanceList(Player player, ModifierId modifier) {
        List<Modifier> result = new ArrayList<>();
        var handler = CuriosApi.getCuriosHelper().getCuriosHandler(player).orElse(null);
        if (handler == null) return result;
        for (ICurioStacksHandler curios : handler.getCurios().values()) {
            var stacks = curios.getStacks();
            for (int i = 0; i < curios.getSlots(); i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (!stack.isEmpty() && stack.is(TinkerTags.Items.MODIFIABLE)) {
                    result.add(ToolStack.from(stack).getModifier(modifier).getModifier());
                }
            }
        }
        return result;
    }

    public static int curioModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return ringLevel(entity, modifierId, false);
    }

    public static boolean curioHasModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return ringLevel(entity, modifierId, true) > 0;
    }

    private static int ringLevel(LivingEntity entity, ModifierId modifierId, boolean firstMatch) {
        if (!(entity instanceof Player player)) return 0;
        var handler = CuriosApi.getCuriosHelper().getCuriosHandler(player).orElse(null);
        if (handler == null) return 0;
        int total = 0;
        var ring = TIItems.TINKER_RING.get();
        for (ICurioStacksHandler curios : handler.getCurios().values()) {
            var stacks = curios.getStacks();
            for (int i = 0; i < curios.getSlots(); i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (!stack.is(ring)) continue;
                total += ModifierUtil.getModifierLevel(stack, modifierId);
                if (firstMatch && total > 0) return total;
            }
        }
        return total;
    }
}
