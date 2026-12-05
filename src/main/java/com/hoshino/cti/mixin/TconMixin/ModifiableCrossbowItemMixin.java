package com.hoshino.cti.mixin.TconMixin;

import com.hoshino.cti.util.BowAmmoHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableCrossbowItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.function.Predicate;

/** 弩装填时改用修正版找箭逻辑，见 {@link BowAmmoHelper} */
@Mixin(ModifiableCrossbowItem.class)
public abstract class ModifiableCrossbowItemMixin {
    @Redirect(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lslimeknights/tconstruct/library/modifiers/hook/ranged/BowAmmoModifierHook;findAmmo(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Ljava/util/function/Predicate;)Lnet/minecraft/world/item/ItemStack;", remap = false))
    private ItemStack cti$findAmmoFixed(IToolStackView tool, ItemStack bow, Player player, Predicate<ItemStack> predicate) {
        return BowAmmoHelper.findAmmo(tool, bow, player, predicate);
    }
}
