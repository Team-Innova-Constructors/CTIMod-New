package com.hoshino.cti.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.register.CtiItem;
import earth.terrarium.ad_astra.common.registry.ModDamageSource;
import me.desht.pneumaticcraft.common.entity.semiblock.AbstractSemiblockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.IModifiable;

import static com.hoshino.cti.content.environmentSystem.EnvironmentalHandler.*;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(at = @At(value = "HEAD"), method = "isInvulnerableTo", cancellable = true)
    private void setInvulnerableTo(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof Player living) {
            if (source.isFire() && getScorchResistance(living) > 0.5) {
                cir.setReturnValue(true);
            }
            if ((source == ModDamageSource.CRYO_FUEL || source == DamageSource.FREEZE) && getFrozenResistance(living) > 0.5) {
                cir.setReturnValue(true);
            }
        } else {
            if (!entity.isRemoved() && entity.getTags().contains("wick")) {
                cir.setReturnValue(false);
                return;
            }
            CompoundTag raw = ((EntityAccessor) entity).cti$getRawPersistentData();
            if (raw != null && raw.getBoolean("vulnerable")) {
                cir.setReturnValue(false);
            }
        }
        if (entity instanceof AbstractSemiblockEntity && source.getEntity() instanceof Player player && player.getMainHandItem().getItem() instanceof IModifiable) {
            cir.setReturnValue(true);
        }
    }

    @Inject(at = @At(value = "HEAD"), method = "isInvulnerable", cancellable = true)
    private void setVulnerable(CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity) (Object) this;
        CompoundTag raw = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (raw != null && raw.getBoolean("vulnerable")) {
            cir.setReturnValue(false);
        }
    }

    @Inject(at = @At(value = "HEAD"), method = "fireImmune", cancellable = true)
    private void setFireImmune(CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof Player living) {
            if (getScorchResistance(living) > 0.5 || SuperpositionHandler.hasCurio(living, CtiItem.astra_tablet_5.get())) {
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(at = @At(value = "HEAD"), method = "canFreeze", cancellable = true)
    private void setFreezeImmune(CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof Player living) {
            if (getFrozenResistance(living) > 0.5) {
                cir.setReturnValue(false);
            }
        }
    }

    // 在实体序列化时把 EntityTicker 写入存档，见 EntityTickerManager#writeToSaveTag
    @Inject(at = @At(value = "RETURN"), method = "saveWithoutId")
    private void cti$writeEntityTickers(CompoundTag pCompound, CallbackInfoReturnable<CompoundTag> cir) {
        EntityTickerManager.writeToSaveTag((Entity) (Object) this, cir.getReturnValue());
    }
}
