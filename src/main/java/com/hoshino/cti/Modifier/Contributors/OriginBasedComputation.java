package com.hoshino.cti.Modifier.Contributors;


import com.marth7th.solidarytinker.extend.superclass.BattleModifier;
import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;

import static com.hoshino.cti.register.CtiModifiers.originbasedcomputation;

public class OriginBasedComputation extends BattleModifier {
    public OriginBasedComputation() {
        MinecraftForge.EVENT_BUS.addListener(this::OnLivingCriticalHit);
        MinecraftForge.EVENT_BUS.addListener(this::prepareDamage);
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

    private void prepareDamage(DamageSourcePrepareEvent event) {
        if (DamageSourceUtil.isPiercingDamage(event.getSource())) return;
        if (hasOriginWeapon(event.getAttacker())) event.setMinDamageLevel(5);
    }

    @Override
    public void LivingAttackEvent(LivingAttackEvent event) {
        // 清除无敌帧和穿透等级独立，保留原触发时机（包括六级攻击）。
        if (hasOriginWeapon(event.getSource().getEntity())) event.getEntity().invulnerableTime = 0;
    }
}
