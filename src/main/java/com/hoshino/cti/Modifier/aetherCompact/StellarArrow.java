package com.hoshino.cti.Modifier.aetherCompact;

import com.c2h6s.etshtinker.Modifiers.modifiers.EtSTBaseModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.function.Predicate;

import static com.hoshino.cti.Modifier.StarFury.summonMeteor;

public class StellarArrow extends EtSTBaseModifier {
    @Override
    public int getPriority() {
        return 250;
    }

    @Override
    public boolean modifierOnProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (projectile instanceof AbstractArrow arrow&&attacker instanceof Player player&&target!=null){
            summonMeteor(player,modifier.getLevel(),target,(float) (arrow.getBaseDamage()*arrow.getDeltaMovement().length()*0.2f));
        }
        return false;
    }

    @Override
    public void modifierAddToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ToolStats.PROJECTILE_DAMAGE.add(builder,6);
    }

    @Override
    public boolean isNoLevels() {
        return true;
    }

    /**
     * 有神能晶充能时射击不消耗箭：返回标准弹药的足量副本，一次即可凑满多重射击所需。
     * 此前返回背包里的那组箭本身却不扣除，那组箭少于多重射击所需时，匠魂的补箭循环会反复拿到同一组箭，服务端死循环。
     * 无充能时返回空，交给匠魂按标准弹药正常扣除(此前无论射出几支都只扣 1 支)。
     */
    @Override
    public ItemStack modifierFindAmmo(IToolStackView tool, ModifierEntry modifiers, LivingEntity livingEntity, ItemStack standardAmmo, Predicate<ItemStack> predicate) {
        if (!standardAmmo.isEmpty() && AmbrosiumPowered.getCharge(tool) > 0) {
            return ItemHandlerHelper.copyStackWithSize(standardAmmo, 64);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void shrinkAmmo(IToolStackView tool, ModifierEntry modifier, LivingEntity shooter, ItemStack ammo, int needed) {
        // 只在有充能时提供弹药，且提供的是副本，无需扣除
    }
}
