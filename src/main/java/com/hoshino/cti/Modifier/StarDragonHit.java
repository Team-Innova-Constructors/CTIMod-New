package com.hoshino.cti.Modifier;

import com.hoshino.cti.content.piercingDamage.PiercingDamageHooks;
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
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class StarDragonHit extends Modifier implements MeleeHitModifierHook , MeleeDamageModifierHook , TooltipModifierHook , ProjectileHitModifierHook , InventoryTickModifierHook{
    public static final ResourceLocation STAR_DUST = Cti.getResource("star_dust");
    public static final ResourceLocation STAR_FREEZE_TICK = Cti.getResource("star_freeze");
    @Override
    public int getPriority() {
        return 6;
    }
    public static final Map<UUID, Float> DAMAGE_SHOULD_BE = new ConcurrentHashMap<>();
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
        if(target.isDeadOrDying())return;
        if(!target.isAlive())return;
        if(target.getHealth()/target.getMaxHealth()<0.18f){
            runSpecialKill(target,player,false);
            player.getLevel().playSound(null,player,SoundEvents.ENDER_DRAGON_AMBIENT, SoundSource.AMBIENT,0.3f,1f);
        }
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
        var player=context.getPlayerAttacker();
        if (player != null && !player.level.isClientSide) {
            DAMAGE_SHOULD_BE.put(player.getUUID(), damage + 850 * modifier.getLevel());
        }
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
            if(persistentData.getInt(STAR_DUST)>10){
                persistentData.putInt(STAR_DUST,persistentData.getInt(STAR_DUST)-10);
                float damageShouldBe=DAMAGE_SHOULD_BE.getOrDefault(player.getUUID(),1000f);
                var ammo=new StarDragonAmmo(player,player.getLevel(),target.blockPosition(),damageShouldBe,Math.min(0.21f+(persistentData.getInt(STAR_DUST) / 100f * 0.01f),0.78f));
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
