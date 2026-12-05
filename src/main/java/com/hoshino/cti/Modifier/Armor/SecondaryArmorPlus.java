package com.hoshino.cti.Modifier.Armor;

import com.c2h6s.etshtinker.Modifiers.modifiers.EtSTBaseModifier;
import com.hoshino.cti.Cti;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

// 静态 onLivingHurt 此前未注册到事件总线，“格挡一次穿甲伤害”不生效
@Mod.EventBusSubscriber(modid = Cti.MOD_ID)
public class SecondaryArmorPlus extends EtSTBaseModifier {
    public static final TinkerDataCapability.TinkerDataKey<Integer> KEY_SECONDARY_ARMOR_PLUS = TinkerDataCapability.TinkerDataKey.of(Cti.getResource("secondary_armor_plus"));

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addModule(new ArmorLevelModule(KEY_SECONDARY_ARMOR_PLUS,false,null));
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        // 描述：护甲能格挡一次穿甲伤害，因此只处理穿甲伤害（此前条件写反，遇到穿甲伤害直接返回）；
        // 非穿甲伤害的额外护甲减伤由 modifierDamageTaken 按件结算
        if (event.getSource().isBypassInvul()||!event.getSource().isBypassArmor()) return;
        LivingEntity living = event.getEntity();
        if (living instanceof Player player){
            living.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((cap)->{
                int level = cap.get(KEY_SECONDARY_ARMOR_PLUS,0);
                // 同时带有穿刺防护时已由其结算一次，不重复格挡
                if (level>0&&cap.get(SecondaryArmor.KEY_SECONDARY_ARMOR,0)<=0){
                    player.getInventory().hurtArmor(event.getSource(),event.getAmount(), Inventory.ALL_ARMOR_SLOTS);
                    event.setAmount(CombatRules.getDamageAfterAbsorb(event.getAmount(), (float) player.getArmorValue(), (float) player.getAttributeValue(Attributes.ARMOR_TOUGHNESS)));
                }
            });
        }
    }

    @Override
    public float modifierDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        if (context.getEntity() instanceof Player player&&!source.isBypassArmor()) return CombatRules.getDamageAfterAbsorb(amount, (float) player.getArmorValue(), (float) player.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        return amount;
    }

    @Override
    public boolean isNoLevels() {
        return true;
    }

    @Override
    public int getPriority() {
        return 1000;
    }
}
