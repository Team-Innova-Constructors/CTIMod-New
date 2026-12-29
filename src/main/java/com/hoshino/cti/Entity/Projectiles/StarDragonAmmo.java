package com.hoshino.cti.Entity.Projectiles;


import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.hoshino.cti.Modifier.StarDragonHit;
import com.hoshino.cti.Modifier.StarExecution;
import com.hoshino.cti.client.particle.ParticleType.StarFallParticleType;
import com.hoshino.cti.register.CtiEntity;
import com.hoshino.cti.register.CtiItem;
import com.hoshino.cti.register.CtiSounds;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import com.mojang.math.Vector3f;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class StarDragonAmmo extends BaseFallenAmmo {
    public StarDragonAmmo(EntityType<? extends Projectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }
    private  EntityDamageSource starHit(Player player){
        var source=new EntityDamageSource("star_dragon_hit",player);
        return DamageSourceUtil.copyWithDamageLevel(source, 3);
    }

    public StarDragonAmmo(LivingEntity owner, Level level, BlockPos targetPosition, float damageAmount, float killThreshold) {
        super(CtiEntity.star_dragon_ammo.get(), owner, level, targetPosition);
        this.setHurtDamage(damageAmount);
        this.setKillThreshold(killThreshold);
    }

    @Override
    protected void shockWaveHurt(Mob mob, Player player) {
        if (hitMeteor(mob, player, StarExecution.WAVE)) return;
        Vec3 knock = mob.position().subtract(getVec3TargetPosition()).normalize().scale(3);
        mob.setDeltaMovement(new Vec3(knock.x() / 4, 0.8, knock.z() / 4));
    }

    private boolean hitMeteor(Mob mob, Player player, float multiplier) {
        if (!mob.isAlive() || mob.isRemoved()) return true;
        float damage = getHurtDamage() * multiplier;
        boolean dummy = mob instanceof TargetDummyEntity;
        // Execute overkill before hurt can kill the target and fire a second death event.
        if (dummy || !StarExecution.overkill(damage, mob.getMaxHealth(), StarDragonHit.isMarked(mob))) {
            // LivingHurtEvent applies the mark to ordinary damage exactly once.
            mob.hurt(starHit(player), damage);
            if (mob.isDeadOrDying()) {
                StarDragonHit.finishStarKill(mob, player);
                return true;
            }
            if (mob.isRemoved() || !mob.isAlive()) return true;
            if (dummy || !StarExecution.belowThreshold(mob.getHealth(), mob.getMaxHealth(), getKillThreshold())) {
                return false;
            }
        }
        StarDragonHit.executeAndCollect(mob, player, true);
        return true;
    }

    @Override
    protected void onArrived(ServerPlayer player) {
        super.onArrived(player);
        this.directHurtLiving(10, mob -> hitMeteor(mob, player, StarExecution.IMPACT));
        Vec3 center = getVec3TargetPosition();
        var wave = new StarFallParticleType(true, 1, 0x85eaff, 1, 1, WAVE_RADIUS, center);
        for (ServerPlayer viewer : player.getLevel().players()) {
            if (viewer.distanceToSqr(center) <= 128 * 128) {
                player.getLevel().sendParticles(viewer, wave, true, center.x, center.y + 0.15, center.z, 1, 0, 0, 0, 0);
            }
        }
        level.playSound(null, getTargetPosition(), CtiSounds.starHit.get(), SoundSource.AMBIENT, 4f, 1f);
    }

    private static final DustParticleOptions CYAN = new DustParticleOptions(new Vector3f(0.22f, 0.85f, 1f), 1.8f);
    private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(0.64f, 0.32f, 1f), 1.5f);

    @Override
    protected void spawnTrail() {
        Vec3 motion = getDeltaMovement();
        Vec3 side = motion.cross(new Vec3(1, 0, 0)).normalize();
        Vec3 up = side.cross(motion).normalize();
        for (int i = 0; i < 3; i++) {
            double t = i / 3.0;
            double angle = (tickCount - t) * 0.48;
            Vec3 point = position().subtract(motion.scale(t));
            Vec3 offset = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            level.addParticle(CYAN, true, point.x + offset.x, point.y + offset.y, point.z + offset.z, 0, 0, 0);
            level.addParticle(VIOLET, true, point.x - offset.x, point.y - offset.y, point.z - offset.z, 0, 0, 0);
            level.addParticle(ParticleTypes.END_ROD, true, point.x, point.y, point.z, 0, 0.04, 0);
        }
    }

    @Override
    public @NotNull ItemStack getItem() {
        return new ItemStack(CtiItem.star_dragon_ammo.get());
    }
}
