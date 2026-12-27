package com.hoshino.cti.Event;

import cofh.core.item.IAugmentItem;
import cofh.thermal.lib.item.AugmentItem;
import com.hoshino.cti.Cti;
import com.hoshino.cti.Items.SlimeCanItem;
import com.hoshino.cti.client.cache.ExposedDelay;
import com.marth7th.solidarytinker.register.SolidarytinkerItem;
import com.xiaoyue.tinkers_ingenuity.register.TIItems;
import dev.xkmc.l2complements.init.registrate.LCItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.item.IModifiable;

import java.util.List;

import static com.hoshino.cti.util.CommonUtil.TAG_MACHINE_PARALLEL;

@Mod.EventBusSubscriber(modid = Cti.MOD_ID)
public class PlayerLocalEvent {

    @Mod.EventBusSubscriber(modid = Cti.MOD_ID, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void addToolTip(ItemTooltipEvent event) {
            if (event.getItemStack().is(TIItems.STAR_ALLOY_INGOT.get())) {
                TooltipKey key = SafeClientAccess.getTooltipKey();
                if (key == TooltipKey.SHIFT) {
                    List.of(
                            Component.literal("太阳的诅咒已被消除，昼夜更替已得到恢复。").withStyle(ChatFormatting.AQUA),
                            Component.literal("于失而复得的夜晚，向神明献上来自异域的供品，等待群星的回应。").withStyle(ChatFormatting.DARK_AQUA),
                            Component.translatable("etshtinker.item.tooltip.special").withStyle(ChatFormatting.LIGHT_PURPLE),
                            Component.translatable("etshtinker.item.tooltip.special2").withStyle(ChatFormatting.YELLOW),
                            Component.translatable("etshtinker.item.tooltip.special3").withStyle(ChatFormatting.GOLD)
                    ).forEach(c -> event.getToolTip().add(c));
                } else {
                    event.getToolTip().add(Component.translatable("etshtinker.item.tooltip.shift").withStyle(ChatFormatting.YELLOW));
                }
            }
            if (event.getItemStack().getItem() instanceof IAugmentItem augmentItem) {
                var data = augmentItem.getAugmentData(event.getItemStack());
                if (data != null && data.contains(TAG_MACHINE_PARALLEL))
                    event.getToolTip().add(Component.literal("不要在机器与pipez管道相连时更换此组件，否则会导致崩溃！").withStyle(ChatFormatting.RED));
            }
            var item = event.getItemStack().getItem();
            var player = event.getEntity();
            if (player != null) {
                var osV = SlimeCanItem.getOverslimeValues(player.level);
                if (osV.containsKey(item))
                    event.getToolTip().add(Component.translatable("info.cti.overslime_value").append("§a" + osV.get(item)));
            }
            var id = ForgeRegistries.ITEMS.getKey(item);
            if (id != null && id.getNamespace().equals("immersiveengineering")) {
                var path = id.getPath();
                if (path.contains("standard"))
                    event.getToolTip().add(Component.literal("标准型").withStyle(style -> style.withColor(0x00FF9A)));
                if (path.contains("grate_top"))
                    event.getToolTip().add(Component.literal("格栅顶").withStyle(style -> style.withColor(0x00FF9A)));
                if (path.contains("wooden_top"))
                    event.getToolTip().add(Component.literal("木制顶").withStyle(style -> style.withColor(0x00FF9A)));
            }
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void addToolTipLowest(ItemTooltipEvent event) {
            if (event.getToolTip().size() > 1) {
                if (event.getItemStack().is(LCItems.SPACE_SHARD.get())) {
                    event.getToolTip().set(1, Component.translatable("info.cti.space_shard").withStyle(ChatFormatting.GRAY));
                } else if (event.getItemStack().is(LCItems.EXPLOSION_SHARD.get())) {
                    event.getToolTip().set(1, Component.translatable("info.cti.explosion_shard").withStyle(ChatFormatting.GRAY));
                }
            }
        }

        @SubscribeEvent
        public static void playerExposedTick(TickEvent.PlayerTickEvent event) {
            if (event.side.isServer() || event.phase == TickEvent.Phase.START) return;
            if (event.player != SafeClientAccess.getPlayer()) return;
            if (ExposedDelay.getExposedTick() > 0) {
                ExposedDelay.setExposedTick(ExposedDelay.getExposedTick() - 1);
            }
        }
    }

    //禁用除了电棍和盾牌以外副手匠魂武器在主手有别的武器时使用
    @SubscribeEvent
    public static void onPlayerUse(LivingEntityUseItemEvent.Start event){
        var entity = event.getEntity();
        var mainHandItem = entity.getMainHandItem();
        var offHandItem = entity.getItemInHand(InteractionHand.OFF_HAND);
        if (entity instanceof Player&&event.getItem()==offHandItem&&mainHandItem.getItem() instanceof IModifiable&&offHandItem.getItem() instanceof IModifiable){
            if (offHandItem.is(TinkerTags.Items.SHIELDS)||offHandItem.is(SolidarytinkerItem.ElectricBatons.get())||offHandItem.is(SolidarytinkerItem.trident.get()))
                return;
            event.setCanceled(true);
        }
    }
}
