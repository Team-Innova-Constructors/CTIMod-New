package com.hoshino.cti.util.L2;

import com.hoshino.cti.util.method.GetModifierLevel;
import mekanism.common.registries.MekanismItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Unique;
import slimeknights.tconstruct.library.modifiers.ModifierId;

public class ExHurtHelper {
    private static final ModifierId RELIC_ID = new ModifierId("cti:the_relic");
    private static final ModifierId SHADOW_OF_VIGRID_ID = new ModifierId("cti:shadow_of_vigrid");
    private static final ModifierId SOLIDEX_ID = new ModifierId("etshtinker:solidex");
    private static final ModifierId ETHER_ID = new ModifierId("solidarytinker:ether");
    private static final ModifierId BHA_ID = new ModifierId("solidarytinker:bha");
    private static final ModifierId UNMATCHED_ID = new ModifierId("tinkers_ingenuity:unmatched");
    private static final ModifierId EVENTUALLY_ID = new ModifierId("cti:eventually");
    private static final ModifierId ALL_ID = new ModifierId("cti:all");

    public static float getScale(LivingEntity living){
        if(!(living instanceof Player player)) return 1;
        var relicLevel = GetModifierLevel.getTotalArmorModifierlevel(player, RELIC_ID)+GetModifierLevel.getTotalHandsModifierLevelWithShield(player, RELIC_ID);
        var shadowOfVigridLevel = GetModifierLevel.getTotalArmorModifierlevel(player, SHADOW_OF_VIGRID_ID)+GetModifierLevel.getTotalHandsModifierLevelWithShield(player, SHADOW_OF_VIGRID_ID);
        boolean hashardLevel = GetModifierLevel.getTotalArmorModifierlevel(player, SOLIDEX_ID) > 0;
        boolean hasEtherLevel=GetModifierLevel.curioHasModifierLevel(player, ETHER_ID);
        float hasHard = hashardLevel ? 0.8f : 1.0f;
        float hasEther=hasEtherLevel?0.9f:1.0f;
        float relicFactor = Math.max(0.0f, 1.0f - (relicLevel * 0.03f));
        float shadowFactor = Math.max(0.0f, 1.0f - (shadowOfVigridLevel * 0.07f));
        return relicFactor * shadowFactor * hasHard * hasEther;
    }
    public static boolean shouldHurt(LivingEntity living){
        if(!(living instanceof Player player))return true;
        if(player.isCreative()||player.isSpectator())return false;
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(MekanismItems.MEKASUIT_HELMET.get())
                || player.getItemBySlot(EquipmentSlot.CHEST).is(MekanismItems.MEKASUIT_BODYARMOR.get())
                || player.getItemBySlot(EquipmentSlot.LEGS).is(MekanismItems.MEKASUIT_PANTS.get())
                || player.getItemBySlot(EquipmentSlot.FEET).is(MekanismItems.MEKASUIT_BOOTS.get())) {
            return false;
        }
        if(GetModifierLevel.curioHasModifierLevel(player, BHA_ID))return false;
        if(GetModifierLevel.equipHasModifierLevel(player, UNMATCHED_ID))return false;
        if(GetModifierLevel.equipHasModifierLevel(player, EVENTUALLY_ID))return false;
        if(GetModifierLevel.equipHasModifierLevel(player, ALL_ID))return false;

        var relicLevel = GetModifierLevel.getTotalArmorModifierlevel(player, RELIC_ID);
        var shadowOfVigridLevel = GetModifierLevel.getTotalArmorModifierlevel(player, SHADOW_OF_VIGRID_ID);

        float relicFactor = Math.max(0.0f, 1.0f - (relicLevel * 0.03f));
        float shadowFactor = Math.max(0.0f, 1.0f - (shadowOfVigridLevel * 0.07f));

        return relicFactor != 0 && shadowFactor != 0;
    }
}
