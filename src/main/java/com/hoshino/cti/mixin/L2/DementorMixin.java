package com.hoshino.cti.mixin.L2;

import com.hoshino.cti.content.piercingDamage.PiercingDamageHooks;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.hoshino.cti.util.L2.ExHurtHelper;
import dev.xkmc.l2hostility.content.logic.DifficultyLevel;
import dev.xkmc.l2hostility.content.traits.legendary.DementorTrait;
import dev.xkmc.l2hostility.content.traits.legendary.LegendaryTrait;
import net.minecraft.ChatFormatting;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = DementorTrait.class, remap = false)
public class DementorMixin extends LegendaryTrait {
    public DementorMixin(ChatFormatting format) {
        super(format);
    }

    /**
     * @author FireFly
     * @reason 摄魂判定问题，此形参无法正确检测isBypassArmor属性,因此mixin掉,不再免疫
     */
    @Overwrite
    public void onAttackedByOthers(int level, LivingEntity entity, LivingAttackEvent event) {
    }

    /**
     * @author firefly
     * @reason 穿透已在 L2LivingEvents.prepareTraitDamage 中处理，禁止原版回调再次修改共享伤害源。
     */
    @Overwrite
    public void onCreateSource(int level, LivingEntity attacker, LivingAttackEvent event) {
    }


    @Override
    public void postHurtImpl(int level, LivingEntity attacker, LivingEntity target) {
        if (target.level.isClientSide) return;
        if (ExHurtHelper.shouldHurt(target)) {
            var source = new EntityDamageSource("dementor", attacker);
            var mobLevel = DifficultyLevel.ofAny(attacker);
            float scale = ExHurtHelper.getScale(target);
            float totalHurt=mobLevel * 0.03f * level *scale;
            if(totalHurt==0)return;
            if(target.isDeadOrDying()||!target.isAlive())return;
            target.invulnerableTime=0;
            PiercingDamageHooks.hurt(target, DamageSourceUtil.setDamageLevel(source, DamageSourceUtil.PIERCING_LEVEL), totalHurt);
        }
    }
}
