package com.hoshino.cti.Modifier.genre.elemental.radiance;

import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.content.radianceSystem.RadianceHandler;
import com.hoshino.cti.register.CtiEntityTickers;
import com.marth7th.solidarytinker.tools.tinkeritem.ElectricBatons;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.PerceptionRapier;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

/**
 * 掣光流派的机制基类：把「右键使用积累掣光值 → 掣光值达标生成耀斑 → 掣光过载」整套流程固化下来。
 * <p>
 * 继承链：{@code 正式词条 → AbstractRadianceModifier → BasicRadianceModifier → Modifier}。
 * 其中 {@link BasicRadianceModifier} 负责注册流派统计（{@link RadianceStats}）与流派说明，
 * 本类负责流程与扩展点，正式词条只需要实现 {@link #onRadianceOverload}，再按需重写下面这些方法：
 * <ul>
 *   <li>单次触发：{@link #onToolUse}、{@link #getInstantRadianceGain}、{@link #onInstantUse}；</li>
 *   <li>持续使用：{@link #onUsingTick}、{@link #getContinuousRadianceGain}、{@link #onContinuousUseTick}、{@link #onUseStop}；</li>
 *   <li>耀斑：{@link #getFlareRadianceRatio}、{@link #getFlareCooldownTicks}、
 *       {@link RadianceFlareDamageHook}（真正的匠魂钩子：词条实现接口并在 registerHooks 里 addHook 后才参与链式改写）、
 *       {@link #onFlareSpawned}、{@link #onFlareHit}；</li>
 *   <li>过载：{@link #onRadianceOverload}（必须实现）。</li>
 * </ul>
 * 资源（掣光值）本身存在工具上，由 {@link RadianceHandler} 读写，本类只决定「什么时候、加多少」。
 * <p>
 * 本类不定义使用时长、不主动开启使用状态：工具本身已经有右键/蓄力逻辑，这里只是挂在它已有的使用流程上扩写。
 * 需要持续积累的武器（如无限蓄力类）在自己的 onUseTick 里派发本钩子即可；没有使用时长的武器走单次触发。
 * <p>
 * 所有继承来的流派比例加成都通过 {@code tool.getStats()} 读取，因此子类只要在
 * {@link BasicRadianceModifier#addToolStats(IToolContext, ModifierEntry, ModifierStatsBuilder)} 里直接写
 * {@link RadianceStats} 的 {@code add}/{@code percent}/{@code multiply}，就会影响这里的所有倍率。
 */
public abstract class AbstractRadianceModifier extends BasicRadianceModifier implements GeneralInteractionModifierHook, MeleeHitModifierHook {
    /** 即时使用完毕时获得的掣光值，按掣光值上限的百分比计算。 */
    public static final float INSTANT_RADIANCE_RATIO = 0.3f;
    /** 持续使用每 {@link #CONTINUOUS_STEP_TICKS} tick 获得的掣光值，按掣光值上限的百分比计算。 */
    public static final float CONTINUOUS_RADIANCE_RATIO = 0.02f;
    /** 持续使用的积累间隔（tick）。 */
    public static final int CONTINUOUS_STEP_TICKS = 3;
    /** 耀斑附带的掣光伤害 = 当前掣光值 × 该比例。 */
    public static final float FLARE_RADIANCE_RATIO = 3.5f;
    /** 耀斑冷却（tick）。 */
    public static final int FLARE_COOLDOWN_TICKS = 20;
    /** 工具持久化数据里记录「上一次即时结算的玩家 tick」的键，用于防止同一次右键被多个词条重复结算。 */
    private static final ResourceLocation KEY_INSTANT_USE_TICK = RadianceHandler.KEY_INSTANT_USE_TICK;

    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.GENERAL_INTERACT,ModifierHooks.MELEE_HIT);
    }

    // ============================ 使用方式 ============================

    /** 掣光流派词条只对这几类工具生效。 */
    public static boolean validTool(IToolStackView tool) {
        var item = tool.getItem();
        return !(item instanceof SoulGe) && !(item instanceof PerceptionRapier) && !(item instanceof ElectricBatons) && !(item instanceof IonizedCannon);
    }

    /**
     * 右键触发（单次）：只在工具自身已有的右键流程上追加一次掣光积累。
     * <p>
     * 这里不调用 {@code startUsing}：使用状态与使用时长由工具本身决定，本类不替工具开启使用，
     * 也不覆盖工具自己的蓄力逻辑。需要持续积累的工具请在它自己的 onUseTick 中派发
     * {@link #onUsingTick(IToolStackView, ModifierEntry, LivingEntity, int)}。
     */
    @Override
    public @NotNull InteractionResult onToolUse(IToolStackView tool, ModifierEntry modifier, Player player, InteractionHand hand, InteractionSource source) {
        if (validTool(tool)) return InteractionResult.PASS;
        if (source != InteractionSource.RIGHT_CLICK) return InteractionResult.PASS;

        if (!player.level.isClientSide && markInstantUse(tool, player)) {
            gainRadiance(tool, modifier, player, getInstantRadianceGain(tool, modifier, player));
            onInstantUse(tool, modifier, player);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * 一次即时使用只结算一次：无论工具上有几个掣光词条、也无论钩子被派发几次，
     * 同一 tick 内只有第一次调用会拿到 true。
     */
    private static boolean markInstantUse(IToolStackView tool, Player player) {
        var data = tool.getPersistentData();
        // 存 tick + 1：避免「键不存在时 getInt 返回 0」与玩家 tickCount 为 0 的情况混淆
        int tick = player.tickCount + 1;
        if (data.getInt(KEY_INSTANT_USE_TICK) == tick) {
            return false;
        }
        data.putInt(KEY_INSTANT_USE_TICK, tick);
        return true;
    }

    /** 即时使用时的掣光值获取量（上限的 30%，再乘获取倍率）。 */
    public float getInstantRadianceGain(IToolStackView tool, ModifierEntry modifier, Player player) {
        return RadianceHandler.getMaxRadiance(tool) * INSTANT_RADIANCE_RATIO * getRadianceGainMultiplier(tool);
    }

    /** 即时使用结算完成后的扩展点，默认什么都不做。 */
    public void onInstantUse(IToolStackView tool, ModifierEntry modifier, Player player) {
    }

    // ============================ 持续使用 ============================

    /** 持续使用每个积累间隔的掣光值获取量：每次补充掣光值上限的 2%。 */
    public float getContinuousRadianceGain(IToolStackView tool, ModifierEntry modifier, Player player) {
        return RadianceHandler.getMaxRadiance(tool) * CONTINUOUS_RADIANCE_RATIO * getRadianceGainMultiplier(tool);
    }

    /**
     * 使用中的每个 tick 都会走到这里（由工具自己的使用流程派发），每 {@link #CONTINUOUS_STEP_TICKS} tick 结算一次。
     * 不根据「已使用 tick」计算任何东西：持续蓄力类工具的使用时长可能是无上限的，按 tick 计数即可。
     */
    @Override
    public void onUsingTick(IToolStackView tool, ModifierEntry modifier, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player) || player.level.isClientSide) {
            return;
        }
        if (validTool(tool)) {
            return;
        }
        if (entity.tickCount % CONTINUOUS_STEP_TICKS != 0) {
            return;
        }
        gainRadiance(tool, modifier, player, getContinuousRadianceGain(tool, modifier, player));
        onContinuousUseTick(tool, modifier, player);
    }

    /** 持续使用每个积累间隔的扩展点，默认什么都不做。 */
    public void onContinuousUseTick(IToolStackView tool, ModifierEntry modifier, Player player) {
    }

    @Override
    public void onStoppedUsing(IToolStackView tool, ModifierEntry modifier, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player && !player.level.isClientSide) {
            onUseStop(tool, modifier, player, timeLeft);
        }
    }

    /** 松开右键、结束持续使用时的扩展点，默认什么都不做。 */
    public void onUseStop(IToolStackView tool, ModifierEntry modifier, Player player, int timeLeft) {
    }

    // ============================ 伤害积累与耀斑 ============================

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damage) {
        if (!(context.getAttacker() instanceof Player player) || player.level.isClientSide) {
            return;
        }
        LivingEntity target = context.getLivingTarget();
        if (target == null) {
            return;
        }
        trySpawnFlare(tool, modifier, player, target);
    }

    /**
     * 若掣光值 ≥ 25% 且不在冷却中，则在目标周围生成一道耀斑。
     */
    protected void trySpawnFlare(IToolStackView tool, ModifierEntry modifier, Player player, LivingEntity target) {
        Level level = player.level;
        if (level.isClientSide) return;
        float radiance = RadianceHandler.getRadiance(tool);
        if (radiance < RadianceHandler.getMaxRadiance(tool) * RadianceHandler.FLARE_THRESHOLD_RATIO) return;
        if (EntityTickerManager.getInstance(player).hasTicker(CtiEntityTickers.RADIANCE_FLARE_CD.get())) return;

        float toolDamage = ToolAttackUtil.getAttributeAttackDamage(tool, player, EquipmentSlot.MAINHAND);
        boolean blessed = RadianceHandler.hasBlessing(tool);
        // 基础掣光伤害 = 当前掣光值 × 350%（getFlareRadianceRatio），再统一乘一次 FLARE_DAMAGE 统计；
        // 之后的词条级修正交给 RadianceFlareDamageHook 按词条顺序折叠（写法同匠魂 MeleeDamageHook）
        float radianceDamage = radiance * this.getFlareRadianceRatio(tool, modifier, player)
                * (1f + tool.getStats().get(RadianceStats.FLARE_DAMAGE));
        radianceDamage = RadianceFlareDamageHook.modifyAll(tool, player, target, radianceDamage, blessed);
        RadianceHandler.spawnFlare(player, target, toolDamage, radianceDamage, blessed);
        EntityTickerManager.getInstance(player).addTickerSimple(
                new EntityTickerInstance(CtiEntityTickers.RADIANCE_FLARE_CD.get(), 1, this.getFlareCooldownTicks(tool, modifier, player)));
        onFlareSpawned(tool, modifier, player, target, toolDamage, radianceDamage);
    }

    /** 耀斑掣光伤害相对于当前掣光值的比例。 */
    private float getFlareRadianceRatio(IToolStackView tool, ModifierEntry modifier, Player player) {
        return FLARE_RADIANCE_RATIO;
    }

    /** 耀斑冷却（tick，已计入流派冷却倍率，最低 1 tick）。 */
    public int getFlareCooldownTicks(IToolStackView tool, ModifierEntry modifier, Player player) {
        float factor = tool.getStats().get(RadianceStats.FLARE_COOLDOWN);
        return Math.max(1, Math.round(FLARE_COOLDOWN_TICKS * factor));
    }

    /** 掣光获取倍率（含流派加成）。 */
    public float getRadianceGainMultiplier(IToolStackView tool) {
        return 1f + tool.getStats().get(RadianceStats.GAIN);
    }

    /** 耀斑生成后的扩展点，默认什么都不做。 */
    public void onFlareSpawned(IToolStackView tool, ModifierEntry modifier, Player player, LivingEntity target, float toolDamage, float radianceDamage) {
    }

    /**
     * 掣光光束（耀斑）真正命中目标时的扩展点，默认什么都不做。
     * <p>
     * 由 {@link RadianceHandler#dispatchFlareHit} 在命中结算之后回调，工具当前的每个掣光流派词条都会收到一次，
     * 适合做溅射、连锁、附加状态等「命中后」效果。
     *
     * @param target         被掣光光束命中的目标
     * @param toolDamage     掣光光束附带的全额工具伤害
     * @param radianceDamage 掣光光束附带的掣光光束伤害
     */
    public void onFlareHit(IToolStackView tool, ModifierEntry modifier, Player player, LivingEntity target, float toolDamage, float radianceDamage) {
    }

    // ============================ 过载 ============================

    /**
     * 掣光过载（流派专有技能）的实际效果。
     * <p>
     * 过载不由掣光值满溢自动触发，而是玩家按下过载快捷键时，由
     * {@link RadianceHandler#tryOverload(Player)} 统一校验掣光值已满、清空掣光值，
     * 再把工具上<b>所有</b>掣光流派词条的过载依次触发一遍。
     * 子类在这里实现自己的过载技能即可；本方法不负责满值校验，也不清空资源。
     */
    public abstract void onRadianceOverload(IToolStackView tool, ModifierEntry modifier, Player player);

    /**
     * 触发本词条的过载技能。满值校验与掣光值清空由 {@link RadianceHandler#tryOverload(Player)} 统一完成，
     * 这样同一把工具上的多个掣光词条可以在一次过载里全部生效。
     */
    public void triggerOverload(IToolStackView tool, ModifierEntry modifier, Player player) {
        if (player.level.isClientSide) {
            return;
        }
        onRadianceOverload(tool, modifier, player);
    }

    // ============================ 资源读写 ============================

    /**
     * 增加掣光值，只做封顶；满溢时不再自动触发过载——过载改为玩家按快捷键主动释放
     * （见 {@link RadianceHandler#tryOverload(Player)}）。
     */
    protected void gainRadiance(IToolStackView tool, ModifierEntry modifier, Player player, float amount) {
        if (amount <= 0f) return;
        RadianceHandler.addRadiance(tool, amount);
    }
}
