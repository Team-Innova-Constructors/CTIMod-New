package com.hoshino.cti.util;

import com.hoshino.cti.util.Damage.DamageImmunity;
import com.hoshino.cti.Modifier.genre.elemental.fiery.CoronationBurnt;
import com.hoshino.cti.Modifier.genre.elemental.fiery.Exothermic;
import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.register.CtiAttributes;
import com.hoshino.cti.register.CtiBlock;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.register.CtiModifiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.Random;

public class EntityUtil {
    public static boolean isAntiStun(LivingEntity living) {
        ItemStack stack = living.getItemBySlot(EquipmentSlot.HEAD);
        if (stack.getItem() instanceof IModifiable) {
            return ToolStack.from(stack).getModifierLevel(CtiModifiers.anti_stun_goggles.get()) > 0;
        }
        return false;
    }

    public static void homingToward(Entity projectile, Entity target, float strength, float baseRadius){
        if (projectile == null || target == null || strength <= -1.0f || !Float.isFinite(strength) || !Float.isFinite(baseRadius)) {
            return;
        }
        Vec3 currentDelta = projectile.getDeltaMovement();
        double velocity = currentDelta.length();
        if (velocity < 1.0E-6 || !Double.isFinite(velocity)) {
            return;
        }
        Vec3 offset = new Vec3(
                target.getX() - projectile.getX(),
                target.getY() + target.getBbHeight() * 0.5 - projectile.getY() - projectile.getBbHeight() * 0.5,
                target.getZ() - projectile.getZ()
        );
        if (offset.lengthSqr() < 1.0E-8) {
            return;
        }
        float distance = Math.max(projectile.distanceTo(target), 1.0E-4f);
        Vec3 movementDirection = currentDelta.normalize().scale(1.0 / (1.0 + strength));
        Vec3 chasingAccelerate = offset.normalize().scale(1.0 + Math.max(0.0f, baseRadius) / distance);
        Vec3 combined = movementDirection.add(chasingAccelerate);
        if (combined.lengthSqr() < 1.0E-8) {
            return;
        }
        Vec3 newMovement = combined.normalize().scale(velocity);
        if (Double.isFinite(newMovement.x) && Double.isFinite(newMovement.y) && Double.isFinite(newMovement.z)) {
            projectile.setDeltaMovement(newMovement);
        }
    }
    public static boolean hasAlGlass(LivingEntity entity) {
        var level = entity.level;
        var targetBlock = CtiBlock.aluminium_glass.get();
        int minX = Mth.floor(entity.getX() - 6);
        int maxX = Mth.floor(entity.getX() + 6);
        int minY = Math.max(level.getMinBuildHeight(), Mth.floor(entity.getY() - 6));
        int maxY = Math.min(level.getMaxBuildHeight() - 1, Mth.floor(entity.getY() + 6));
        int minZ = Mth.floor(entity.getZ() - 6);
        int maxZ = Mth.floor(entity.getZ() + 6);
        if (minY > maxY) {
            return false;
        }
        var chunkSource = level.getChunkSource();
        int minCX = SectionPos.blockToSectionCoord(minX);
        int maxCX = SectionPos.blockToSectionCoord(maxX);
        int minCZ = SectionPos.blockToSectionCoord(minZ);
        int maxCZ = SectionPos.blockToSectionCoord(maxZ);
        int minSY = SectionPos.blockToSectionCoord(minY);
        int maxSY = SectionPos.blockToSectionCoord(maxY);
        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                LevelChunk chunk = chunkSource.getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                int x0 = Math.max(minX, cx << 4);
                int x1 = Math.min(maxX, (cx << 4) + 15);
                int z0 = Math.max(minZ, cz << 4);
                int z1 = Math.min(maxZ, (cz << 4) + 15);
                for (int sy = minSY; sy <= maxSY; sy++) {
                    int secIdx = chunk.getSectionIndexFromSectionY(sy);
                    if (secIdx < 0 || secIdx >= chunk.getSectionsCount()) {
                        continue;
                    }
                    LevelChunkSection section = chunk.getSection(secIdx);
                    if (section == null || section.hasOnlyAir() || !section.maybeHas(s -> s.is(targetBlock))) {
                        continue;
                    }
                    int y0 = Math.max(minY, sy << 4);
                    int y1 = Math.min(maxY, (sy << 4) + 15);
                    for (int y = y0; y <= y1; y++) {
                        int ly = y & 15;
                        for (int x = x0; x <= x1; x++) {
                            int lx = x & 15;
                            for (int z = z0; z <= z1; z++) {
                                if (section.getBlockState(lx, ly, z & 15).is(targetBlock)) {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
    public static void constantKill(LivingEntity entity, DamageSource source){
        if (DamageImmunity.isAbsolute(entity)) return;
        if (entity.level.isClientSide || entity.isRemoved()) return;
        Entity attacker = source.getEntity();
        entity.invulnerableTime = 0;
        if (!entity.hurt(source, 7355608)) {
            if (attacker instanceof LivingEntity living && !source.isNoAggro()) {
                entity.setLastHurtByMob(living);
            }
            if (attacker instanceof Player player) {
                entity.setLastHurtByPlayer(player);
            } else if (attacker instanceof TamableAnimal tamable && tamable.isTame()) {
                LivingEntity owner = tamable.getOwner();
                entity.setLastHurtByPlayer(owner instanceof Player p ? p : null);
            }
        }
        entity.setHealth(0);
        entity.die(source);
    }

    public static int inflictBurnt(Player cause, LivingEntity target, @Nullable IToolStackView tool,float totalBurnt){
        int maxValue = (int) cause.getAttributeValue(CtiAttributes.BURNT_INFLICT.get());
        if (tool!=null&&totalBurnt>0){
            if (Exothermic.getFuelTemp(tool,cause)>0){
                totalBurnt+=totalBurnt*Exothermic.getFuelTemp(tool,cause)/4000f;
            }
        }
        int toInflict = (int) Math.floor(totalBurnt);
        float extraChance = totalBurnt-toInflict;
        var random = new Random();
        if (random.nextFloat()<=extraChance) toInflict++;

        if (maxValue<=0||toInflict<=0) return 0;
        var playerId = cause.getUUID();
        var instance = EntityTickerManager.getInstancePlayerSpecific(target,playerId);
        var tickerInstance = instance.getTicker(CtiEntityTickers.FIERY.get());
        int originalValue = tickerInstance!=null ? tickerInstance.level : 0;
        CoronationBurnt.tryAblate(cause,tickerInstance,maxValue,tool);
        instance.addTicker(new EntityTickerInstance(CtiEntityTickers.FIERY.get(), toInflict,600),
                (i1,i2)-> Math.min(i1+i2,maxValue),
                (i1,i2)-> i1>0?i1:i2);
        tickerInstance = instance.getTicker(CtiEntityTickers.FIERY.get());
        int finalValue = tickerInstance!=null ? tickerInstance.level : 0;
        return finalValue-originalValue;
    }
}
