package com.hoshino.cti.mixin;

import com.hoshino.cti.Cti;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.CommonUtil;
import com.hoshino.cti.util.method.GetModifierLevel;
import com.hoshino.cti.util.mixin.IPlayerMixin;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.modifiers.ModifierId;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements IPlayerMixin {
    @Unique
    private static final ModifierId cti$DRFLAMEZ_ID = new ModifierId(Cti.MOD_ID, "drflamez");
    @Unique private boolean cti$keepAttackStrengthTicker = false;
    protected PlayerMixin(EntityType<? extends LivingEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Inject(method = "getAttackStrengthScale", at = @At(value = "RETURN"), cancellable = true)
    public void changeScale(float p_36404_, CallbackInfoReturnable<Float> cir) {
        Player player = (Player) (Object) this;
        cir.setReturnValue(Mth.clamp(((float) ((LivingEntityAccessor) player).getAttackStrengthTicker() + p_36404_) / CommonUtil.getPlayerAttackDelay(player), 0.0F, 1.0F));
    }

    @Override
    public boolean fireImmune() {
        Player player = (Player) (Object) this;
        if (GetModifierLevel.getTotalArmorModifierlevel(player, cti$DRFLAMEZ_ID) > 0) {
            return true;
        }
        return super.fireImmune();
    }

    @Inject(at = @At("HEAD"),method = "resetAttackStrengthTicker",cancellable = true)
    private void keepStrength(CallbackInfo ci){
        if (this.cti$keepAttackStrengthTicker){
            this.cti$keepAttackStrengthTicker = false;
            ci.cancel();
        }
    }

    @Override
    public void cti$preventNextAttackTickerReset() {
        this.cti$keepAttackStrengthTicker = true;
    }

    @Override
    public boolean cti$isNextAttackTickerResetPrevented() {
        return this.cti$keepAttackStrengthTicker;
    }
}
