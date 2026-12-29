package com.hoshino.cti.mixin.DamageLevel;

import com.hoshino.cti.util.Damage.TinkerProtection;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.modules.armor.ProtectionModule;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.text.DecimalFormat;
import java.util.List;

@Mixin(value = ProtectionModule.class, remap = false)
public abstract class ProtectionTooltipMixin {
    @Redirect(method = "addResistanceTooltip", require = 1, at = @At(value = "INVOKE",
            target = "Ljava/text/DecimalFormat;format(D)Ljava/lang/String;"))
    private static String cti$showDefenseLevel(DecimalFormat format, double value, IToolStackView tool,
                                               Modifier modifier, float amount, Player player, List<Component> tooltip) {
        String percent = format.format(value);
        int level = TinkerProtection.defenseLevel(modifier.getId());
        return level == 0 ? percent : percent + "[" + level + "]";
    }
}
