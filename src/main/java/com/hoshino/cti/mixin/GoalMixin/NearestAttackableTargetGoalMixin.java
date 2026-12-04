package com.hoshino.cti.mixin.GoalMixin;

import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.register.CtiEffects;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.SearchTools;
import com.hoshino.cti.util.method.GetModifierLevel;
import dev.xkmc.l2hostility.content.logic.DifficultyLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.function.Predicate;

@Mixin(NearestAttackableTargetGoal.class)
public abstract class NearestAttackableTargetGoalMixin<T extends LivingEntity> extends TargetGoal {
    @Unique
    private static final Predicate<LivingEntity> CTI_TEAMED_SELECTOR = entity -> {
        if (entity instanceof Player) return false;
        CompoundTag raw = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (raw != null && raw.getBoolean("player_teamed")) return false;
        return entity instanceof Monster;
    };
    @Unique
    private static MobEffect cti$lurkEffect;
    @Unique
    private static boolean cti$lurkResolved;
    @Unique
    private TargetingConditions cti$originalConditions;
    @Unique
    private TargetingConditions cti$teamedConditions;

    @Shadow @Nullable protected LivingEntity target;
    public NearestAttackableTargetGoalMixin(Mob pMob, boolean pMustSee) {
        super(pMob, pMustSee);
    }
    @Shadow @Final protected Class<?> targetType;

    @Shadow protected TargetingConditions targetConditions;

    @Unique
    private boolean cti$isMobTeamed() {
        CompoundTag raw = ((EntityAccessor) this.mob).cti$getRawPersistentData();
        return raw != null && raw.getBoolean("player_teamed");
    }

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void cti$onCanUse(CallbackInfoReturnable<Boolean> cir) {
        if (cti$isMobTeamed() && Player.class.isAssignableFrom(this.targetType)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "findTarget", at = @At("HEAD"))
    private void cti$redirectTargetIfTeamed(CallbackInfo ci) {
        if (cti$isMobTeamed()) {
            if (this.cti$originalConditions == null) {
                this.cti$originalConditions = this.targetConditions;
                this.cti$teamedConditions = this.targetConditions.copy().selector(CTI_TEAMED_SELECTOR);
            }
            this.targetConditions = this.cti$teamedConditions;
        } else if (this.cti$originalConditions != null) {
            this.targetConditions = this.cti$originalConditions;
        }
    }

    @Redirect(
            method = "findTarget",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal;targetType:Ljava/lang/Class;", opcode = Opcodes.GETFIELD)
    )
    private Class<?> cti$redirectTargetType(NearestAttackableTargetGoal instance) {
        if (cti$isMobTeamed()) {
            return Monster.class;
        }
        return this.targetType;
    }

    @Inject(method = "canUse", at = @At(value = "RETURN", ordinal = 1), cancellable = true)
    private void setRange(CallbackInfoReturnable<Boolean> cir) {
        if (this.target instanceof Player player) {
            if (!cti$lurkResolved) {
                cti$lurkEffect = SearchTools.findMobEffect("solidarytinker:lurk");
                cti$lurkResolved = true;
            }
            if (cti$lurkEffect != null && player.hasEffect(cti$lurkEffect)) {
                cir.setReturnValue(false);
                return;
            }
            if (player.hasEffect(CtiEffects.covert.get()) && player.distanceTo(this.mob) > 3) {
                cir.setReturnValue(false);
            } else if (GetModifierLevel.equipHasModifierLevel(player, CtiModifiers.starBlessStaticModifier.getId())) {
                int mobLevel = DifficultyLevel.ofAny(mob);
                if (mobLevel < player.getArmorValue() + player.getMaxHealth()) {
                    cir.setReturnValue(false);
                }
            }
        }
    }
}
