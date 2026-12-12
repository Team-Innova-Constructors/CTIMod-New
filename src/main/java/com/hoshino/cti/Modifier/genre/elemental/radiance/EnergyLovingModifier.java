package com.hoshino.cti.Modifier.genre.elemental.radiance;

import com.hoshino.cti.content.elementalSystem.ElementalDamageSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

import javax.annotation.Nullable;
import java.util.Comparator;

/**
 * 嗜能：掣光流派的第一个正式词条。
 * <ul>
 *   <li>+60 掣光值上限（基础区）；</li>
 *   <li>释放耀斑时，额外产生一道电链，连锁主目标附近最近的一个目标；</li>
 *   <li>掣光过载：获得 30 秒抗性提升 III 与力量 V。</li>
 * </ul>
 */
public class EnergyLovingModifier extends AbstractRadianceModifier {
    /** 掣光值上限加成（基础区点数）。 */
    public static final float CAPACITY_BONUS = 60f;
    /** 本词条提供的掣光获取效率（每个词条只计一次，不随等级叠加）。 */
    public static final float GAIN_EFFICIENCY = 0.3f;
    /** 电链搜索半径（以主目标为中心）。 */
    public static final double CHAIN_RADIUS = 5.0;
    /** 电链伤害占「耀斑总伤害」的比例。 */
    public static final float CHAIN_DAMAGE_RATIO = 0.5f;
    /** 掣光过载给予的buff时长（tick，30 秒）。 */
    public static final int OVERLOAD_DURATION = 600;
    /** 抗性提升 III。 */
    public static final int RESISTANCE_AMPLIFIER = 2;
    /** 力量 V。 */
    public static final int STRENGTH_AMPLIFIER = 4;


    /** +60 掣光值上限（基础区）、+30% 掣光获取效率，写法与匠魂 ToolStats 一致。 */
    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        RadianceStats.CAPACITY.add(builder, CAPACITY_BONUS);
        RadianceStats.GAIN.add(builder, GAIN_EFFICIENCY);
    }

    @Override
    public void onRadianceOverload(IToolStackView tool, ModifierEntry modifier, Player player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, OVERLOAD_DURATION, RESISTANCE_AMPLIFIER));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, OVERLOAD_DURATION, STRENGTH_AMPLIFIER));
    }

    @Override
    public void onFlareSpawned(IToolStackView tool, ModifierEntry modifier, Player player, LivingEntity target, float toolDamage, float radianceDamage) {
        if (player.level.isClientSide) return;
        LivingEntity chained = findChainTarget(player, target);
        if (chained == null) return;
        float damage = (toolDamage + radianceDamage) * CHAIN_DAMAGE_RATIO;
        chained.invulnerableTime = 0;
        chained.hurt(ElementalDamageSource.electrified(player), damage);
        chained.invulnerableTime = 0;
        spawnChainParticles(player, target, chained);
    }

    /** 在主目标周围寻找最近的、非自身、非归属玩家的可连锁目标。 */
    @Nullable
    protected LivingEntity findChainTarget(Player player, LivingEntity target) {
        AABB area = target.getBoundingBox().inflate(CHAIN_RADIUS, CHAIN_RADIUS * 0.5, CHAIN_RADIUS);
        return target.level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != target && entity != player && entity.isAlive() && !entity.isSpectator())
                .stream()
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(target)))
                .orElse(null);
    }

    /** 在两个目标之间画出电链粒子与音效。 */
    protected void spawnChainParticles(Player player, LivingEntity from, LivingEntity to) {
        if (!(player.level instanceof ServerLevel serverLevel)) return;
        Vec3 start = from.getBoundingBox().getCenter();
        Vec3 end = to.getBoundingBox().getCenter();
        int steps = 16;
        for (int i = 1; i < steps; i++) {
            Vec3 point = start.lerp(end, i / (double) steps);
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    point.x, point.y, point.z, 1, 0.05, 0.05, 0.05, 0.0);
        }
        serverLevel.sendParticles(ParticleTypes.END_ROD, end.x, end.y, end.z, 4, 0.15, 0.15, 0.15, 0.0);
        serverLevel.playSound(null, from.getX(), from.getY(), from.getZ(),
                SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.35f, 1.6f);
    }
}
