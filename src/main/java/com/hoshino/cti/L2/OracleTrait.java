package com.hoshino.cti.L2;

import com.aetherteam.aether.data.resources.registries.AetherDimensions;
import com.c2h6s.etshtinker.init.EtshtinkerModifiers;
import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.EquipmentUtil;
import com.hoshino.cti.util.method.GetModifierLevel;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.register.TinkerCuriosModifier;
import dev.xkmc.l2hostility.content.traits.base.MobTrait;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import quek.undergarden.registry.UGDimensions;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class OracleTrait extends MobTrait {
    public OracleTrait(ChatFormatting format) {
        super(format);
    }

    @Override
    public void postHurtImpl(int level, LivingEntity attacker, LivingEntity target) {
        if(!(target instanceof Player player))return;
        if(player.isCreative()||player.isSpectator())return;
        for (EquipmentSlot slot:EquipmentUtil.ARMOR){
            ItemStack stack = target.getItemBySlot(slot);
            if (stack.getItem() instanceof IModifiable){
                if (ToolStack.from(stack).getModifierLevel(CtiModifiers.ARMOR_ORACLE.get())>0||
                        ToolStack.from(stack).getModifierLevel(EtshtinkerModifiers.mindprotection_STATIC_MODIFIER.get())>0||
                        ToolStack.from(stack).getModifierLevel(SolidarytinkerModifiers.CLEAN_STATIC_MODIFIER.getId())>0){
                    return;
                }
            }
        }
        if(GetModifierLevel.curioHasModifierLevel(target, TinkerCuriosModifier.CleanCurio.getId())){
            return;
        }
        EntityTickerManager.getInstance(target).addTicker(
                new EntityTickerInstance(CtiEntityTickers.ORACLE.get(),1,200),
                Integer::max,
                Integer::sum);
    }

    @Override
    public boolean allow(LivingEntity le, int difficulty, int maxModLv) {
        return (le.level.dimension()== AetherDimensions.AETHER_LEVEL||le.level.dimension()== UGDimensions.UNDERGARDEN_LEVEL)&&super.allow(le, difficulty, maxModLv);
    }
}
