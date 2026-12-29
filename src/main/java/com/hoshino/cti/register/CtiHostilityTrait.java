package com.hoshino.cti.register;

import com.hoshino.cti.L2.*;
import dev.xkmc.l2hostility.content.config.TraitConfig;
import dev.xkmc.l2hostility.init.L2Hostility;
import dev.xkmc.l2library.repack.registrate.util.entry.RegistryEntry;
import net.minecraft.ChatFormatting;

public class CtiHostilityTrait {
    public static final RegistryEntry<PurifyTrait> PURIFYTRAIT = L2Hostility.REGISTRATE.regTrait("purify", () -> new PurifyTrait(ChatFormatting.AQUA), (rl) -> new TraitConfig(rl, 100, 30, 5, 600)).desc("The Mob who have this trait will ignore Harmful effects and increase 10% damage each trait level").lang("Purify").register();
    public static final RegistryEntry<OracleTrait> ORACLE_TRAIT = L2Hostility.REGISTRATE.regTrait("oracle", () -> new OracleTrait(ChatFormatting.GREEN), (rl) -> new TraitConfig(rl, 100, 30, 1, 1)).desc("The Mob who have this trait will clear positive effects of targets attacked.").lang("Oracle").register();
    public static final RegistryEntry<ExtremeDamageReduce> EXTREME_DAMAGE_REDUCE = L2Hostility.REGISTRATE.regTrait("extreme_damage_reduce", () -> new ExtremeDamageReduce(ChatFormatting.GREEN), (rl) -> new TraitConfig(rl, 100, 30, 1, 10000)).desc("Grant 60% damage reduction to Extreme Damage, 80% damage reduction to bypass armor damage.").lang("Extreme DR").register();
    public static final RegistryEntry<TemporaryArmor> TEMPORARY_ARMOR = L2Hostility.REGISTRATE.regTrait("temporary_armor", () -> new TemporaryArmor(ChatFormatting.GRAY), (rl) -> new TraitConfig(rl, 200, 5, 1, 750)).desc("Grant 99% damage reduction but decrease 1% when hit. Bypass armor damage will result in 5x effectiveness.").lang("Temporary Reduction").register();
    public static final RegistryEntry<SecondPhase> SECOND_PHASE = L2Hostility.REGISTRATE.regTrait("second_phase", () -> new SecondPhase(ChatFormatting.GOLD), (rl) -> new TraitConfig(rl, 200, 10, 3, 750)).desc("Grant %s seconds of invulnerable time when health drops over 50%.").lang("Second Phase").register();
    public static final RegistryEntry<HardSkin> HARD_SKIN = L2Hostility.REGISTRATE.regTrait("hard_skin", HardSkin::new, (rl) -> new TraitConfig(rl, 50, 50, 5, 100)).desc("Monsters will block damage equal to their level multiplier times the sum of 5% of their maximum health and their armor value. If the damage penetrates armor, the block value is reduced by 75%. If it bypasses invincibility, the block is ignored.").lang("Hard Skin").register();
    public static final RegistryEntry<FarewellGift> FAREWELL_GIFT = L2Hostility.REGISTRATE.regTrait("farewell_gift", FarewellGift::new, (rl) -> new TraitConfig(rl, 400, 80, 5, 500)).desc("The monster will deal high damage to the player when it dies.").lang("Farewell Gift").register();
    public static final RegistryEntry<EmberOfChamp> EMBER_OF_CHAMP = L2Hostility.REGISTRATE.regTrait("ember_of_champ", EmberOfChamp::new, (rl) -> new TraitConfig(rl, 0, 160, 1, 200)).desc("Won't targeted by none-players.").lang("Ember of Champ").register();
    public static final RegistryEntry<EjianTrait> EJIAN = L2Hostility.REGISTRATE.regTrait("ejian", EjianTrait::new, (rl) -> new TraitConfig(rl, 500, 30, 1, 500)).desc("At 90% health or below, attempts to encase its targeted player once per second. Success starts a 60-second cooldown and drains 40% of the player's maximum health, leaving at least 1 HP. For 60 seconds, damage dealt is reduced by 95% [7], hits against Aether, Twilight Forest and Ice and Fire bosses (including dragons in the Undergarden) are capped at 50, and healing is halved. Reaching 95% health breaks Ejian and grants bonus damage and Ejian immunity for 15 seconds. Natural expiry grants 5 seconds of immunity. Killing any Ejian monster breaks it without either reward.").lang("Ejian").register();

    public static void register() {
    }
}
