package com.hoshino.cti.Modifier.Developer;

import com.c2h6s.etshtinker.Modifiers.modifiers.EtSTBaseModifier;
import com.c2h6s.etshtinker.Modifiers.modifiers.EtSTBaseModifier;
import com.hoshino.cti.Entity.Projectiles.FallenStars;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.PStellarBlade;
import com.hoshino.cti.register.CtiEntity;
import com.hoshino.cti.register.CtiItem;
import com.hoshino.cti.register.CtiModifiers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.List;

import static com.c2h6s.etshtinker.etshtinker.EtSHrnd;
import static com.c2h6s.etshtinker.util.vecCalc.*;

public class StellarBlade extends EtSTBaseModifier {
    public StellarBlade() {
        MinecraftForge.EVENT_BUS.addListener(this::LeftClick);
    }

    private void LeftClick(PlayerInteractEvent.LeftClickEmpty event) {
        Player player = event.getEntity();
        if (player == null || !player.level.isClientSide) return;
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.getItem() instanceof IModifiable && player.getAttackStrengthScale(0.5f) > 0.8f) {
            ToolStack tool = ToolStack.from(mainHand);
            if (!tool.isBroken() && tool.getModifierLevel(CtiModifiers.stellar_blade.get()) > 0) {
                CtiPacketHandler.sendToServer(new PStellarBlade());
            }
        }
    }

    @Override
    public boolean isNoLevels() {
        return true;
    }

    public static final List<Item> ls = List.of(CtiItem.star_blaze.get(), CtiItem.star_pressure.get(), CtiItem.star_ionize.get(), CtiItem.star_frozen.get());

    @Override
    public boolean modifierOnProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (attacker instanceof Player player && !player.level.isClientSide && target != null && projectile instanceof AbstractArrow arrow && !(target instanceof Player)) {
            int c = 0;
            while (c < EtSHrnd().nextInt(4) + 2) {
                Level level = player.level;
                Vec3 vec3 = getScatteredVec3(new Vec3(0, -0.25, 0), 0.57735);
                double d = EtSHrnd().nextDouble() * 20;
                Vec3 direction = new Vec3(-(30 + d) * vec3.x, -(30 + d) * vec3.y, -(30 + d) * vec3.z);
                FallenStars fallenStars;
                int rnd = EtSHrnd().nextInt(4);
                if (rnd == 1) {
                    fallenStars = new FallenStars(CtiEntity.star_pressure.get(), level, ls.get(1));
                } else if (rnd == 2) {
                    fallenStars = new FallenStars(CtiEntity.star_ionize.get(), level, ls.get(2));
                } else if (rnd == 3) {
                    fallenStars = new FallenStars(CtiEntity.star_frozen.get(), level, ls.get(3));
                } else {
                    fallenStars = new FallenStars(CtiEntity.star_blaze.get(), level, ls.get(0));
                }
                fallenStars.setOwner(player);
                fallenStars.baseDamage = (float) (arrow.getBaseDamage() * getMold(arrow.getDeltaMovement()));
                fallenStars.setDeltaMovement(vec3);
                fallenStars.setPos(target.getX() + direction.x, target.getY() + target.getBbHeight() + direction.y, target.getZ() + direction.z);
                player.level.addFreshEntity(fallenStars);
                c++;
            }
        }
        return false;
    }

    @Override
    public float beforeMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damage, float baseKnockback, float knockback) {
        Player player = context.getPlayerAttacker();
        Entity entity = context.getTarget();
        if (player != null && !player.level.isClientSide && entity instanceof LivingEntity target && !context.isExtraAttack() && !(target instanceof Player)) {
            int c = 0;
            while (c < EtSHrnd().nextInt(4) + 2) {
                Level level = player.level;
                Vec3 vec3 = getScatteredVec3(new Vec3(0, -0.25, 0), 0.57735);
                double d = EtSHrnd().nextDouble() * 20;
                Vec3 direction = new Vec3(-(30 + d) * vec3.x, -(30 + d) * vec3.y, -(30 + d) * vec3.z);
                FallenStars fallenStars;
                int rnd = EtSHrnd().nextInt(4);
                if (rnd == 1) {
                    fallenStars = new FallenStars(CtiEntity.star_pressure.get(), level, ls.get(1));
                } else if (rnd == 2) {
                    fallenStars = new FallenStars(CtiEntity.star_ionize.get(), level, ls.get(2));
                } else if (rnd == 3) {
                    fallenStars = new FallenStars(CtiEntity.star_frozen.get(), level, ls.get(3));
                } else {
                    fallenStars = new FallenStars(CtiEntity.star_blaze.get(), level, ls.get(0));
                }
                fallenStars.setOwner(player);
                fallenStars.baseDamage = damage;
                fallenStars.setDeltaMovement(vec3);
                fallenStars.setPos(target.getX() + direction.x, target.getY() + target.getBbHeight() + direction.y, target.getZ() + direction.z);
                player.level.addFreshEntity(fallenStars);
                c++;
            }
        }
        return knockback;
    }

    public static void summonStars(@NotNull Player player) {
        if (player.level.isClientSide || player.getAttackStrengthScale(0.5f) < 0.8f) return;
        ItemStack mainHand = player.getMainHandItem();
        if (!(mainHand.getItem() instanceof IModifiable)) return;
        ToolStack tool = ToolStack.from(mainHand);
        if (tool.isBroken() || tool.getModifierLevel(CtiModifiers.stellar_blade.get()) <= 0) return;
        Entity entity = getNearestLiEnt(16f, player, player.level);
        if (entity instanceof LivingEntity target) {
            player.resetAttackStrengthTicker();
            // 星辰伤害只计算一次：此前放在生成循环内，每颗星都重跑一遍全部 MELEE_DAMAGE 钩子，
            // 带副作用的词条(消耗黏液/充能、瓦尔基里祝福直接伤害并召雷等)会随星数成倍触发
            float baseAttack = tool.getStats().get(ToolStats.ATTACK_DAMAGE);
            float damage = baseAttack;
            ToolAttackContext starContext = new ToolAttackContext(player, player, InteractionHand.MAIN_HAND, target, target, false, 0, true);
            for (ModifierEntry modifiers : tool.getModifierList()) {
                damage = modifiers.getHook(ModifierHooks.MELEE_DAMAGE).getMeleeDamage(tool, modifiers, starContext, baseAttack, damage);
            }
            int c = 0;
            while (c < EtSHrnd().nextInt(4) + 2) {
                Level level = player.level;
                Vec3 vec3 = getScatteredVec3(new Vec3(0, -0.25, 0), 0.57735);
                double d = EtSHrnd().nextDouble() * 20;
                Vec3 direction = new Vec3(-(30 + d) * vec3.x, -(30 + d) * vec3.y, -(30 + d) * vec3.z);
                FallenStars fallenStars;
                int rnd = EtSHrnd().nextInt(4);
                if (rnd == 1) {
                    fallenStars = new FallenStars(CtiEntity.star_pressure.get(), level, ls.get(1));
                } else if (rnd == 2) {
                    fallenStars = new FallenStars(CtiEntity.star_ionize.get(), level, ls.get(2));
                } else if (rnd == 3) {
                    fallenStars = new FallenStars(CtiEntity.star_frozen.get(), level, ls.get(3));
                } else {
                    fallenStars = new FallenStars(CtiEntity.star_blaze.get(), level, ls.get(0));
                }
                fallenStars.setOwner(player);
                fallenStars.baseDamage = damage;
                fallenStars.setDeltaMovement(vec3);
                fallenStars.setPos(target.getX() + direction.x, target.getY() + target.getBbHeight() + direction.y, target.getZ() + direction.z);
                player.level.addFreshEntity(fallenStars);
                c++;
            }
        }
    }
}
