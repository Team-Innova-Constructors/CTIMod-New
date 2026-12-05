package com.hoshino.cti.Modifier.miscCompact;

import com.c2h6s.etshtinker.Modifiers.modifiers.EtSTBaseModifier;
import com.c2h6s.etshtinker.hooks.PlasmaExplosionHitModifierHook;
import com.hoshino.cti.Entity.Projectiles.HomingSunStrike;
import com.hoshino.cti.Modifier.genre.elemental.ElementalRelease;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.content.materialGenre.GenreManager;
import com.hoshino.cti.register.CtiEntity;
import com.hoshino.cti.register.CtiEntityTickers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.concurrent.atomic.AtomicInteger;

public class SunStrikeModifier extends EtSTBaseModifier implements PlasmaExplosionHitModifierHook {
    // EtSTBaseModifier#failedMeleeHit 默认转调 postMeleeHit，攻击失败时不应触发命中后效果
    @Override
    public void failedMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageAttempted) {
    }

    @Override
    public void postMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damage) {
        if (context.isFullyCharged()&&context.getTarget() instanceof LivingEntity living&&context.getAttacker() instanceof Player player){
            AtomicInteger elementalReleaseLv = new AtomicInteger(0);
            player.getCapability(TinkerDataCapability.CAPABILITY).ifPresent(cap->elementalReleaseLv.set(cap.get(ElementalRelease.KEY_ELEMENTAL_RELEASE,0)));
            Level level = context.getAttacker().level;
            int strikeCount = modifier.getLevel()-1;
            var fiery = EntityTickerManager.getInstancePlayerSpecific(living,player.getUUID()).getTicker(CtiEntityTickers.FIERY.get());
            if (fiery!=null)
                strikeCount++;
            HomingSunStrike sunStrike = new HomingSunStrike(CtiEntity.HOMING_SUNSTRIKE.get(),level);
            sunStrike.owner = player;
            sunStrike.homingEntity = context.getLivingTarget();
            sunStrike.damage=damage* GenreManager.calculateElementalRelease(elementalReleaseLv.get(),0,0.2f);
            sunStrike.setStrikeCount(strikeCount);
            sunStrike.setPos(context.getTarget().position());
            level.addFreshEntity(sunStrike);
        }
    }
}
