package com.hoshino.cti.mixin.L2;

import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import dev.xkmc.l2hostility.content.traits.base.MobTrait;
import dev.xkmc.l2hostility.content.traits.common.AdaptingTrait;
import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(AdaptingTrait.class)
public class AdaptingMixin extends MobTrait {
    public AdaptingMixin(ChatFormatting format) {
        super(format);
    }

    /**
     * @author firefly
     * @reason 适应按已记忆的伤害种类和词条等级计算免伤，应用三级防护效率后封顶。
     */
    @Overwrite(remap = false)
    public void onHurtByOthers(int level, LivingEntity entity, LivingHurtEvent event) {
        float efficiency = DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(event.getSource()), 3);
        if (efficiency == 0) return;
        MobTraitCap cap = MobTraitCap.HOLDER.get(entity);
        AdaptingTrait.Data data = cap.getOrCreateData(this.getRegistryName(), AdaptingTrait.Data::new);
        String id = event.getSource().getMsgId();
        int damageTypesAmount = data.memory.size();
        if (data.memory.contains(id)) {
            data.memory.remove(id);
            data.memory.add(0, id);
            float reduction = 0.9F / damageTypesAmount * (float) Math.sqrt(level) * efficiency;
            event.setAmount(event.getAmount() * (1 - Math.min(0.9F, reduction)));
        } else {
            data.memory.add(0, id);
            data.adaption.put(id, 1);
        }
    }
}
