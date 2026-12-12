package com.hoshino.cti.Entity.Projectiles;

import com.hoshino.cti.content.elementalSystem.ElementalDamageSource;
import com.hoshino.cti.content.radianceSystem.RadianceHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * 耀斑光柱：由掣光流派在目标周围的环形区域生成。
 * <p>
 * 这个实体本身是<b>静止</b>的，出生点就是光柱的根部；客户端 {@code RadianceBeamRenderer}
 * 根据 {@link #tickCount} 演出一整段“射出”过程：
 * <ol>
 *     <li>前 {@link #CHARGE_TICKS} tick：蓄能，只在射出点亮起一个光球，还没有光束；</li>
 *     <li>接下来 {@link #FLY_TICKS} tick：光束从射出点射向目标，由细变粗，到达目标后继续越过
 *         {@link #OVERSHOOT_DISTANCE} 格；光束前端越过目标中心的那一 tick 结算伤害；</li>
 *     <li>再 {@link #HOLD_TICKS} tick：光束停滞在全长；</li>
 *     <li>最后 {@link #FADE_TICKS} tick：光束缓慢变淡并消散。</li>
 * </ol>
 * 伤害判定与渲染共用 {@link #fireProgress(float)}，因此视觉和判定是一致的。
 * <p>
 * 掣光伤害是独立的一段穿甲物理伤害，因此这里通过 {@link ElementalDamageSource#radiance(Entity)}
 * 结算，并在结算前后清空无敌帧，避免和目标自身的受击无敌帧互相吞伤害。
 */
public class RadianceFlareEntity extends Projectile {
    private static final EntityDataAccessor<Integer> TARGET_ID = SynchedEntityData.defineId(RadianceFlareEntity.class, EntityDataSerializers.INT);

    /** 蓄能时间：先只让射出点亮起来，此时还没有光束。 */
    public static final int CHARGE_TICKS = 5;
    /** 光束从射出点推进到目标、并越过目标 {@link #OVERSHOOT_DISTANCE} 格所需的时间。 */
    public static final int FLY_TICKS = 7;
    /** 命中后光束停滞的时间。 */
    public static final int HOLD_TICKS = 5;
    /** 停滞结束后淡出的时间。 */
    public static final int FADE_TICKS = 12;
    /** 光束穿过目标中心后继续延伸的距离，让命中显得更有穿透力。 */
    public static final double OVERSHOOT_DISTANCE = 1.4D;
    /** 伤害结算发生在光束前端越过目标中心的那一 tick。 */
    public static final int IMPACT_TICK = CHARGE_TICKS + FLY_TICKS;
    /** 实体总寿命。 */
    public static final int LIFE_TICKS = CHARGE_TICKS + FLY_TICKS + HOLD_TICKS + FADE_TICKS;

    /**
     * 发射阶段的推进比例：起步慢、中段加速、末端再放缓，
     * 这样光束是“射出去”的，而不是一帧内瞬移到位。
     *
     * @param flyAge 从发射开始算起的 tick 数（可以是小数）
     */
    public static float fireProgress(float flyAge) {
        float t = Mth.clamp(flyAge / FLY_TICKS, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** 耀斑附带的“全额工具伤害”。 */
    private float toolDamage = 0f;
    /** 耀斑额外附带的掣光伤害。 */
    private float radianceDamage = 0f;
    /** 是否已经结算过伤害，防止同一道光柱重复命中。 */
    private boolean hit = false;
    /** 生成时是否处于掣光祝福（命中后为施放者回复生命）。 */
    private boolean blessed = false;
    /**
     * 客户端渲染用：目标实体被卸载/死亡后，用最后一次记录的目标位置继续把光柱淡出。
     * 不参与同步。
     */
    @Nullable
    private Vec3 lastEnd;

    public RadianceFlareEntity(EntityType<? extends RadianceFlareEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TARGET_ID, -1);
    }

    public void setTargetEntity(@Nullable LivingEntity entity) {
        this.entityData.set(TARGET_ID, entity == null ? -1 : entity.getId());
    }

    @Nullable
    public LivingEntity getTargetEntity() {
        int id = this.entityData.get(TARGET_ID);
        if (id < 0) return null;
        Entity entity = this.level.getEntity(id);
        return entity instanceof LivingEntity living ? living : null;
    }

    public void setToolDamage(float toolDamage) {
        this.toolDamage = toolDamage;
    }

    public void setRadianceDamage(float radianceDamage) {
        this.radianceDamage = radianceDamage;
    }

    /** 生成时是否处于掣光祝福；命中后为施放者回复生命。 */
    public void setBlessed(boolean blessed) {
        this.blessed = blessed;
    }

    public boolean isBlessed() {
        return this.blessed;
    }

    public float getTotalDamage() {
        return this.toolDamage + this.radianceDamage;
    }

    /** 是否已经命中（渲染器用来播放撞击特效）。 */
    public boolean isHit() {
        return this.hit;
    }

    @Nullable
    public Vec3 getLastEnd() {
        return this.lastEnd;
    }

    public void setLastEnd(@Nullable Vec3 lastEnd) {
        this.lastEnd = lastEnd;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            return;
        }
        if (!(this.getOwner() instanceof Player owner)) {
            this.discard();
            return;
        }
        LivingEntity target = this.getTargetEntity();
        if (target == null || !target.isAlive()) {
            if (!this.hit) {
                this.discard();
                return;
            }
            target = null;
        }

        float flyAge = this.tickCount - CHARGE_TICKS;
        if (!this.hit && target != null) {
            Vec3 to = target.getBoundingBox().getCenter();
            Vec3 delta = to.subtract(this.position());
            double distance = delta.length();
            if (flyAge < 0.0F) {
                // 蓄能：射出点先亮起来
                spawnChargeParticles(flyAge);
            } else {
                // 发射：光束前端沿方向推进，越过目标中心后继续延伸一小段
                if (this.tickCount == CHARGE_TICKS) {
                    playLaunchSound();
                }
                Vec3 unit = distance > 1.0E-4D ? delta.scale(1.0D / distance) : new Vec3(0.0D, 1.0D, 0.0D);
                float progress = fireProgress(flyAge);
                Vec3 front = this.position().add(unit.scale((distance + OVERSHOOT_DISTANCE) * progress));
                spawnTravelParticles(front);
                if ((distance + OVERSHOOT_DISTANCE) * progress >= distance) {
                    hitTarget(owner, target);
                }
            }
        }
        if (this.tickCount >= LIFE_TICKS) {
            this.discard();
        }
    }

    /** 蓄能阶段：在射出点聚起越来越亮的光点。 */
    private void spawnChargeParticles(float flyAge) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        float t = Mth.clamp((flyAge + CHARGE_TICKS) / (float) CHARGE_TICKS, 0.0F, 1.0F);
        double spread = 0.08D + 0.20D * t;
        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 2,
                spread, spread, spread, 0.0D);
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(), this.getZ(), 2,
                spread * 0.8D, spread * 0.8D, spread * 0.8D, 0.02D);
    }

    /** 发射阶段：沿光束前端撒火星，强调“正在射出去”。 */
    private void spawnTravelParticles(Vec3 front) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.END_ROD, front.x, front.y, front.z, 3, 0.06D, 0.06D, 0.06D, 0.01D);
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, front.x, front.y, front.z, 2, 0.08D, 0.08D, 0.08D, 0.02D);
    }

    private void playLaunchSound() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.playSound(null, new BlockPos(Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ())),
                SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.85F, 1.55F);
    }

    private void hitTarget(Player owner, LivingEntity target) {
        this.hit = true;
        float damage = this.getTotalDamage();
        target.invulnerableTime = 0;
        target.hurt(ElementalDamageSource.radiance(owner), damage);
        target.invulnerableTime = 0;
        if (this.blessed) {
            RadianceHandler.applyBlessingHeal(owner);
        }
        // 命中后把这次掣光光束的伤害数据分发给施放者工具上的掣光流派词条（溅射、连锁等）
        RadianceHandler.dispatchFlareHit(owner, target, this.toolDamage, this.radianceDamage);
        playImpactEffects(target);
    }

    private void playImpactEffects(LivingEntity target) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 center = target.getBoundingBox().getCenter();
        serverLevel.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        serverLevel.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z, 14, 0.3, 0.4, 0.3, 0.06);
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 10, 0.35, 0.35, 0.35, 0.1);
        // 根部也来一点扬尘/光点，强调光柱是从那里打出来的
        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 8, 0.15, 0.15, 0.15, 0.02);
        serverLevel.playSound(null, new BlockPos(Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ())),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.45F);
        serverLevel.playSound(null, new BlockPos(Mth.floor(center.x), Mth.floor(center.y), Mth.floor(center.z)),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.7F);
    }

    /**
     * 光柱很长，实体自身的包围盒却只有半格；放大剔除盒，避免整根柱子被视锥错误剔除。
     */
    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(8.0D, 8.0D, 8.0D);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0D * 128.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ToolDamage")) this.toolDamage = tag.getFloat("ToolDamage");
        if (tag.contains("RadianceDamage")) this.radianceDamage = tag.getFloat("RadianceDamage");
        if (tag.contains("TargetId")) this.entityData.set(TARGET_ID, tag.getInt("TargetId"));
        if (tag.contains("Hit")) this.hit = tag.getBoolean("Hit");
        if (tag.contains("Blessed")) this.blessed = tag.getBoolean("Blessed");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("ToolDamage", this.toolDamage);
        tag.putFloat("RadianceDamage", this.radianceDamage);
        tag.putInt("TargetId", this.entityData.get(TARGET_ID));
        tag.putBoolean("Hit", this.hit);
        tag.putBoolean("Blessed", this.blessed);
    }
}
