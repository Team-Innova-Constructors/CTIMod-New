package com.hoshino.cti.content.environmentSystem;

import com.hoshino.cti.content.piercingDamage.IPiercingSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;

// 提供环境危害信息，实现此接口的伤害源默认 6 级。实际结算由当前伤害等级决定。
public interface IEnvironmentalSource extends IPiercingSource {
    /** 群系已在环境 tick 内扣除抗性，只有直接危害在这里计算。 */
    @Override
    default float adjustPiercingAmount(LivingEntity target, float amount) {
        if (fromBiomes()) return amount;
        var resistance = target.getAttribute(getResistAttribute());
        double protection = resistance == null ? 0 : resistance.getValue();
        return (float) (amount * Math.max(0, getLevel() - protection));
    }

    //是否来自群系，为true时不被环境抗性减免。
    boolean fromBiomes();
    //环境危害等级，仅在fromBiomes()为false时有意义，此时环境伤害的量会乘以危害等级与生物抗性等级的差。
    int getLevel();
    //对应抗性的Attribute，在fromBiomes()为false时决定此环境伤害会被哪种抗性减免。
    Attribute getResistAttribute();
}
