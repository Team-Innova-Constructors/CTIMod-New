package com.hoshino.cti.Modifier;

import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.eventually.DeletionPacket;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.method.GetModifierLevel;
import com.marth7th.solidarytinker.register.TinkerCuriosModifier;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.hoshino.cti.Cti;
import com.hoshino.cti.Entity.Projectiles.StarDragonAmmo;
import com.hoshino.cti.util.EntityUtil;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

import java.util.List;

public class StarDragonHit extends Modifier implements MeleeHitModifierHook , MeleeDamageModifierHook , TooltipModifierHook , ProjectileHitModifierHook , InventoryTickModifierHook{
    public static final ResourceLocation STAR_DUST = Cti.getResource("star_dust");
    public static final ResourceLocation STAR_FREEZE_TICK = Cti.getResource("star_freeze");
    @Override
    public int getPriority() {
        return 6;
    }
    public static boolean isMarked(LivingEntity target) {
        var data = ((EntityAccessor) target).cti$getRawPersistentData();
        return data != null && data.getBoolean("star_extra_hurt");
    }

    public static float meteorDamage(IToolStackView tool, int level) {
        return tool.getStats().get(ToolStats.ATTACK_DAMAGE) + 850f * level;
    }
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT,ModifierHooks.MELEE_DAMAGE,ModifierHooks.TOOLTIP,ModifierHooks.PROJECTILE_HIT,ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var player=context.getPlayerAttacker();
        var target=context.getLivingTarget();
        if (player == null || target == null || player.level.isClientSide) return;
        if(target instanceof Player)return;
        if(target instanceof TargetDummyEntity)return;
        if (target.isDeadOrDying()) {
            finishStarKill(target, player);
            return;
        }
        if (!target.isAlive()) return;
        if(StarExecution.melee(target.getHealth(), target.getMaxHealth())){
            executeAndCollect(target, player, false);
            player.getLevel().playSound(null,player,SoundEvents.ENDER_DRAGON_AMBIENT, SoundSource.AMBIENT,0.3f,1f);
        }
    }
    public static void executeAndCollect(LivingEntity target, Player player, boolean meteor) {
        if (target instanceof Player || target instanceof TargetDummyEntity || !target.isAlive() || target.isRemoved()) return;
        runSpecialKill(target, player, false);
        finishStarKill(target, player, meteor);
    }

    public static void finishStarKill(LivingEntity target, Player player) {
        finishStarKill(target, player, false);
    }

    private static void finishStarKill(LivingEntity target, Player player, boolean forceRemoval) {
        if (target.level.isClientSide || target instanceof Player || target instanceof TargetDummyEntity) return;
        boolean protectedDragon = target instanceof EnderDragon || target instanceof EntityDragonBase;
        if (!target.isDeadOrDying() && !target.isRemoved() && (!forceRemoval || protectedDragon)) return;
        DeletionPacket.send(target, true);
        if (!target.isRemoved() && !protectedDragon) {
            target.discard();
        }
        if (!(player.getMainHandItem().getItem() instanceof IModifiable)) return;
        var weapon = ToolStack.from(player.getMainHandItem());
        if (weapon.getModifierLevel(CtiModifiers.STAR_DARGON_HIT_STATIC_MODIFIER.getId()) <= 0) return;
        var data = weapon.getPersistentData();
        data.putInt(STAR_DUST, data.getInt(STAR_DUST) + 1);
    }

    public static void runSpecialKill(LivingEntity target,Player attacker,boolean shouldRemove){
        if(target instanceof Player)return;
        if(target instanceof TargetDummyEntity)return;
        if(shouldRemove&&!(target instanceof EnderDragon)&&!(target instanceof EntityDragonBase)){
            EntityUtil.constantKill(target,DamageSourceUtil.copyWithDamageLevel(DamageSource.playerAttack(attacker), 5));
            target.discard();
        }else {
            EntityUtil.constantKill(target,DamageSourceUtil.copyWithDamageLevel(DamageSource.playerAttack(attacker), 5));
        }
    }
    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        return damage+850 * modifier.getLevel();
    }

    @Override
    public void addTooltip(IToolStackView iToolStackView, ModifierEntry modifierEntry, @Nullable Player player, List<Component> list, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        list.add(Component.literal("当前星尘数量"+getDustAmount(iToolStackView)).withStyle(style -> style.withColor(0x3845ff)));
    }
    private int getDustAmount(IToolStackView view){
        return view.getPersistentData().getInt(STAR_DUST);
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (attacker instanceof Player player && !player.level.isClientSide && target != null) {
            if (!(player.getMainHandItem().getItem() instanceof IModifiable)) return false;
            var weapon = ToolStack.from(player.getMainHandItem());
            int level = weapon.getModifierLevel(getId());
            if (level <= 0 || weapon.isBroken() || getFreezeTick(weapon) > 0 || target instanceof Player) return false;
            int starDust = weapon.getPersistentData().getInt(STAR_DUST);
            if (starDust >= 10) {
                weapon.getPersistentData().putInt(STAR_DUST, starDust - 10);
                setFreezeTick(weapon, GetModifierLevel.curioModifierLevel(player, TinkerCuriosModifier.BHA_STATIC_MODIFIER.getId()) > 0 ? 1 : 10);
                target.getPersistentData().putBoolean("star_extra_hurt", true);
                float damageShouldBe=meteorDamage(weapon, level);
                var ammo=new StarDragonAmmo(player,player.getLevel(),target.blockPosition(),damageShouldBe,StarExecution.threshold(starDust));
                player.getLevel().addFreshEntity(ammo);
            }
        }
        return false;
    }
    public static int getFreezeTick(IToolStackView view){
        return view.getPersistentData().getInt(STAR_FREEZE_TICK);
    }
    public static void setFreezeTick(IToolStackView view,int tick){
        view.getPersistentData().putInt(STAR_FREEZE_TICK,tick);
    }

    @Override
    public void onInventoryTick(IToolStackView iToolStackView, ModifierEntry modifierEntry, Level level, LivingEntity livingEntity, int i, boolean b, boolean b1, ItemStack itemStack) {
        if (level.isClientSide || livingEntity.tickCount % 20 != 0) return;
        if(getFreezeTick(iToolStackView)>0){
            setFreezeTick(iToolStackView,getFreezeTick(iToolStackView)-1);
        }
    }
}
