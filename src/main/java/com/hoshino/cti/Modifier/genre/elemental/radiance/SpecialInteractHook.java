package com.hoshino.cti.Modifier.genre.elemental.radiance;

import com.hoshino.cti.Cti;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Collection;

/**
 * 「只有右键效果」的工具专用的交互钩子。
 *
 * <p>匠魂自带的 {@code GeneralInteractionModifierHook}（{@link ModifierHooks#GENERAL_INTERACT}）是所有
 * 右键/蓄力工具共用的入口，工具在 {@code use} / {@code interactLivingEntity} 里派发它时无法区分
 * <p>因此这里单独注册一个上下文与 {@code GeneralInteractionModifierHook} 一致的钩子
 * <p>生命周期约定（由工具自己派发，顺序固定）：
 * <ol>
 *   <li>{@link #onUsingTick}：工具处于「使用中」时每个 tick 调用一次（可选，短按工具可以直接不调用）；</li>
 *   <li>{@link #beforeFinish}：一次真正生效的交互<b>开始结算前</b>调用一次；</li>
 *   <li>{@link #afterFinish}：同一次交互<b>结算完成后</b>调用一次，与 {@code beforeFinish} 一一配对。</li>
 * </ol>
 *
 * <p>派发示例（电击棍右键命中目标时）：
 * <pre>{@code
 * InteractFinishHook.beforeFinishAll(tool, player);
 * boolean attacked = ToolAttackUtil.attackEntity(tool, player, hand, mob, () -> 1, false);
 * if (attacked) {
 *     InteractFinishHook.afterFinishAll(tool, player);
 * }
 * }</pre>
 *
 * <p>词条侧用法：实现本接口，然后在 {@code registerHooks} 里挂上钩子即可：
 * <pre>{@code
 * @Override
 * protected void registerHooks(ModuleHookMap.Builder builder) {
 *     super.registerHooks(builder);
 *     builder.addHook(this, InteractFinishHook.INTERACT_FINISH);
 * }
 * }</pre>
 *
 * <p>注意：派发方法本身<b>不做</b>客户端/服务端判断，需要服务端结算的词条请在自己的实现里判断
 * {@code entity.level.isClientSide}；本钩子的上下文里没有「目标实体」，若效果需要目标，请在派发前把
 * 目标写进工具的 {@code persistentData}，由词条自己读取。
 */
public interface SpecialInteractHook {
    /**
     * 钩子注册表。分发时通过 {@link #onUsingTickAll} / {@link #beforeFinishAll} / {@link #afterFinishAll}
     * 遍历词条、按词条取钩子，只有调用过 {@code hookBuilder.addHook(this, INTERACT_FINISH)} 的词条
     * 才会拿到自己的实现；未实现该接口的词条会被 {@code hasHook} 跳过。
     */
    ModuleHook<SpecialInteractHook> INTERACT_FINISH = ModifierHooks.register(Cti.getResource("interact_finish"),
            SpecialInteractHook.class, AllMerger::new,
            new SpecialInteractHook() {});

    /**
     * 工具处于使用中时每个 tick 调用一次。
     *
     * @param tool     工具
     * @param modifier 当前词条
     * @param entity   使用者（右键工具的持有者）
     */
    default void onUsingTick(IToolStackView tool, ModifierEntry modifier, LivingEntity entity) {
    }

    /**
     * 一次真正生效的交互开始结算前调用一次。
     *
     * @param tool     工具
     * @param modifier 当前词条
     * @param entity   使用者
     */
    default void beforeFinish(IToolStackView tool, ModifierEntry modifier, LivingEntity entity) {
    }

    /**
     * 与 {@link #beforeFinish} 配对：同一次交互结算完成后调用一次。
     *
     * @param tool     工具
     * @param modifier 当前词条
     * @param entity   使用者
     */
    default void afterFinish(IToolStackView tool, ModifierEntry modifier, LivingEntity entity) {
    }

    /**
     * 向工具上所有实现了本钩子的词条派发 {@link #onUsingTick}。
     */
    static void onUsingTickAll(IToolStackView tool, LivingEntity entity) {
        for (ModifierEntry entry : tool.getModifierList()) {
            if (entry.getModifier().getHooks().hasHook(INTERACT_FINISH)) {
                entry.getHook(INTERACT_FINISH).onUsingTick(tool, entry, entity);
            }
        }
    }

    /**
     * 向工具上所有实现了本钩子的词条派发 {@link #beforeFinish}。
     */
    static void beforeFinishAll(IToolStackView tool, LivingEntity entity) {
        for (ModifierEntry entry : tool.getModifierList()) {
            if (entry.getModifier().getHooks().hasHook(INTERACT_FINISH)) {
                entry.getHook(INTERACT_FINISH).beforeFinish(tool, entry, entity);
            }
        }
    }

    /**
     * 向工具上所有实现了本钩子的词条派发 {@link #afterFinish}。
     */
    static void afterFinishAll(IToolStackView tool, LivingEntity entity) {
        for (ModifierEntry entry : tool.getModifierList()) {
            if (entry.getModifier().getHooks().hasHook(INTERACT_FINISH)) {
                entry.getHook(INTERACT_FINISH).afterFinish(tool, entry, entity);
            }
        }
    }

    /**
     * 多个词条同时实现本钩子时的合并器：本钩子的三个方法都没有返回值，逐个调用即可。
     */
    record AllMerger(Collection<SpecialInteractHook> modules) implements SpecialInteractHook {
        @Override
        public void onUsingTick(IToolStackView tool, ModifierEntry modifier, LivingEntity entity) {
            for (SpecialInteractHook hook : this.modules) {
                hook.onUsingTick(tool, modifier, entity);
            }
        }

        @Override
        public void beforeFinish(IToolStackView tool, ModifierEntry modifier, LivingEntity entity) {
            for (SpecialInteractHook hook : this.modules) {
                hook.beforeFinish(tool, modifier, entity);
            }
        }

        @Override
        public void afterFinish(IToolStackView tool, ModifierEntry modifier, LivingEntity entity) {
            for (SpecialInteractHook hook : this.modules) {
                hook.afterFinish(tool, modifier, entity);
            }
        }
    }
}
