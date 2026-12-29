package com.hoshino.cti.Modifier.Race;

import com.hoshino.cti.Cti;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class EndlessHatred extends Modifier implements InventoryTickModifierHook {
    public static final TinkerDataCapability.TinkerDataKey<Integer> ENDLESS_HATRED = TinkerDataCapability.TinkerDataKey.of(Cti.getResource("endless_hatred"));
    private static final TinkerDataCapability.TinkerDataKey<Integer> LAST_PULSE = Cti.createKey("endless_hatred_last_pulse");

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK);
        hookBuilder.addModule(new ArmorLevelModule(ENDLESS_HATRED, false, null));
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level level, LivingEntity wearer,
                                int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (level.isClientSide || !isCorrectSlot || wearer.tickCount % 60 != 0) return;
        var data = wearer.getCapability(TinkerDataCapability.CAPABILITY).orElse(null);
        if (data == null || data.get(LAST_PULSE, -1) == wearer.tickCount) return;
        int totalLevel = data.get(ENDLESS_HATRED, 0);
        if (totalLevel <= 0) return;

        // 同一穿戴者的多件装备会分别触发此 Hook，伤害和治疗只结算一次。
        data.put(LAST_PULSE, wearer.tickCount);
        float damage = wearer.getMaxHealth() * 0.12F * totalLevel;
        var targets = level.getEntitiesOfClass(Mob.class, wearer.getBoundingBox().inflate(8),
                mob -> !(mob instanceof Villager || mob instanceof TamableAnimal || mob instanceof IronGolem));
        for (Mob mob : targets) {
            mob.invulnerableTime = 0;
            mob.hurt(DamageSource.indirectMagic(wearer, wearer), damage);
        }
        wearer.heal((float) (damage * 0.25F * Math.sqrt(Math.min(4, targets.size()))));
    }
}
