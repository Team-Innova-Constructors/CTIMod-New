package com.hoshino.cti.Modifier.genre.elemental.radiance;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

import java.util.List;

/**
 * 掣光威光：掣光流派的第二个正式词条，围绕「掣光光束」本身做强化。
 * <ul>
 *   <li>每级 +20% 掣光光束伤害；</li>
 *   <li>每级 +20% 掣光值上限（乘区）；</li>
 *   <li>掣光光束命中敌人时，向周围 5 格内的其他生物（Mob）溅射相当于掣光光束伤害 20% 的间接魔法伤害，
 *       该伤害无视无敌帧；</li>
 *   <li>掣光过载：消耗全部掣光值，对周围 6 格内所有生物造成一次 300% 工具伤害的间接魔法伤害。</li>
 * </ul>
 */
public class LightningMajestyModifier extends AbstractRadianceModifier implements RadianceFlareDamageHook {
    /** 每级提升的掣光光束伤害比例。 */
    public static final float DAMAGE_BONUS_PER_LEVEL = 0.2f;
    /** 每级提升的掣光值上限乘区（比例，0.1 = +10%）。 */
    public static final float CAPACITY_PERCENT_PER_LEVEL = 0.2f;
    /** 本词条提供的掣光获取效率（每个词条只计一次，不随等级叠加）。 */
    public static final float GAIN_EFFICIENCY = 0.2f;

    /** 溅射半径（以被命中的目标为中心，格）。 */
    public static final double SPLASH_RADIUS = 5.0;
    /** 溅射伤害占掣光光束伤害的比例。 */
    public static final float SPLASH_DAMAGE_RATIO = 0.2f;
    /** 掣光过载的作用半径（格）。 */
    public static final double OVERLOAD_RADIUS = 6.0;
    /** 掣光过载的垂直作用范围（格）。 */
    public static final double OVERLOAD_VERTICAL = 3.0;
    /** 掣光过载伤害占工具伤害的比例。 */
    public static final float OVERLOAD_DAMAGE_RATIO = 3.0f;

    /** 过载爆开的烟花粒子数量。 */
    public static final int OVERLOAD_FIREWORK_PARTICLES = 100;
    /** 过载烟花粒子的初速度（格/tick）。 */
    public static final double OVERLOAD_FIREWORK_SPEED = 0.85D;



    /** 注册耀斑伤害钩子：真正的匠魂 ModuleHook，必须在这里显式 addHook 才会参与链式改写。 */
    @Override
    public void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, RadianceFlareDamageHook.RADIANCE_FLARE_DAMAGE);
    }

    /** 每级 +20% 掣光值上限（乘区）、+20% 掣光获取效率，写法与匠魂 ToolStats 一致。 */
    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        RadianceStats.CAPACITY.percent(builder, CAPACITY_PERCENT_PER_LEVEL * modifier.getLevel());
        RadianceStats.GAIN.add(builder, GAIN_EFFICIENCY);
    }

    /**
     * 掣光光束伤害按等级提升，统一由 {@link RadianceFlareDamageHook} 链式管理：
     * 在传入的 {@code damage}（前面词条累计后的值）上乘本词条的等级倍率。
     */
    @Override
    public float modifyFlareDamage(IToolStackView tool, ModifierEntry modifier, Player attacker, LivingEntity target,
                                   float baseDamage, float damage, boolean blessed) {
        return damage * (1f + DAMAGE_BONUS_PER_LEVEL * modifier.getLevel());
    }

    /**
     * 掣光过载：释放全部掣光值（由基类清空），对周围 6 格内所有生物造成一次 300% 工具伤害的间接魔法伤害。
     * <p>
     * 伤害无视无敌帧，每个生物只结算一次；同时向每个目标拉出一道电弧作为表现。
     */
    @Override
    public void onRadianceOverload(IToolStackView tool, ModifierEntry modifier, Player player) {
        if (player.level.isClientSide) {
            return;
        }
        float toolDamage = ToolAttackUtil.getAttributeAttackDamage(tool, player, EquipmentSlot.MAINHAND);
        float damage = toolDamage * OVERLOAD_DAMAGE_RATIO;
        if (damage <= 0f) {
            return;
        }

        AABB area = player.getBoundingBox().inflate(OVERLOAD_RADIUS, OVERLOAD_VERTICAL, OVERLOAD_RADIUS);
        List<LivingEntity> targets = player.level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !entity.isSpectator());
        for (LivingEntity entity : targets) {
            entity.invulnerableTime = 0;
            entity.hurt(DamageSource.indirectMagic(player, player), damage);
            entity.invulnerableTime = 0;
            spawnOverloadParticles(player, entity);
        }
        playOverloadEffects(player);
    }

    /** 从玩家眼睛到目标之间拉出一道电弧，并在目标身上炸开火花。 */
    protected void spawnOverloadParticles(Player player, LivingEntity entity) {
        if (!(player.level instanceof ServerLevel serverLevel)) return;
        Vec3 from = player.getEyePosition();
        Vec3 to = entity.getBoundingBox().getCenter();
        int steps = 12;
        for (int i = 1; i <= steps; i++) {
            Vec3 point = from.add(to.subtract(from).scale(i / (double) steps));
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z,
                    1, 0.05D, 0.05D, 0.05D, 0.02D);
        }
        serverLevel.sendParticles(ParticleTypes.END_ROD, to.x, to.y, to.z, 4, 0.2D, 0.2D, 0.2D, 0.02D);
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, 8, 0.3D, 0.3D, 0.3D, 0.08D);
    }

    /** 过载释放瞬间的表现：以玩家胸口为中心炸开一颗球形烟花 + 落雷音效。 */
    protected void playOverloadEffects(Player player) {
        if (!(player.level instanceof ServerLevel serverLevel)) return;
        Vec3 center = player.position().add(0.0D, player.getBbHeight() * 0.5D, 0.0D);
        // 黄金螺旋在球面上均匀取点，粒子从中心同时向四面八方炸开，形成原版球形烟花那种爆开效果。
        // 服务端 sendParticles 的 count=0 分支正好是「在指定位置生成 1 个粒子、xDist/yDist/zDist 作为初速度」。
        double goldenAngle = Math.PI * (3.0D - Math.sqrt(5.0D));
        for (int i = 0; i < OVERLOAD_FIREWORK_PARTICLES; i++) {
            double y = 1.0D - 2.0D * (i + 0.5D) / OVERLOAD_FIREWORK_PARTICLES;
            double ringRadius = Math.sqrt(Math.max(0.0D, 1.0D - y * y));
            double angle = goldenAngle * i;
            double speed = OVERLOAD_FIREWORK_SPEED * (0.8D + player.getRandom().nextDouble() * 0.25D);
            serverLevel.sendParticles(ParticleTypes.FIREWORK,
                    center.x, center.y, center.z, 0,
                    Math.cos(angle) * ringRadius * speed, y * speed, Math.sin(angle) * ringRadius * speed, 1.0D);
        }
        serverLevel.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        serverLevel.playSound(null, center.x, center.y, center.z,
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.45F, 1.4F);
        serverLevel.playSound(null, center.x, center.y, center.z,
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6F, 1.7F);
    }

    @Override
    public void onFlareHit(IToolStackView tool, ModifierEntry modifier, Player player, LivingEntity target, float toolDamage, float radianceDamage) {
        if (player.level.isClientSide) return;
        float splashDamage = radianceDamage * SPLASH_DAMAGE_RATIO;
        if (splashDamage <= 0f) return;
        AABB area = target.getBoundingBox().inflate(SPLASH_RADIUS, SPLASH_RADIUS * 0.5, SPLASH_RADIUS);
        List<Mob> surrounding = target.level.getEntitiesOfClass(Mob.class, area, mob ->  mob.isAlive() && !mob.isSpectator());
        for (Mob mob : surrounding) {
            mob.invulnerableTime = 0;
            mob.hurt(DamageSource.indirectMagic(player, null), splashDamage);
            mob.invulnerableTime = 0;
            spawnSplashParticles(player, mob);
        }
        if (!surrounding.isEmpty()) {
            playSplashSound(player, target);
        }
    }

    /** 在每一个被溅射到的生物身上亮一下电火花。 */
    protected void spawnSplashParticles(Player player, Mob mob) {
        if (!(player.level instanceof ServerLevel serverLevel)) return;
        Vec3 center = mob.getBoundingBox().getCenter();
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z,
                6, 0.25, 0.25, 0.25, 0.05);
        serverLevel.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z,
                2, 0.15, 0.15, 0.15, 0.0);
    }

    /** 溅射时的音效，音量压低，避免与耀斑本身的命中音效打架。 */
    protected void playSplashSound(Player player, LivingEntity target) {
        if (!(player.level instanceof ServerLevel serverLevel)) return;
        Vec3 center = target.getBoundingBox().getCenter();
        serverLevel.playSound(null, center.x, center.y, center.z,
                SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.3f, 1.8f);
    }
}
