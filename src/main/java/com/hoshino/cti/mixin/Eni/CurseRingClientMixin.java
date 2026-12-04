package com.hoshino.cti.mixin.Eni;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.CursedRing;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.hoshino.cti.client.cache.SevenCurse;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(value = CursedRing.class, remap = false)
public abstract class CurseRingClientMixin extends ItemBaseCurio {
    @Shadow
    public static Omniconfig.PerhapsParameter painMultiplier;
    @Shadow
    public static Omniconfig.PerhapsParameter armorDebuff;
    @Shadow
    public static Omniconfig.PerhapsParameter monsterDamageDebuff;
    @Shadow
    public static Omniconfig.IntParameter lootingBonus;
    @Shadow
    public static Omniconfig.IntParameter fortuneBonus;
    @Shadow
    public static Omniconfig.PerhapsParameter experienceBonus;
    @Shadow
    public static Omniconfig.IntParameter enchantingBonus;
    @Shadow
    public static Omniconfig.BooleanParameter enableLore;

    /**
     * @author cti
     * @reason Display SevenCurse punish/resolute info in CursedRing tooltip on client
     */
    @Overwrite
    public void m_7373_(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing3");
            if (painMultiplier.getValue().asMultiplier() == (double) 2.0F) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing4");
            } else {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing4_alt", ChatFormatting.GOLD, painMultiplier + "%");
            }
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing5");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing6", ChatFormatting.GOLD, armorDebuff + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing7", ChatFormatting.GOLD, monsterDamageDebuff + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing8");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing9");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing10");
            var player = Minecraft.getInstance().player;
            if (player != null) {
                int time = SevenCurse.getPunishTime();
                int frequency = SevenCurse.getPunishFre();
                int resoluteTime = SevenCurse.getResoluteTime();
                var attackWeakValue = Math.round((1 - (1f / Math.max(frequency - 2, 1))) * 1000) / 10;
                var string1 = "当前你已经累计死亡" + (frequency) + "次";
                var string2 = "由于你的死亡,你受到的伤害额外增加" + Math.max((frequency - 3) * 0.5f * 100, 0) + "%,造成的伤害降低" + attackWeakValue + "%";
                var string3 = "在" + (time) + "秒后,会结束灵魂破碎对你的影响";
                var string7 = "灵魂破碎影响已结束，暂时的";

                var string4 = "当前坚毅层数为" + (resoluteTime) + "层,会减少受到的" + resoluteTime * 6 + "%" + "伤害";
                var string5 = "如果你死亡了会清除所有的坚毅层数!";
                long resoluteWait = 24000 - player.getLevel().getGameTime() % 24000;
                var string6 = "下一层坚毅层数续上倒计时" + resoluteWait;
                list.add(Component.literal(string1).withStyle(style -> style.withColor(0xff435c)));
                list.add(Component.literal(string2).withStyle(style -> style.withColor(0xff435c)));
                if (time > 0) {
                    list.add(Component.literal(string3).withStyle(style -> style.withColor(0xff435c)));
                } else {
                    list.add(Component.literal(string7).withStyle(style -> style.withColor(0xff435c)));
                }
                list.add(Component.literal(string4).withStyle(style -> style.withColor(0xffaa7f)));
                list.add(Component.literal(string5).withStyle(style -> style.withColor(0xffaa7f)));
                if (resoluteTime < 3) {
                    if (time > 0) {
                        list.add(Component.literal("在你的死亡惩罚结束前无法获得坚毅层数!").withStyle(style -> style.withColor(0xff435c)));
                    } else {
                        list.add(Component.literal(string6).withStyle(style -> style.withColor(0xffaa7f)));
                    }
                }
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing11");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing12", ChatFormatting.GOLD, lootingBonus.getValue() - 1 + resoluteTime);
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing13", ChatFormatting.GOLD, fortuneBonus.getValue() - 1 + resoluteTime);
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing14", ChatFormatting.GOLD, experienceBonus + "%");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing15", ChatFormatting.GOLD, enchantingBonus);
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing16");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing17");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing18");
            }
        } else {
            if (enableLore.getValue()) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore1");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore2");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore3");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore4");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore5");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore6");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore7");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            }

            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eternallyBound1");
            if (Minecraft.getInstance().player != null && SuperpositionHandler.canUnequipBoundRelics(Minecraft.getInstance().player)) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eternallyBound2_creative");
            } else {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eternallyBound2");
            }

            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }
}
