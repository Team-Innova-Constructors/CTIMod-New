package com.hoshino.cti.util;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.damagesource.IndirectEntityDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public class DamageSourceUtil {
    public static EntityDamageSource sourced(DamageSource source, Entity entity, @Nullable LivingEntity cause) {
        return new IndirectEntityDamageSource(source.msgId, entity, cause);
    }

    /**
     * 为带有 "wick" 标签的目标构造不修改原单例的伤害源副本，并附加穿透无敌与穿透魔法抗性标记。
     * 仅复制原版三种标准 DamageSource 实现；自定义模组子类保持原实例不修改，由 Mixin 侧兜底生效。
     */
    public static DamageSource copyWithWickBypass(DamageSource source) {
        if (source == null || (source.isBypassInvul() && source.isBypassMagic())) {
            return source;
        }
        Class<?> clazz = source.getClass();
        if (clazz == DamageSource.class) {
            return new CopiedDamageSource(source, true, true);
        }
        if (clazz == EntityDamageSource.class) {
            return new CopiedEntityDamageSource((EntityDamageSource) source, true, true);
        }
        if (clazz == IndirectEntityDamageSource.class) {
            return new CopiedIndirectEntityDamageSource((IndirectEntityDamageSource) source, true, true);
        }
        return source;
    }

    /**
     * 为气态熔岩构造独立的伤害源实例，避免直接修改原版静态单例 DamageSource.LAVA。
     */
    public static DamageSource lavaArmorMagicBypass() {
        return new LavaArmorMagicDamageSource();
    }

    private static final class LavaArmorMagicDamageSource extends DamageSource {
        private LavaArmorMagicDamageSource() {
            super("lava");
            this.setIsFire();
            this.bypassArmor();
            this.bypassMagic();
        }
    }

    private static final class CopiedDamageSource extends DamageSource {
        private CopiedDamageSource(DamageSource src, boolean addBypassInvul, boolean addBypassMagic) {
            super(src.getMsgId());
            if (src.isDamageHelmet()) this.damageHelmet();
            if (src.isBypassArmor()) this.bypassArmor();
            if (src.isBypassInvul() || addBypassInvul) this.bypassInvul();
            if (src.isBypassMagic() || addBypassMagic) this.bypassMagic();
            if (src.isBypassEnchantments()) this.bypassEnchantments();
            if (src.isFire()) this.setIsFire();
            if (src.isProjectile()) this.setProjectile();
            if (src.scalesWithDifficulty()) this.setScalesWithDifficulty();
            if (src.isMagic()) this.setMagic();
            if (src.isExplosion()) this.setExplosion();
            if (src.isFall()) this.setIsFall();
            if (src.isNoAggro()) this.setNoAggro();
        }
    }

    private static final class CopiedEntityDamageSource extends EntityDamageSource {
        private CopiedEntityDamageSource(EntityDamageSource src, boolean addBypassInvul, boolean addBypassMagic) {
            super(src.getMsgId(), src.getEntity());
            if (src.isThorns()) this.setThorns();
            if (src.isDamageHelmet()) this.damageHelmet();
            if (src.isBypassArmor()) this.bypassArmor();
            if (src.isBypassInvul() || addBypassInvul) this.bypassInvul();
            if (src.isBypassMagic() || addBypassMagic) this.bypassMagic();
            if (src.isBypassEnchantments()) this.bypassEnchantments();
            if (src.isFire()) this.setIsFire();
            if (src.isProjectile()) this.setProjectile();
            if (src.scalesWithDifficulty()) this.setScalesWithDifficulty();
            if (src.isMagic()) this.setMagic();
            if (src.isExplosion()) this.setExplosion();
            if (src.isFall()) this.setIsFall();
            if (src.isNoAggro()) this.setNoAggro();
        }
    }

    private static final class CopiedIndirectEntityDamageSource extends IndirectEntityDamageSource {
        private CopiedIndirectEntityDamageSource(IndirectEntityDamageSource src, boolean addBypassInvul, boolean addBypassMagic) {
            super(src.getMsgId(), src.getDirectEntity(), src.getEntity());
            if (src.isThorns()) this.setThorns();
            if (src.isDamageHelmet()) this.damageHelmet();
            if (src.isBypassArmor()) this.bypassArmor();
            if (src.isBypassInvul() || addBypassInvul) this.bypassInvul();
            if (src.isBypassMagic() || addBypassMagic) this.bypassMagic();
            if (src.isBypassEnchantments()) this.bypassEnchantments();
            if (src.isFire()) this.setIsFire();
            if (src.isProjectile()) this.setProjectile();
            if (src.scalesWithDifficulty()) this.setScalesWithDifficulty();
            if (src.isMagic()) this.setMagic();
            if (src.isExplosion()) this.setExplosion();
            if (src.isFall()) this.setIsFall();
            if (src.isNoAggro()) this.setNoAggro();
        }
    }
}
