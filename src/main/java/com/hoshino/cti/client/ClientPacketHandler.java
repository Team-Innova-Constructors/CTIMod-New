package com.hoshino.cti.client;

import com.hoshino.cti.Blocks.BlockEntity.GeneralMachineEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.ZirconiumCastingBlockEntity;
import com.hoshino.cti.Entity.Projectiles.TinkerRailgunProjectile;
import com.hoshino.cti.api.interfaces.IMachineAirHandlerProvider;
import com.hoshino.cti.api.interfaces.IMachineHeatExchangerProvider;
import com.hoshino.cti.client.cache.EjianClient;
import com.hoshino.cti.client.cache.ExposedDelay;
import com.hoshino.cti.client.cache.PlayerHealthClient;
import com.hoshino.cti.client.cache.SevenCurse;
import com.hoshino.cti.client.hud.CurseInfoHud;
import com.hoshino.cti.client.hud.EnvironmentalPlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ClientPacketHandler {
    public static void handleServerCurse(int punishTime, int punishFre, int resoluteTime) {
        SevenCurse.setPunishTime(punishTime);
        SevenCurse.setPunishFre(punishFre);
        SevenCurse.setResoluteTime(resoluteTime);
    }

    public static void handleCurseTimeUpdate(int curseLevel, int curseTime) {
        CurseInfoHud.setCurseLevel(curseLevel);
        CurseInfoHud.setRemainingCurseTime(curseTime);
    }

    public static void handleExposedUpdate(int exposedTick, int textureIndex) {
        ExposedDelay.setExposedTick(exposedTick);
        ExposedDelay.setTextureIndex(textureIndex);
    }

    public static void handleClientAttack() {
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        var gm = mc.gameMode;
        var hitResult = mc.hitResult;
        if (player == null || gm == null || hitResult == null) {
            return;
        }
        switch (hitResult.getType()) {
            case ENTITY -> gm.attack(player, ((EntityHitResult) hitResult).getEntity());
            case MISS, BLOCK -> {
                if (gm.hasMissTime()) {
                    mc.missTime = 10;
                }
                ForgeHooks.onEmptyLeftClick(player);
            }
        }
        player.swing(InteractionHand.MAIN_HAND);
    }

    public static void handleMachineEnergy(int energyStorage, BlockPos blockPos, @Nullable ResourceKey<Level> dimension) {
        Level level = Minecraft.getInstance().level;
        if (level != null && (dimension == null || level.dimension().equals(dimension)) && level.isLoaded(blockPos)) {
            if (level.getBlockEntity(blockPos) instanceof GeneralMachineEntity entity) {
                entity.setEnergy(energyStorage);
            }
        }
    }

    public static void handleMachineFluid(FluidStack stack, BlockPos blockPos, @Nullable ResourceKey<Level> dimension) {
        Level level = Minecraft.getInstance().level;
        if (level != null && (dimension == null || level.dimension().equals(dimension)) && level.isLoaded(blockPos)) {
            if (level.getBlockEntity(blockPos) instanceof GeneralMachineEntity entity) {
                entity.setFluidDis(stack);
            }
        }
    }

    public static void handleRailgunItem(int entityId, ItemStack stack) {
        Level level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(entityId) instanceof TinkerRailgunProjectile projectile) {
            projectile.setStack(stack);
        }
    }

    public static void handleAirHandlerSync(@Nullable CompoundTag airNbt, BlockPos blockPos, @Nullable ResourceKey<Level> dimension) {
        Level level = Minecraft.getInstance().level;
        if (level != null && airNbt != null && (dimension == null || level.dimension().equals(dimension)) && level.isLoaded(blockPos)) {
            if (level.getBlockEntity(blockPos) instanceof IMachineAirHandlerProvider provider) {
                provider.getAirHandler().deserializeNBT(airNbt);
            }
        }
    }

    public static void handleHeatSync(@Nullable CompoundTag heatNbt, BlockPos blockPos, @Nullable ResourceKey<Level> dimension) {
        Level level = Minecraft.getInstance().level;
        if (level != null && heatNbt != null && (dimension == null || level.dimension().equals(dimension)) && level.isLoaded(blockPos)) {
            var be = level.getBlockEntity(blockPos);
            if (be instanceof IMachineHeatExchangerProvider provider) {
                int oldTemp = provider.getHeatExchanger().getTemperatureAsInt();
                provider.getHeatExchanger().deserializeNBT(heatNbt);
                if (be instanceof ZirconiumCastingBlockEntity && provider.getHeatExchanger().getTemperatureAsInt() != oldTemp) {
                    level.sendBlockUpdated(blockPos, be.getBlockState(), be.getBlockState(), 8);
                }
            }
        }
    }

    public static void handleEjian(UUID playerId, boolean active, int duration) {
        if (active) {
            EjianClient.add(playerId, duration + 60);
        } else {
            EjianClient.remove(playerId);
        }
    }

    public static void handleHealthSync(UUID playerId, float health) {
        PlayerHealthClient.setHealth(playerId, health);
    }

    public static void handleFrozenValue(float value, double addup) {
        EnvironmentalPlayerData.setFrozenValue(value, addup);
    }

    public static void handleIonizeValue(float value, double addup) {
        EnvironmentalPlayerData.setIonizeValue(value, addup);
    }

    public static void handlePressureValue(float value, double addup) {
        EnvironmentalPlayerData.setPressureValue(value, addup);
    }

    public static void handleScorchValue(float value, double addup) {
        EnvironmentalPlayerData.setScorchValue(value, addup);
    }

    public static void handleBatchedCasterSync(BlockPos blockPos, java.util.Map<Integer, CompoundTag> slots) {
        Level level = Minecraft.getInstance().level;
        if (level != null && level.isLoaded(blockPos)
                && level.getBlockEntity(blockPos) instanceof com.hoshino.cti.Blocks.BlockEntity.tinker.caster.BatchedCasterControllerBlockEntity controller) {
            controller.handleSlotSync(slots);
        }
    }
}
