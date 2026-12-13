package com.hoshino.cti.Modifier.genre.elemental.radiance;

import com.hoshino.cti.Cti;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Collection;

/**
 * <p>计算过程：
 * <ol>
 *   <li>{@link AbstractRadianceModifier#trySpawnFlare} 先算出一个基础掣光伤害
 *       {@code baseDamage = 当前掣光值 × 350% × FLARE_DAMAGE 统计}；</li>
 *   <li>以 {@code damage = baseDamage} 开始遍历工具上的全部词条；</li>
 *   <li>每个词条收到 {@code baseDamage}（整条链开始前的原始值，常量）和 {@code damage}（前面词条累计后的当前值），
 *       返回改写后的伤害；</li>
 *   <li>遍历结束后的 {@code damage} 就是耀斑最终附带的掣光伤害。</li>
 * </ol>
 *
 * <p><b>注意</b>：重写时应基于传入的 {@code damage} 做增量/倍率计算（例如 {@code damage * 1.5f} 或
 * {@code damage + 50f}），不要直接返回一个绝对值，否则会丢弃前面词条已经累计的结果。
 */
public interface RadianceFlareDamageHook {
    /**
     * 钩子注册表。分发时通过 {@link #modifyAll} 遍历词条、按词条取钩子，
     * 只有调用了 {@code hookBuilder.addHook(this, HOOK)} 的词条才会拿到自己的实现。
     */
    ModuleHook<RadianceFlareDamageHook> RADIANCE_FLARE_DAMAGE = ModifierHooks.register(Cti.getResource("radiance_flare_damage"),
            RadianceFlareDamageHook.class, AllMerger::new,
            (tool, modifier, attacker, target, baseDamage, damage, blessed) -> damage);

    /**
     * 改写耀斑的掣光伤害。
     *
     * @param tool       施放者手持的工具
     * @param modifier   当前词条
     * @param attacker   施放者
     * @param target     耀斑追踪的目标
     * @param baseDamage 整条链开始前的原始掣光伤害（常量，供需要以原始值为基准的词条使用）
     * @param damage     进入当前词条时的伤害（前面词条累计后的结果）
     * @param blessed    耀斑生成时是否处于掣光祝福
     * @return 改写后的伤害，会作为下一个词条的输入
     */
    float modifyFlareDamage(IToolStackView tool, ModifierEntry modifier, Player attacker, LivingEntity target, float baseDamage, float damage, boolean blessed);

    static float modifyAll(IToolStackView tool, Player attacker, LivingEntity target, float baseDamage, boolean blessed) {
        float damage = baseDamage;
        for (ModifierEntry entry : tool.getModifierList()) {
            damage = entry.getHook(RADIANCE_FLARE_DAMAGE).modifyFlareDamage(tool, entry, attacker, target, baseDamage, damage, blessed);
            if (damage <= 0f) {
                return 0f;
            }
        }
        return damage;
    }

    record AllMerger(Collection<RadianceFlareDamageHook> modules) implements RadianceFlareDamageHook {
        @Override
        public float modifyFlareDamage(IToolStackView tool, ModifierEntry modifier, Player attacker, LivingEntity target,
                                       float baseDamage, float damage, boolean blessed) {
            float result = damage;
            for (RadianceFlareDamageHook hook : this.modules) {
                result = hook.modifyFlareDamage(tool, modifier, attacker, target, baseDamage, result, blessed);
            }
            return result;
        }
    }
}
