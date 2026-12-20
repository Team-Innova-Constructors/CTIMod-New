package com.hoshino.cti.mixin.TIMixin;

import com.c2h6s.etshtinker.Modifiers.modifiers.etshmodifierfluxed;
import com.c2h6s.etshtinker.init.etshtinkerToolStats;
import com.hoshino.cti.Entity.Projectiles.LaserGunLaserEntity;
import com.hoshino.cti.Modifier.genre.elemental.radiance.SpecialInteractHook;
import com.hoshino.cti.register.CtiEntity;
import com.xiaoyue.tinkers_ingenuity.content.capability.EnergyCapability;
import com.xiaoyue.tinkers_ingenuity.content.library.tools.TIToolStats;
import com.xiaoyue.tinkers_ingenuity.content.tools.item.LaserGun;
import com.xiaoyue.tinkers_ingenuity.register.TIItems;
import com.xiaoyue.tinkers_ingenuity.utils.ItemUtils;
import com.xiaoyue.tinkers_ingenuity.utils.TooltipUtils;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.helper.TooltipBuilder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.List;

@Mixin(value = LaserGun.class,remap = false)
public class LaserGunMixin {
    /**
     * @author
     * @reason
     */
    @Overwrite
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        ToolStack tool = ToolStack.from(itemStack);
        if (!tool.isBroken() && !level.isClientSide&& etshmodifierfluxed.removeEnergy(tool,2500,true,true)) {
            SpecialInteractHook.beforeFinishAll(tool,player);
            float range = ConditionalStatModifierHook.getModifiedStat(tool, player, TIToolStats.LASER_RANGE);
            float cooldown = ConditionalStatModifierHook.getModifiedStat(tool, player, etshtinkerToolStats.COOLDOWN, (Float)tool.getStats().get(TIToolStats.COOLDOWN) * 20.0F);
            float damage = (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE)*(1+tool.getStats().get(etshtinkerToolStats.DAMAGEMULTIPLIER)));
            LaserGunLaserEntity laser = new LaserGunLaserEntity(CtiEntity.LASER_GUN_LASER.get(),level);
            laser.damage =damage;
            laser.tool = tool;
            laser.setOwner(player);
            laser.setDataLength(range+0.5f);
            laser.setDeltaMovement(player.getLookAngle());
            laser.setPos(player.getEyePosition());
            level.addFreshEntity(laser);
            ToolDamageUtil.damageAnimated(tool, 1, player, hand);
            etshmodifierfluxed.removeEnergy(tool,2500,false,true);
            ItemUtils.addCooldown(player, TIItems.LASER_GUN.get(), Math.round(cooldown));
            player.level.playSound(null,player, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("cataclysm:harbinger_laser")), SoundSource.PLAYERS,0.3f,1);
            SpecialInteractHook.afterFinishAll(tool,player);
            return InteractionResultHolder.consume(itemStack);
        }

        return InteractionResultHolder.fail(itemStack);
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    public List<Component> getLaserGunStats(IToolStackView tool, @Nullable Player player, List<Component> tooltips, TooltipKey key, TooltipFlag tooltipFlag) {
        TooltipBuilder builder = new TooltipBuilder(tool, tooltips);
        if (tool.hasTag(TinkerTags.Items.DURABILITY)) {
            builder.addDurability();
        }

        if (tool.hasTag(TinkerTags.Items.MELEE)) {
            builder.add(ToolStats.ATTACK_DAMAGE);
        }

        TooltipUtils.addToolStatTooltip(builder, tool, TIToolStats.LASER_RANGE);
        TooltipUtils.addToolStatTooltip(builder, tool, etshtinkerToolStats.COOLDOWN);
        builder.addAllFreeSlots();

        for(ModifierEntry entry : tool.getModifierList()) {
            entry.getHook(ModifierHooks.TOOLTIP).addTooltip(tool, entry, player, tooltips, key, tooltipFlag);
        }

        return tooltips;
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    public UseAnim m_6164_(ItemStack itemStack) {
        return UseAnim.BOW;
    }
}
