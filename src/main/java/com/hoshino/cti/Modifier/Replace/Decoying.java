package com.hoshino.cti.Modifier.Replace;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class Decoying extends Modifier implements MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    public void SummonLivingEntity(Level Level, Vec3 Position, LivingEntity lv) {
        lv.setPos(Position);
        Level.addFreshEntity(lv);
    }
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.getAttacker() instanceof Player player && !player.level.isClientSide) {
            LivingEntity target = context.getLivingTarget();
            if (target != null) {
                Level level = target.getLevel();
                List<Mob> spawns = level.getEntitiesOfClass(Mob.class, new AABB(target.getOnPos()).inflate(10));
                if (spawns.size() < 20) {
                    int random = RANDOM.nextInt(Math.min(modifier.getLevel() + 1, 5));
                    LivingEntity spawned = switch (random) {
                        case 0 -> EntityType.CHICKEN.create(level);
                        case 1 -> EntityType.PIG.create(level);
                        case 2 -> EntityType.COW.create(level);
                        case 3 -> EntityType.SHEEP.create(level);
                        default -> EntityType.RABBIT.create(level);
                    };
                    if (spawned != null) {
                        this.SummonLivingEntity(level, target.position(), spawned);
                    }
                }
            }
        }
    }
}
