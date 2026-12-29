package com.hoshino.cti.content.environmentSystem;

import cofh.core.init.CoreParticles;
import com.c2h6s.etshtinker.init.etshtinkerParticleType;
import com.hoshino.cti.Capabilitiess.*;
import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.content.piercingDamage.PiercingDamageHooks;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.PFrozenValueSync;
import com.hoshino.cti.netwrok.packet.PIonizeValueSync;
import com.hoshino.cti.netwrok.packet.PPressureValueSync;
import com.hoshino.cti.netwrok.packet.PScorchValueSync;
import com.hoshino.cti.register.CtiAttributes;
import com.hoshino.cti.util.CtiTagkey;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import earth.terrarium.ad_astra.common.util.ModUtils;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.hoshino.cti.util.BiomeUtil.*;
import static com.hoshino.cti.util.BiomeUtil.getBiomePressureLevel;

public class EnvironmentalHandler {
    public static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ConcurrentHashMap<UUID, float[]> LAST_SYNCED = new ConcurrentHashMap<>();
    //四种环境危害的CompoundTag键名
    public static final String IONIZE_AMOUNT = "environmental.ionize";
    public static final String SCORCH_AMOUNT = "environmental.scorch";
    public static final String FROZEN_AMOUNT = "environmental.frozen";
    public static final String PRESSURE_AMOUNT = "environmental.pressure";

    //直接伤害的危害基础伤害
    public static final float baseDamage = 10;
    //百分比伤害的危害基础百分比
    public static final float baseMultiplier = 0.05f;

    public static void clearSyncCache(UUID playerUuid) {
        if (playerUuid != null) {
            LAST_SYNCED.remove(playerUuid);
        }
    }

    private static boolean shouldSync(float[] cached, int offset, float val, float build) {
        if (Float.compare(cached[offset], val) != 0 || Float.compare(cached[offset + 1], build) != 0) {
            cached[offset] = val;
            cached[offset + 1] = build;
            return true;
        }
        return false;
    }

    private static float[] getOrInitSyncState(UUID uuid) {
        return LAST_SYNCED.computeIfAbsent(uuid, k -> new float[]{
                Float.NaN, Float.NaN,
                Float.NaN, Float.NaN,
                Float.NaN, Float.NaN,
                Float.NaN, Float.NaN
        });
    }


    public static boolean hurtEntity(Entity target, DamageSource source, float amount) {
        return target instanceof LivingEntity living
                ? hurtEntity(living, source, amount)
                : target.hurt(source, amount);
    }

    /** 环境伤害忽略 LivingDeathEvent 的取消结果。 */
    public static boolean hurtEntity(LivingEntity living, DamageSource source, float amount) {
        return PiercingDamageHooks.hurt(living, source, amount, true);
    }

    // 仅升级太空群系中防护不足的伤害，脱险后的残余积累仍按原等级结算。
    private static void hurtBiome(LivingEntity living, DamageSource source, float amount, float exposure) {
        var level = living.level;
        if (exposure > 0 && level.dimension() != Level.OVERWORLD &&
                ("ad_astra".equals(level.dimension().location().getNamespace()) || ModUtils.isSpacelevel(level))) {
            source = DamageSourceUtil.copyWithDamageLevel(source, DamageSourceUtil.UNMITIGATED_LEVEL);
        }
        hurtEntity(living, source, amount);
    }

    //环境刻，每10tick运行一次
    public static void livingTick(LivingEntity living){
        if (living.getLevel() instanceof ServerLevel level) {
            Holder<Biome> biome = level.getBiome(living.blockPosition());
            //危害水平，等于群系水平-防护水平，后续可以补充
            float ionizeResistance = getIonizeResistance(living);
            float scorchResistance = getScorchResistance(living);
            float frozenResistance = getFrozenResistance(living);
            float pressureResistance = getPressureResistance(living);

            float ionizeLevel = getBiomeIonizeLevel(biome) - ionizeResistance;
            float scorchLevel = getBiomeScorchLevel(biome) - scorchResistance - getBiomeFreezeLevel(biome);
            float frozenLevel = getBiomeFreezeLevel(biome) - frozenResistance - getBiomeScorchLevel(biome);
            float pressureLevel = getBiomePressureLevel(biome) - pressureResistance;
            if (living.getMaxHealth() > 5000 && !(living instanceof Player)) {
                ionizeLevel = -2F;
                scorchLevel = -2F;
                frozenLevel = -2F;
                pressureLevel = -2F;
            }
            if (living.isAlive()){
                float[] syncState = living instanceof ServerPlayer sp ? getOrInitSyncState(sp.getUUID()) : null;
                int value = getScorchValue(living);
                int volume = getEnvironmentalVolume(living);
                float baseBuildUp = volume/100f;
                int maxValue = (int)(scorchLevel *4)* volume /4;
                float baseDecrease = volume/100f;
                float toAdd = 0;
                if (scorchLevel >0&& value <maxValue){
                    toAdd = Math.max(1,baseBuildUp* scorchLevel);
                    int added =(int) Math.min(maxValue- value,toAdd);
                    addScorchValue(living,added);
                    value += added;
                }else if (scorchLevel <=0&& value >0){
                    toAdd = Math.min(-1, baseDecrease*scorchLevel);
                    int added =(int) Math.max(-value,toAdd);
                    addScorchValue(living,added);
                    value += added;
                }
                if (living instanceof ServerPlayer player) {
                    float syncVal = (float) (value * 100) / volume;
                    float syncBuild = toAdd * 100 / volume;
                    if (shouldSync(syncState, 0, syncVal, syncBuild)) {
                        CtiPacketHandler.sendToPlayer(new PScorchValueSync(syncVal, syncBuild), player);
                    }
                }

                toAdd =0;

                value = getFrozenValue(living);
                maxValue = (int)(frozenLevel *4)*volume/4;
                if (frozenLevel >0&& value <maxValue){
                    toAdd = Math.max(1,baseBuildUp* frozenLevel);
                    int added =(int) Math.min(maxValue- value,toAdd);
                    addFrozenValue(living,added);
                    value += added;
                }else if (frozenLevel <=0&& value >0){
                    toAdd = Math.min(-1, baseDecrease*frozenLevel);
                    int added =(int) Math.max(-value,toAdd);
                    addFrozenValue(living,added);
                    value += added;
                }
                if (living instanceof ServerPlayer player) {
                    float syncVal = (float) (value * 100) / volume;
                    float syncBuild = toAdd * 100 / volume;
                    if (shouldSync(syncState, 2, syncVal, syncBuild)) {
                        CtiPacketHandler.sendToPlayer(new PFrozenValueSync(syncVal, syncBuild), player);
                    }
                }

                toAdd=0;

                value = getPressureValue(living);
                maxValue = (int)(pressureLevel *4)*volume/4;
                if (pressureLevel >0&& value <maxValue){
                    toAdd = Math.max(1,baseBuildUp* pressureLevel);
                    int added =(int) Math.min(maxValue- value,toAdd);
                    addPressureValue(living,added);
                    value += added;
                }else if (pressureLevel <=0&& value >0){
                    toAdd = Math.min(-1, baseDecrease*pressureLevel);
                    int added =(int) Math.max(-value,toAdd);
                    addPressureValue(living,added);
                    value += added;
                }
                if (living instanceof ServerPlayer player) {
                    float syncVal = (float) (value * 100) / volume;
                    float syncBuild = toAdd * 100 / volume;
                    if (shouldSync(syncState, 4, syncVal, syncBuild)) {
                        CtiPacketHandler.sendToPlayer(new PPressureValueSync(syncVal, syncBuild), player);
                    }
                }

                toAdd=0;

                value = getIonizeValue(living);
                maxValue = (int)(ionizeLevel *4)*volume/4;
                if (ionizeLevel >0&& value <maxValue){
                    toAdd = Math.max(1,baseBuildUp* ionizeLevel);
                    int added =(int) Math.min(maxValue- value,Math.max(1,baseBuildUp* ionizeLevel));
                    addIonizeValue(living,added);
                    value += added;
                }else if (ionizeLevel <=0&& value >0){
                    toAdd = Math.min(-1, baseDecrease*ionizeLevel);
                    int added =(int) Math.max(-value,Math.min(-1, baseDecrease*ionizeLevel));
                    addIonizeValue(living,added);
                    value += added;
                }
                if (living instanceof ServerPlayer player) {
                    float syncVal = (float) (value * 100) / volume;
                    float syncBuild = toAdd * 100 / volume;
                    if (shouldSync(syncState, 6, syncVal, syncBuild)) {
                        CtiPacketHandler.sendToPlayer(new PIonizeValueSync(syncVal, syncBuild), player);
                    }
                }



                //压强的大伤害
                if (pressureLevel>=1.5){
                    hurtBiome(living, EDamageSource.pressure(true, 10), Float.MAX_VALUE, pressureLevel);
                }

                float harmLevel = (float) getScorchValue(living)/volume;
                if (harmLevel>0.5){
                    hurtBiome(living, EDamageSource.scorched(true, (int) harmLevel), harmLevel * baseDamage, scorchLevel);
                    postScorchEffect(harmLevel,living);
                    if (living.level instanceof ServerLevel serverLevel){
                        serverLevel.sendParticles(ParticleTypes.FLAME, living.getX(), living.getY() + 0.5 * living.getBbHeight(), living.getZ(), (int) (harmLevel * 10), 0, 0, 0, 0.25);
                    }
                }
                harmLevel = (float) getFrozenValue(living)/volume;
                if (harmLevel>0.25){
                    hurtBiome(living, EDamageSource.frozen(true, (int) harmLevel), harmLevel * baseDamage * 0.5f, frozenLevel);
                    postFrozenEffect(harmLevel,living);
                    if (living.level instanceof ServerLevel serverLevel){
                        serverLevel.sendParticles(CoreParticles.FROST.get(), living.getX(), living.getY() + 0.5 * living.getBbHeight(), living.getZ(), (int) (harmLevel * 10), 0, 0, 0, 0.25);
                    }
                }
                harmLevel = (float) getPressureValue(living)/volume;
                if (harmLevel>0.1){
                    hurtBiome(living, EDamageSource.pressure(true, (int) harmLevel), harmLevel * baseMultiplier * 5 * living.getMaxHealth(), pressureLevel);
                    postPressureEffect(harmLevel,living);
                    if (living.level instanceof ServerLevel serverLevel){
                        serverLevel.sendParticles(ParticleTypes.SMOKE, living.getX(), living.getY() + 0.5 * living.getBbHeight(), living.getZ(), (int) (harmLevel * 10), 0, 0, 0, 0.25);
                    }
                }
                harmLevel = (float) getIonizeValue(living)/volume;
                if (harmLevel>0.1){
                    hurtBiome(living, EDamageSource.ionize(true, (int) harmLevel), harmLevel * baseMultiplier * living.getMaxHealth(), ionizeLevel);
                    postIonizeEffect(harmLevel,living);
                    if (living.level instanceof ServerLevel serverLevel){
                        serverLevel.sendParticles(etshtinkerParticleType.electric.get(), living.getX(), living.getY() + 0.5 * living.getBbHeight(), living.getZ(), (int) (harmLevel * 10), 0, 0, 0, 0.25);
                    }
                }
            }
        }
    }

    public static void postScorchEffect(float harmLevel,LivingEntity living){
        living.setSecondsOnFire((int) (20*harmLevel));
    }
    public static void postFrozenEffect(float harmLevel,LivingEntity living){
        living.setTicksFrozen((int) (20*harmLevel));
        living.wasInPowderSnow=true;
    }
    public static void postPressureEffect(float harmLevel,LivingEntity living){

    }
    public static void postIonizeEffect(float harmLevel,LivingEntity living){

    }

    public static void updateEnvironmentalAttribute(LivingEntity living){

    }


    public static void addScorchValue(@NotNull LivingEntity living, int amount) {
        CompoundTag nbt = living.getPersistentData();
        nbt.putInt(SCORCH_AMOUNT, nbt.getInt(SCORCH_AMOUNT) + amount);
    }
    public static void addFrozenValue(@NotNull LivingEntity living, int amount) {
        CompoundTag nbt = living.getPersistentData();
        nbt.putInt(FROZEN_AMOUNT, nbt.getInt(FROZEN_AMOUNT) + amount);
    }
    public static void addIonizeValue(@NotNull LivingEntity living, int amount) {
        CompoundTag nbt = living.getPersistentData();
        nbt.putInt(IONIZE_AMOUNT, nbt.getInt(IONIZE_AMOUNT) + amount);
    }
    public static void addPressureValue(@NotNull LivingEntity living, int amount) {
        CompoundTag nbt = living.getPersistentData();
        nbt.putInt(PRESSURE_AMOUNT, nbt.getInt(PRESSURE_AMOUNT) + amount);
    }

    public static int getScorchValue(@NotNull LivingEntity living) {
        CompoundTag nbt = ((EntityAccessor) living).cti$getRawPersistentData();
        return nbt != null ? nbt.getInt(SCORCH_AMOUNT) : 0;
    }
    public static int getFrozenValue(@NotNull LivingEntity living) {
        CompoundTag nbt = ((EntityAccessor) living).cti$getRawPersistentData();
        return nbt != null ? nbt.getInt(FROZEN_AMOUNT) : 0;
    }
    public static int getIonizeValue(@NotNull LivingEntity living) {
        CompoundTag nbt = ((EntityAccessor) living).cti$getRawPersistentData();
        return nbt != null ? nbt.getInt(IONIZE_AMOUNT) : 0;
    }
    public static int getPressureValue(@NotNull LivingEntity living) {
        CompoundTag nbt = ((EntityAccessor) living).cti$getRawPersistentData();
        return nbt != null ? nbt.getInt(PRESSURE_AMOUNT) : 0;
    }
    public static boolean isEnvironmentalSafe(@NotNull LivingEntity living){
        return getScorchValue(living)<0&&getFrozenValue(living)<0&&getIonizeValue(living)<0&&getPressureValue(living)<0;
    }

    public static int getEnvironmentalVolume(@NotNull LivingEntity living) {
        return 100;
    }

    public static float getIonizeResistance(LivingEntity living) {
        float resist = 0;
        AttributeInstance instance = living.getAttribute(CtiAttributes.IONIZE_RESISTANCE.get());
        if (instance!=null) {
            resist += (float) instance.getValue();
        }
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = living.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            Optional<IElectricShielding> shielding = getCapability(stack, ctiCapabilities.ELECTRIC_SHIELDING, null).resolve();
            if (shielding.isPresent()) {
                resist += shielding.get().getElectricShieldinng();
            } else if (stack.is(CtiTagkey.ENVIRONMENT_ADV)) {
                resist += 10f;
            }
        }
        return resist;
    }

    public static float getScorchResistance(LivingEntity living) {
        float resist = 0;
        AttributeInstance instance = living.getAttribute(CtiAttributes.SCORCHED_RESISTANCE.get());
        if (instance!=null) {
            resist += (float) instance.getValue();
        }
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = living.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            Optional<IScorchShielding> shielding = getCapability(stack, ctiCapabilities.SCORCH_SHIELDING, null).resolve();
            if (shielding.isPresent()) {
                resist += shielding.get().getScorchShieldinng();
            } else if (stack.is(CtiTagkey.PRESSURE_MINOR)) {
                resist += 0.3f;
            } else if (stack.is(CtiTagkey.ENVIRONMENT_ADV)) {
                resist += 10f;
            }
        }
        return resist;
    }

    public static float getFrozenResistance(LivingEntity living) {
        float resist = 0;
        AttributeInstance instance = living.getAttribute(CtiAttributes.FROZEN_RESISTANCE.get());
        if (instance!=null) {
            resist += (float) instance.getValue();
        }
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = living.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            Optional<IFreezeShielding> shielding = getCapability(stack, ctiCapabilities.FREEZE_SHIELDING, null).resolve();
            if (shielding.isPresent()) {
                resist += shielding.get().getFreezeShieldinng();
            } else if (stack.is(CtiTagkey.PRESSURE_MINOR)) {
                resist += 0.5f;
            } else if (stack.is(CtiTagkey.ENVIRONMENT_ADV)) {
                resist += 10f;
            }
        }
        return resist;
    }

    public static float getPressureResistance(LivingEntity living) {
        float resist = 0;
        AttributeInstance instance = living.getAttribute(CtiAttributes.PRESSURE_RESISTANCE.get());
        if (instance!=null) {
            resist += (float) instance.getValue();
        }
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = living.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            Optional<IPressureShielding> shielding = getCapability(stack, ctiCapabilities.PRESSURE_SHIELDING, null).resolve();
            if (shielding.isPresent()) {
                resist += shielding.get().getPressureShielding();
            } else if (stack.is(CtiTagkey.PRESSURE_MINOR)) {
                resist += 0.5f;
            } else if (stack.is(CtiTagkey.ENVIRONMENT_ADV)) {
                resist += 10f;
            }
        }
        return resist;
    }
    @NotNull
    public static <T> LazyOptional<T> getCapability(@Nullable ICapabilityProvider provider, @Nullable Capability<T> cap, @Nullable Direction side) {
        if (provider == null || cap == null || !cap.isRegistered()) {
            return LazyOptional.empty();
        }
        return provider.getCapability(cap, side);
    }
}
