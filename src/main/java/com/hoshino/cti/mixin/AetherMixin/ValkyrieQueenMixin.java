package com.hoshino.cti.mixin.AetherMixin;

import com.aetherteam.aether.entity.AetherBossMob;
import com.aetherteam.aether.entity.monster.dungeon.boss.ValkyrieQueen;
import com.hoshino.cti.util.mixin.slider.ISliderMixin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ValkyrieQueen.class)
public abstract class ValkyrieQueenMixin extends PathfinderMob implements AetherBossMob<ValkyrieQueen>, Enemy, IEntityAdditionalSpawnData{
    protected ValkyrieQueenMixin(EntityType<? extends PathfinderMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Inject(method = "createMobAttributes", at = @At("RETURN"), cancellable = true)
    private static void cti$overrideBaseHealth(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue().add(Attributes.MAX_HEALTH, 1800F));
    }
}