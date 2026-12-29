package com.hoshino.cti.Modifier.genre.resourceConsuming.overslime.defense;

import com.hoshino.cti.Modifier.genre.resourceConsuming.overslime.base.BasicOverslimeModifier;
import com.hoshino.cti.util.Damage.DamageReductionUtil;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;

public class SlimeShield extends BasicOverslimeModifier {
    private static final float BLOCK_PER_LEVEL = 5F;

    public static float adjustBlock(float totalBlock, int level, int damageLevel) {
        int defenseLevel = Math.min(4, 1 + level / 2);
        float efficiency = DamageReductionUtil.getEfficiency(damageLevel, defenseLevel);
        // 只衰减黏液之护贡献的格挡，保留其他词条的加成。
        float shieldBlock = Math.min(totalBlock, level * BLOCK_PER_LEVEL);
        return totalBlock - shieldBlock * (1F - efficiency);
    }

    @Override
    public int getConsumption(IToolContext context, ModifierEntry modifier) {
        return modifier.getLevel()*2;
    }

    @Override
    public float getArmorBase(IToolContext context, ModifierEntry modifier) {
        return modifier.getLevel() * BLOCK_PER_LEVEL;
    }

    @Override
    public int getOverslimeBonus(IToolContext context, ModifierEntry modifier) {
        return 50*modifier.getLevel();
    }
}
