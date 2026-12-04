package com.hoshino.cti.L2;

import com.hoshino.cti.register.CtiHostilityTrait;
import com.hoshino.cti.register.CtiSounds;
import com.hoshino.cti.util.ILivingEntityMixin;
import com.hoshino.cti.util.HealthSync;
import com.hoshino.cti.util.L2.ExHurtHelper;
import com.hoshino.cti.util.method.GetModifierLevel;
import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import dev.xkmc.l2hostility.content.logic.DifficultyLevel;
import dev.xkmc.l2hostility.content.traits.legendary.LegendaryTrait;
import dev.xkmc.l2hostility.init.registrate.LHTraits;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;

public class FarewellGift extends LegendaryTrait {

    public FarewellGift() {
        super(ChatFormatting.GOLD);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::livingDeathEvent);
    }

    private void livingDeathEvent(LivingDeathEvent event) {
        var source = event.getSource();
        var attacker=source.getEntity();
        if(!(attacker instanceof Player player))return;
        if(player.level.isClientSide)return;
        if(!(player instanceof ServerPlayer serverPlayer))return;
        var target = event.getEntity();
        if(event.isCanceled())return;
        if(player.isCreative()||player.isSpectator())return;
        if (target instanceof Mob mob) {
            LazyOptional<MobTraitCap> optional = mob.getCapability(MobTraitCap.CAPABILITY);
            if (optional.resolve().isPresent()) {
                MobTraitCap cap = optional.resolve().get();
                var level = cap.getTraitLevel(CtiHostilityTrait.FAREWELL_GIFT.get());
                if(level<1)return;
                if(GetModifierLevel.equipHasModifierLevel(player,EjianTrait.FULL)||GetModifierLevel.curioHasModifierLevel(player,EjianTrait.FULL)){
                    return;
                }
                var gift=new EntityDamageSource("farewell_gift",mob);
                if(cap.getTraitLevel(LHTraits.DEMENTOR.get())>0){
                    gift.bypassArmor();
                }
                if(cap.getTraitLevel(LHTraits.DISPELL.get())>0){
                    gift.bypassMagic();
                }
                var mobLevel= DifficultyLevel.ofAny(mob);
                var extraScale=1+mobLevel * 0.005f;
                var distance=player.distanceTo(target);
                if(distance<0){
                    distance=0;
                }

                var scale=Math.max(1,15-distance)/15f;
                boolean shouldCost=true;
                float percentage = 0.10f - (distance * 0.01f);
                if (percentage < 0.01f) {
                    shouldCost=false;
                }

                if(shouldCost&&ExHurtHelper.shouldHurt(player)){
                    var finalPercentage = percentage * level;
                    var healthCost = finalPercentage * player.getMaxHealth();
                    HealthSync.setHealth(serverPlayer, Math.max(0.1f, player.getHealth() - healthCost));
                }
                cap.traitEvent((k, v) -> k.postHurtImpl(level, mob, player));
                if (distance>15)return;
                player.invulnerableTime=0;
                player.hurt(gift,mob.getMaxHealth() * 0.05f * level * scale* extraScale);
                HealthSync.sync(serverPlayer);
                player.level.playSound(null,player.getOnPos(), CtiSounds.farewell_gift.get(), SoundSource.VOICE,1,1);
            }
        }
    }
}
