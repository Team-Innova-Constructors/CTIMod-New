package com.hoshino.cti.Modifier.Contributors;

import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.hoshino.cti.util.method.GetModifierLevel;
import java.util.List;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ArcaneFilling extends NoLevelsModifier implements MeleeDamageModifierHook {
    public ArcaneFilling() {
        MinecraftForge.EVENT_BUS.addListener(this::onLivingHurt);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    private void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().isMagic() && event.getSource().getEntity() instanceof Player player) {
            if (GetModifierLevel.equipHasModifierLevel(player, this.getId())) {
                event.setAmount(event.getAmount() * 2F);
            }
        }
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                float baseDamage, float damage) {
        LivingEntity livingTarget = context.getLivingTarget();
        if (livingTarget == null) return damage;
        LivingEntity attacker = context.getAttacker();
        int level = modifier.getLevel();
        if (attacker instanceof Player player) {
            double x = player.getX();
            double y = player.getY();
            double z = player.getZ();
            int range = level * 2;
            List<Mob> mobbbb = player.level.getEntitiesOfClass(Mob.class, new AABB(x + range, y + range, z + range, x - range, y - range, z - range));
            for (Mob target : mobbbb) {
                target.hurt(DamageSourceUtil.copyWithDamageLevel(DamageSource.playerAttack(player).setMagic(), 2), damage);
            }
        }
        return damage;
    }
}
