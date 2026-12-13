package com.hoshino.cti.content.radianceSystem;

import com.hoshino.cti.Cti;
import com.hoshino.cti.Entity.Projectiles.RadianceFlareEntity;
import com.hoshino.cti.Modifier.genre.elemental.radiance.AbstractRadianceModifier;
import com.hoshino.cti.Modifier.genre.elemental.radiance.RadianceStats;
import com.hoshino.cti.register.CtiAttributes;
import com.hoshino.cti.register.CtiEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/**
 * 掣光流派的资源读写入口。
 * <p>
 * 掣光值存在「工具」上（工具自带的持久化数据 {@code getPersistentData()} 里），
 * 而不是玩家身上：换一把工具就是另一套资源，工具本身被摧毁/丢弃时资源也随之消失，
 * 与灼热流派的「热量」存法一致。工具不会主动写玩家的持久化数据。
 * <p>
 * 掣光值的上限 = 该工具流派统计里的 {@code capacityStat}，其数值由匠魂 ToolStats 的三区公式算出：
 * {@code (基础 50 + 基础区加成) × (1 + 乘区加成之和) × 独立乘区各加成之积}。
 * 因此同一把工具的上限是固定的，词条等级变化时上限会立即跟着变。
 */
public final class RadianceHandler {
    private RadianceHandler() {
    }

    /** 掣光值（0~上限）在工具持久化数据中的键。 */
    public static final ResourceLocation KEY_RADIANCE = Cti.getResource("radiance_value");
    /** 上一次「即时使用」结算时的玩家 tick，用于保证一次右键只结算一次。 */
    public static final ResourceLocation KEY_INSTANT_USE_TICK = Cti.getResource("radiance_instant_use_tick");

    /** 没有任何词条加成时，工具初始的掣光值上限（同时也是 {@code RadianceStats.CAPACITY} 的默认值）。 */
    public static final float BASE_MAX_RADIANCE = RadianceStats.DEFAULT_CAPACITY;
    /** 数值存储的硬上限，仅用于防止溢出。 */
    public static final float STORAGE_MAX_RADIANCE = 1000f;

    /** 掣光祝福所需的掣光值比例。 */
    public static final float BLESSING_THRESHOLD_RATIO = 0.6f;
    /** 触发耀斑所需的掣光值比例。 */
    public static final float FLARE_THRESHOLD_RATIO = 0.25f;
    /** 掣光祝福命中时回复的最大生命比例。 */
    public static final float BLESSING_HEAL_RATIO = 0.05f;

    /** 耀斑生成点在目标周围的最小水平距离（格）。 */
    public static final double FLARE_SPAWN_RADIUS_MIN = 4.0;
    /** 耀斑生成点在目标周围的最大水平距离（格）。 */
    public static final double FLARE_SPAWN_RADIUS_MAX = 6.0;

    // ============================ 掣光值 ============================

    /**
     * 该工具当前的掣光值上限。
     * <p>
     * 数值由 {@link RadianceStats#CAPACITY} 直接给出，计算方式就是匠魂
     * ToolStats 的标准三区算法：{@code (基础 + 基础区加成) × (1 + 乘区加成之和) × 独立乘区各加成之积}。
     * 旧存档里没有该统计的工具会读到 0，这里回退成基础上限。
     */
    public static float getMaxRadiance(IToolStackView tool) {
        float max = tool.getStats().get(RadianceStats.CAPACITY);
        return Math.max(1f, max > 0f ? max : BASE_MAX_RADIANCE);
    }

    /**
     * 把玩家主手工具当前的掣光值上限同步到 {@code cti:max_radiance} 属性上，仅用于显示。
     * <p>
     * 不改动算法本身：{@link #getMaxRadiance(IToolStackView)} 依旧直接读工具统计。
     * 这里只是把算出来的结果写进玩家属性面板（没拿掣光工具时写回基础上限 50），
     * 之后如果要做「属性也能加上限」，在那个基础上再叠属性修正即可。
     */
    public static void syncMaxRadianceAttribute(Player player) {
        var instance = player.getAttribute(CtiAttributes.MAX_RADIANCE.get());
        if (instance == null) return;
        float cap = BASE_MAX_RADIANCE;
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof IModifiable) {
            IToolStackView tool = ToolStack.from(stack);
            if (hasRadianceModifier(tool)) {
                cap = getMaxRadiance(tool);
            }
        }
        if (instance.getBaseValue() != cap) {
            instance.setBaseValue(cap);
        }
    }

    /** 该工具当前的掣光值（已按上限裁剪，避免更换词条后旧数据溢出）。 */
    public static float getRadiance(IToolStackView tool) {
        float stored = tool.getPersistentData().getFloat(KEY_RADIANCE);
        return Mth.clamp(stored, 0f, getMaxRadiance(tool));
    }

    /** 当前掣光值占上限的比例（0~1）。 */
    public static float getRadianceRatio(IToolStackView tool) {
        return Mth.clamp(getRadiance(tool) / getMaxRadiance(tool), 0f, 1f);
    }

    /**
     * 增加掣光值并返回增加后的数值。增长不会超过当前上限；
     * 是否触发掣光过载由调用方（词条）判定，因为过载需要词条提供专有技能。
     */
    public static float addRadiance(IToolStackView tool, float amount) {
        float max = getMaxRadiance(tool);
        float value = Mth.clamp(getRadiance(tool) + amount, 0f, max);
        tool.getPersistentData().putFloat(KEY_RADIANCE, value);
        return value;
    }

    /** 直接设置掣光值（会按上限与存储上限裁剪）。 */
    public static void setRadiance(IToolStackView tool, float value) {
        tool.getPersistentData().putFloat(KEY_RADIANCE, Mth.clamp(value, 0f, Math.min(getMaxRadiance(tool), STORAGE_MAX_RADIANCE)));
    }

    /** 清空掣光值（同时移除 NBT 键，让工具重新变成「没有掣光值」的状态）。 */
    public static void clearRadiance(IToolStackView tool) {
        tool.getPersistentData().remove(KEY_RADIANCE);
    }

    // ============================ 掣光祝福 ============================

    /** 该工具是否处于掣光祝福状态（掣光值达到上限的 60%）。 */
    public static boolean hasBlessing(IToolStackView tool) {
        return getRadianceRatio(tool) >= BLESSING_THRESHOLD_RATIO;
    }

    /** 掣光祝福：掣光伤害命中时回复最大生命的一定比例。 */
    public static void applyBlessingHeal(LivingEntity attacker) {
        attacker.heal(attacker.getMaxHealth() * BLESSING_HEAL_RATIO);
    }

    // ============================ 耀斑 ============================

    /**
     * 在目标周围 4~6 格的环形区域里挑一个空位生成耀斑光柱。
     * <p>
     * 高度取「目标上方两格」到该处地面之间的随机值，让光柱的根部看起来是从地面附近竖起来的。
     *
     * @param owner          耀斑的归属玩家（伤害来源）
     * @param target         耀斑追踪的目标
     * @param toolDamage     耀斑附带的“全额工具伤害”
     * @param radianceDamage 耀斑额外附带的掣光伤害
     * @param blessed        生成时是否处于掣光祝福（命中后回血）
     */
    public static void spawnFlare(Player owner, LivingEntity target, float toolDamage, float radianceDamage, boolean blessed) {
        Level level = owner.level;
        if (level.isClientSide) return;
        Vec3 fallback = null;
        for (int attempt = 0; attempt < 10; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0;
            double radius = FLARE_SPAWN_RADIUS_MIN + level.random.nextDouble() * (FLARE_SPAWN_RADIUS_MAX - FLARE_SPAWN_RADIUS_MIN);
            double x = target.getX() + Math.cos(angle) * radius;
            double z = target.getZ() + Math.sin(angle) * radius;
            double groundY = findGroundY(level, target, x, z);
            double topY = target.getY() + 2.0;
            double y = groundY + level.random.nextDouble() * Math.max(0.25, topY - groundY);
            Vec3 pos = new Vec3(x, y, z);
            if (fallback == null) fallback = pos;
            if (isFreeSpot(level, pos)) {
                spawnFlareAt(owner, target, toolDamage, radianceDamage, blessed, pos);
                return;
            }
        }
        if (fallback != null) {
            spawnFlareAt(owner, target, toolDamage, radianceDamage, blessed, fallback);
        }
    }

    /** 射线向下探测生成点处的地面高度。 */
    private static double findGroundY(Level level, LivingEntity target, double x, double z) {
        Vec3 from = new Vec3(x, target.getY() + 2.0, z);
        Vec3 to = new Vec3(x, target.getY() - 8.0, z);
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, target));
        if (hit.getType() == HitResult.Type.MISS) {
            return target.getY();
        }
        return Math.min(hit.getLocation().y, target.getY() + 2.0);
    }

    /** 生成点上下两格都不能有碰撞体积，避免光柱从方块内部冒出来。 */
    private static boolean isFreeSpot(Level level, Vec3 pos) {
        BlockPos blockPos = new BlockPos(Mth.floor(pos.x), Mth.floor(pos.y), Mth.floor(pos.z));
        return level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty()
                && level.getBlockState(blockPos.above()).getCollisionShape(level, blockPos.above()).isEmpty();
    }

    /** 在指定位置生成一道耀斑，供正式词条自定义生成点（例如固定正上方）时调用。 */
    public static void spawnFlareAt(Player owner, LivingEntity target, float toolDamage, float radianceDamage, boolean blessed, Vec3 spawnPos) {
        Level level = owner.level;
        if (level.isClientSide) return;
        RadianceFlareEntity flare = new RadianceFlareEntity(CtiEntity.RADIANCE_FLARE.get(), level);
        flare.setOwner(owner);
        flare.setToolDamage(toolDamage);
        flare.setRadianceDamage(radianceDamage);
        flare.setBlessed(blessed);
        flare.setTargetEntity(target);
        flare.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        flare.setOldPosAndRot();
        level.addFreshEntity(flare);
    }

    /**
     * 掣光光束命中目标后的回调分发：把这次命中的伤害信息转交给施放者手持工具上的全部掣光流派词条。
     * <p>
     * 由 {@link RadianceFlareEntity} 在命中结算之后调用，词条侧通过
     * {@link AbstractRadianceModifier#onFlareHit} 接收，用来实现溅射、连锁、附加状态等效果。
     *
     * @param owner          施放者
     * @param target         被命中的目标
     * @param toolDamage     这次掣光光束附带的全额工具伤害
     * @param radianceDamage 这次掣光光束附带的掣光光束伤害
     */
    public static void dispatchFlareHit(Player owner, LivingEntity target, float toolDamage, float radianceDamage) {
        if (owner.level.isClientSide) return;
        ItemStack stack = owner.getMainHandItem();
        if (!(stack.getItem() instanceof IModifiable)) return;
        IToolStackView tool = ToolStack.from(stack);
        for (ModifierEntry entry : tool.getModifierList()) {
            if (entry.getModifier() instanceof AbstractRadianceModifier modifier) {
                modifier.onFlareHit(tool, entry, owner, target, toolDamage, radianceDamage);
            }
        }
    }

    /** 工具上是否至少带有一个掣光流派词条。 */
    public static boolean hasRadianceModifier(IToolStackView tool) {
        for (ModifierEntry entry : tool.getModifierList()) {
            if (entry.getModifier() instanceof AbstractRadianceModifier) {
                return true;
            }
        }
        return false;
    }

    /**
     * 尝试释放主手工具上的掣光过载（过载快捷键 X 的服务端入口）。
     * <p>
     * 要求工具带掣光词条且掣光值已满；成功时清空全部掣光值，并依次触发工具上<b>所有</b>
     * 掣光流派词条的过载技能（不再只触发列表里的第一个）。
     *
     * @return 是否成功释放
     */
    public static boolean tryOverload(Player player) {
        if (player.level.isClientSide) return false;
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof IModifiable)) return false;
        IToolStackView tool = ToolStack.from(stack);
        if (!hasRadianceModifier(tool)) return false;
        if (getRadiance(tool) < getMaxRadiance(tool)) return false;
        clearRadiance(tool);
        for (ModifierEntry entry : tool.getModifierList()) {
            if (entry.getModifier() instanceof AbstractRadianceModifier modifier) {
                modifier.triggerOverload(tool, entry, player);
            }
        }
        return true;
    }
}
