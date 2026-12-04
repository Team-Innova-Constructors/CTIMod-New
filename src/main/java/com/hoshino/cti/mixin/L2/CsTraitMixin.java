package com.hoshino.cti.mixin.L2;

import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.util.EntityUtil;
import com.hoshino.cti.util.method.GetModifierLevel;
import com.marth7th.solidarytinker.register.TinkerCuriosModifier;
import dev.xkmc.l2hostility.content.traits.goals.CounterStrikeTrait;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CounterStrikeTrait.class)
public class CsTraitMixin {
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Ljava/util/UUID;equals(Ljava/lang/Object;)Z"), cancellable = true, remap = false)
    private void tick(LivingEntity le, int level, CallbackInfo ci) {
        if (le.level.isClientSide) {
            return;
        }
        if (le instanceof Mob mob) {
            CompoundTag raw = ((EntityAccessor) mob).cti$getRawPersistentData();
            if (raw != null && raw.getInt("emp") > 0) {
                ci.cancel();
                return;
            }
            if (mob.getTarget() instanceof Player player) {
                if (mob.hasEffect(MobEffects.WEAKNESS) || GetModifierLevel.curioHasModifierLevel(player, TinkerCuriosModifier.BHA_STATIC_MODIFIER.getId())) {
                    ci.cancel();
                    return;
                }
            }
        }
        if (EntityUtil.hasAlGlass(le)) {
            ci.cancel();
        }
    }
}
