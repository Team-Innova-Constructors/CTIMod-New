package com.hoshino.cti.Modifier.Contributors;


import com.marth7th.solidarytinker.extend.superclass.BattleModifier;
import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.hoshino.cti.library.modifier.CtiModifierHook;
import com.hoshino.cti.library.modifier.hooks.ModifyDamageLevelHook;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;

import static com.hoshino.cti.register.CtiModifiers.originbasedcomputation;

public class OriginBasedComputation extends BattleModifier implements ModifyDamageLevelHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, CtiModifierHook.MODIFY_DAMAGE_LEVEL);
    }

    public OriginBasedComputation() {
        MinecraftForge.EVENT_BUS.addListener(this::OnLivingCriticalHit);
    }

    @Override
    public boolean havenolevel() {
        return true;
    }

    private void OnLivingCriticalHit(CriticalHitEvent event) {
        Player player = event.getEntity();
        if (player!=null && event.getTarget() != null && ModifierUtil.getModifierLevel(player.getItemBySlot(EquipmentSlot.MAINHAND), originbasedcomputation.getId()) > 0) {
            if (event.getResult() != Event.Result.ALLOW) {
                event.setResult(Event.Result.ALLOW);
            }
            event.setDamageModifier(event.getDamageModifier()+0.35F);
        }
    }

    private boolean hasOriginWeapon(Entity attacker) {
        return attacker instanceof Player player
                && ModifierUtil.getModifierLevel(player.getMainHandItem(), getId()) > 0;
    }

    @Override
    public void modifyDamageLevel(LivingEntity attacker, IToolStackView tool, ModifierEntry modifier, EquipmentContext context,
                                  EquipmentSlot slot, DamageSourcePrepareEvent event) {
        if (slot == EquipmentSlot.MAINHAND && attacker instanceof Player) event.setMinDamageLevel(5);
    }

    @Override
    public void LivingAttackEvent(LivingAttackEvent event) {
        // 清除无敌帧和穿透等级独立，保留原触发时机（包括六级攻击）。
        if (hasOriginWeapon(event.getSource().getEntity())) event.getEntity().invulnerableTime = 0;
    }
}
