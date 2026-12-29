package com.hoshino.cti.mixin.L2;

import dev.xkmc.l2hostility.content.traits.base.SelfEffectTrait;
import dev.xkmc.l2hostility.content.traits.common.InvisibleTrait;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = SelfEffectTrait.class, remap = false)
public abstract class InvisibleTooltipMixin {
    // L2 的自身药水词条只显示效果名，额外保留资源包提供的隐身闪避说明。
    @Inject(method = "addDetail", at = @At("TAIL"))
    private void cti$appendDodgeDetails(List<Component> lines, CallbackInfo ci) {
        if (!((Object) this instanceof InvisibleTrait)) return;
        String key = "trait.l2hostility.invisible.desc";
        if (I18n.exists(key)) {
            lines.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
    }
}
