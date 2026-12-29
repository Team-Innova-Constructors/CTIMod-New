package com.hoshino.cti.Modifier.Contributors;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.hoshino.cti.register.CtiEffects;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import dev.xkmc.l2library.base.effects.EffectUtil;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Abelisures extends Modifier implements GeneralInteractionModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.GENERAL_INTERACT);
    }

    {
        MinecraftForge.EVENT_BUS.addListener(this::WhenEffectExpire);
        MinecraftForge.EVENT_BUS.addListener(this::DeathEvent);
    }

    private void DeathEvent(LivingDeathEvent event) {
        if (DamageSourceUtil.isBypassRespawn(event.getSource())) return;
        if (event.getEntity() instanceof Player player && !player.level.isClientSide && player.hasEffect(CtiEffects.Abel.get())) {
            player.setHealth(1);
            event.setCanceled(true);
        }
    }

    public @NotNull InteractionResult onToolUse(IToolStackView tool, ModifierEntry modifier, Player player, InteractionHand interactionHand, InteractionSource interactionSource) {
        if (interactionSource == InteractionSource.RIGHT_CLICK) {
            GeneralInteractionModifierHook.startUsing(tool, modifier.getId(), player, interactionHand);
            return InteractionResult.CONSUME;
        } else {
            return InteractionResult.PASS;
        }
    }

    private void WhenEffectExpire(MobEffectEvent.Expired event) {
        if (event.getEffectInstance().getEffect() == CtiEffects.Abel.get() && event.getEntity() instanceof ServerPlayer player) {
            LivingEntity mob = player.getLastHurtMob();
            if (mob == null) return;
            boolean teleported = false;
            for (MobEffectInstance effect : List.copyOf(player.getActiveEffects())) {
                MobEffect harm = effect.getEffect();
                if (harm.getCategory() == MobEffectCategory.HARMFUL) {
                    if (!teleported) {
                        SuperpositionHandler.backToSpawn(player);
                        teleported = true;
                    }
                    player.removeEffect(harm);
                    EffectUtil.refreshEffect(mob, new MobEffectInstance(harm, 400, 0), EffectUtil.AddReason.FORCE, mob);
                }
            }
        }
    }

    @Override
    public void onFinishUsing(IToolStackView tool, ModifierEntry modifier, LivingEntity entity) {
        if (tool.getCurrentDurability() > 500 && entity instanceof ServerPlayer player) {
            player.addEffect(new MobEffectInstance(CtiEffects.Abel.get(), 200 * modifier.getLevel(), 0));
            player.getCooldowns().addCooldown(tool.getItem(), 2400);
            ToolDamageUtil.damageAnimated(tool, 500, entity);
        }
    }

    public UseAnim getUseAction(IToolStackView tool, ModifierEntry modifier) {
        return UseAnim.BLOCK;
    }

    public int getUseDuration(IToolStackView tool, ModifierEntry modifier) {
        return 10;
    }
}
