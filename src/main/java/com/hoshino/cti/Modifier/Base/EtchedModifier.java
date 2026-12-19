package com.hoshino.cti.Modifier.Base;

import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.CommonUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierTraitHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ValidateModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.ArrayList;
import java.util.List;


public class EtchedModifier extends NoLevelsModifier implements ModifierTraitHook, ValidateModifierHook {
    private static final List<ModifierId> BLOCKED_TRAITS = new ArrayList<>(List.of(
            new ModifierId("cti:omnipotent")
    ));

    /**
     * 该特性是否禁止被刻印。
     */
    public static boolean isBlockedTrait(ModifierId id) {
        return BLOCKED_TRAITS.contains(id);
    }

    /**
     * 过滤掉不允许刻印的特性。
     */
    public static List<ModifierEntry> filterBlockedTraits(List<ModifierEntry> traits) {
        if (traits.isEmpty()) {
            return traits;
        }
        List<ModifierEntry> filtered = new ArrayList<>(traits.size());
        for (ModifierEntry entry : traits) {
            if (!isBlockedTrait(entry.getId())) {
                filtered.add(entry);
            }
        }
        return filtered;
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE - 10;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MODIFIER_TRAITS);
        hookBuilder.addHook(this, ModifierHooks.VALIDATE);
    }

    @Override
    public void addTraits(IToolContext context, ModifierEntry modifier, TraitBuilder builder, boolean firstEncounter) {
        var part = ItemStack.of(context.getPersistentData().getCompound(getId()));
        if (!part.isEmpty() && firstEncounter) {
            builder.add(filterBlockedTraits(CommonUtil.getModifiersFromPart(part)));
        }
    }

    @Override
    public @Nullable Component validate(IToolStackView tool, ModifierEntry modifier) {
        var part = ItemStack.of(tool.getPersistentData().getCompound(getId()));
        if (!part.isEmpty()) {
            for (ModifierEntry trait : CommonUtil.getModifiersFromPart(part)) {
                if (isBlockedTrait(trait.getId())) {
                    return Component.literal("无法刻印：部件特性「").append(trait.getDisplayName()).append("」被列入刻印黑名单");
                }
            }
        }
        if (isLimitedEtch(modifier.getId())) {
            if (modifier.getLevel() > 1) {
                return Component.literal("刻印同时只能存在一个");
            }
            for (ModifierEntry entry : tool.getModifiers().getModifiers()) {
                if (entry.getId().equals(modifier.getId())) {
                    continue;
                }
                if (isLimitedEtch(entry.getId())) {
                    return Component.literal("刻印同时只能存在一个");
                }
            }
        }
        return null;
    }

    private static boolean isLimitedEtch(ModifierId id) {
        return id.equals(CtiModifiers.GLORY_ETCH.getId())
                || id.equals(CtiModifiers.GOBBER_ETCH_I.getId())
                || id.equals(CtiModifiers.GOBBER_ETCH_II.getId())
                || id.equals(CtiModifiers.GOBBER_ETCH_III.getId());
    }

    @Override
    public @NotNull Component getDisplayName(IToolStackView tool, ModifierEntry entry) {
        var part = ItemStack.of(tool.getPersistentData().getCompound(getId()));
        if (part.isEmpty()) return super.getDisplayName().copy().append(" 刻失败");
        return super.getDisplayName().copy().append("  刻印物:").append(part.getDisplayName());
    }
}
