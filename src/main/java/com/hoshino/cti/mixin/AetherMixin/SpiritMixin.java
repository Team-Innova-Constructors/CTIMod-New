package com.hoshino.cti.mixin.AetherMixin;

import com.aetherteam.aether.capability.AetherCapabilities;
import com.aetherteam.aether.capability.player.AetherPlayer;
import com.aetherteam.aether.entity.AetherBossMob;
import com.aetherteam.aether.entity.AetherEntityTypes;
import com.aetherteam.aether.entity.monster.dungeon.FireMinion;
import com.aetherteam.aether.entity.monster.dungeon.boss.SunSpirit;
import com.aetherteam.aether.event.AetherEventDispatch;
import com.aetherteam.nitrogen.entity.BossRoomTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(value = SunSpirit.class)
public abstract class SpiritMixin extends PathfinderMob implements AetherBossMob<SunSpirit>, Enemy, IEntityAdditionalSpawnData {
    @Shadow(remap = false) protected double velocity;

    @Shadow(remap = false) protected abstract void chatWithNearby(Component message);

    @Shadow(remap = false) public abstract void setBossFight(boolean isFighting);

    @Shadow(remap = false) @Nullable public abstract BossRoomTracker<SunSpirit> getDungeon();

    @Shadow public abstract boolean isInvulnerableTo(@NotNull DamageSource source);

    @Shadow(remap = false) public abstract boolean isBossFight();

    @Inject(method = "createMobAttributes", at = @At("RETURN"), cancellable = true)
    private static void cti$overrideBaseHealth(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue().add(Attributes.MAX_HEALTH, 350234.0D / 138.0D));
    }

    protected SpiritMixin(EntityType<? extends PathfinderMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }
    @Unique
    private int cti$freezeTick;

    @Unique
    private void cti$syncVelocity() {
        float healthPercentage = Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.1F, 1.0F);
        double targetVelocity = 1.5D - healthPercentage / 2.0D;
        this.velocity = Mth.clamp(targetVelocity, 0.1D, 2.0D);
    }

    @Inject(method = "isInvulnerableTo",at = @At("HEAD"), cancellable = true)
    private void isInvulnerableTo(DamageSource source, CallbackInfoReturnable<Boolean> cir){
        if(cti$freezeTick >0){
            cir.setReturnValue(false);
        }
    }
    @Inject(method = "tick",at = @At("HEAD"))
    private void tick(CallbackInfo ci){
        if (cti$freezeTick > 0) {
            cti$freezeTick--;
        }
        this.cti$syncVelocity();
    }


    /**
     * @author
     * @reason
     */
    @Overwrite
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level.isClientSide && "aether.ice_crystal".equals(source.getMsgId())) {
            if (source.getEntity() instanceof Player player) {
                LazyOptional<AetherPlayer> aetherPlayer = player.getCapability(AetherCapabilities.AETHER_PLAYER_CAPABILITY);
                if (!isBossFight()) {
                    this.chatWithNearby(Component.literal("我超李的，我跟你爆了").withStyle(ChatFormatting.GOLD));
                    this.setBossFight(true);
                    if (this.getDungeon() != null) {
                        this.closeRoom();
                    }
                    AetherEventDispatch.onBossFightStart(this, this.getDungeon());
                    aetherPlayer.ifPresent((cap) -> cap.setSeenSunSpiritDialogue(true));
                }
            }
            cti$freezeTick = 200;
        }
        boolean hurt = super.hurt(source, amount);
        if (!this.level.isClientSide && hurt && this.getHealth() > 0.0F && "aether.ice_crystal".equals(source.getMsgId())
                && source.getEntity() instanceof LivingEntity livingEntity) {
            FireMinion fireMinion = new FireMinion(AetherEntityTypes.FIRE_MINION.get(), this.level);
            fireMinion.setPos(this.position());
            fireMinion.setTarget(livingEntity);
            this.level.addFreshEntity(fireMinion);
        }
        this.cti$syncVelocity();
        return hurt;
    }

    @ModifyArg(method = "customServerAiStep",at = @At(value = "INVOKE", target = "Lcom/aetherteam/aether/entity/monster/dungeon/boss/SunSpirit;setFrozen(Z)V",remap = false))
    private boolean set(boolean frozen){
        return cti$freezeTick>0;
    }
    @Inject(method = "<init>", at = @At("TAIL"))
    private void onConstructorTail(EntityType<? extends PathfinderMob> type, Level level, CallbackInfo ci) {
        this.cti$syncVelocity();
    }

}
