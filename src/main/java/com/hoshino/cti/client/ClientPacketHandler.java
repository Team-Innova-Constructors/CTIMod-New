package com.hoshino.cti.client;

import com.hoshino.cti.Blocks.BlockEntity.GeneralMachineEntity;
import com.hoshino.cti.Entity.Projectiles.TinkerRailgunProjectile;
import com.hoshino.cti.client.cache.ExposedDelay;
import com.hoshino.cti.client.cache.SevenCurse;
import com.hoshino.cti.client.hud.CurseInfoHud;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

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
}
