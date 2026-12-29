package com.hoshino.cti.Entity.Projectiles;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

public abstract class BaseFallenAmmo extends Projectile implements ItemSupplier {
    protected static final EntityDataAccessor<BlockPos> targetPosition = SynchedEntityData.defineId(BaseFallenAmmo.class, EntityDataSerializers.BLOCK_POS);
    protected static final EntityDataAccessor<Integer> waitTick= SynchedEntityData.defineId(BaseFallenAmmo.class,EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Float> hurtDamage= SynchedEntityData.defineId(BaseFallenAmmo.class,EntityDataSerializers.FLOAT);
    protected static final EntityDataAccessor<Float> killThreshold= SynchedEntityData.defineId(BaseFallenAmmo.class,EntityDataSerializers.FLOAT);
    public static final int WAVE_RADIUS = 100;
    private static final EntityDataAccessor<Boolean> ARRIVED = SynchedEntityData.defineId(BaseFallenAmmo.class, EntityDataSerializers.BOOLEAN);
    private final Set<Integer> waveHits = new HashSet<>();
    protected int arrivedTime;

    protected BaseFallenAmmo(EntityType<? extends Projectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }
    protected BaseFallenAmmo(EntityType<? extends BaseFallenAmmo> pEntityType, LivingEntity owner, Level level, BlockPos targetPosition){
        super(pEntityType,level);
        setOwner(owner);
        this.setTargetPosition(targetPosition);
        var source=this.getLevel().random;
        this.setPos(targetPosition.getX() + source.nextInt(30),targetPosition.getY() + 50,targetPosition.getZ() + source.nextInt(30));
        this.setNoGravity(true);
        this.setDeltaMovement(getVec3TargetPosition().subtract(this.position()).scale(1.0 / 50));
    }
    @Override
    protected void defineSynchedData() {
        this.entityData.define(ARRIVED, false);
        this.entityData.define(targetPosition,new BlockPos( 0,0,0));
        this.entityData.define(waitTick,0);
        this.entityData.define(hurtDamage,5f);
        this.entityData.define(killThreshold,0.21f);
    }
    public void setHurtDamage(float damage){
        this.entityData.set(hurtDamage,damage);
    }
    public float getHurtDamage(){
        return this.entityData.get(hurtDamage);
    }
    public void setWaitTime(int tick){
        this.entityData.set(waitTick,tick);
    }
    public int getWaitTime(){
        return this.entityData.get(waitTick);
    }
    public Vec3 getVec3TargetPosition(){
        return Vec3.atBottomCenterOf(getTargetPosition());
    }
    public BlockPos getTargetPosition(){
        return this.entityData.get(targetPosition);
    }
    public void setTargetPosition(BlockPos position){
        this.entityData.set(targetPosition,new BlockPos(position));
    }
    public float getKillThreshold() {
        return this.entityData.get(killThreshold);
    }
    public void setKillThreshold(float killThresholdValue){
        this.entityData.set(killThreshold,killThresholdValue);
    }
    protected void onArrived(ServerPlayer player){
        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(getVec3TargetPosition());
        this.entityData.set(ARRIVED, true);
    }

    public boolean hasArrived() {
        return entityData.get(ARRIVED);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return !hasArrived() && distance < 128 * 128;
    }

    private boolean canDamage(Mob mob) {
        return mob.isAlive() && mob != getOwner() && !(mob instanceof TamableAnimal animal && animal.isTame());
    }

    protected void directHurtLiving(DamageSource source, float amount, double range) {
        Vec3 center = getVec3TargetPosition();
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(center, center).inflate(range), this::canDamage)) {
            if (mob.distanceToSqr(center) <= range * range) mob.hurt(source, amount);
        }
    }

    protected abstract void shockWaveHurt(Mob mob, Player player);
    protected abstract void spawnTrail();

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && (tickCount > 200 || !(getOwner() instanceof ServerPlayer))) {
            discard();
            return;
        }
        if (getWaitTime() > 0) {
            if (!level.isClientSide) setWaitTime(getWaitTime() - 1);
            return;
        }

        Vec3 center = getVec3TargetPosition();
        if (!hasArrived()) {
            Vec3 motion = getDeltaMovement();
            if (distanceToSqr(center) > motion.lengthSqr() + 1.0E-5) {
                setPos(position().add(motion));
                if (level.isClientSide) spawnTrail();
                return;
            }
            if (level.isClientSide) return;
            onArrived((ServerPlayer) getOwner());
        }
        if (level.isClientSide) return;

        // A moving target can stay inside the wave for several ticks.
        double outer = Math.min(WAVE_RADIUS, arrivedTime + 3);
        double inner = Math.max(0, arrivedTime - 3);
        AABB bounds = new AABB(center, center).inflate(outer + 1);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, bounds, mob -> {
            double d = mob.distanceToSqr(center);
            return d >= inner * inner && d <= outer * outer && !waveHits.contains(mob.getId()) && canDamage(mob);
        })) {
            waveHits.add(mob.getId());
            shockWaveHurt(mob, (ServerPlayer) getOwner());
        }
        if (++arrivedTime > WAVE_RADIUS) discard();
    }
}
