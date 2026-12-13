package com.hoshino.cti.register;

import com.hoshino.cti.Cti;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CtiAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, Cti.MOD_ID);

    public static final RegistryObject<Attribute> SCORCHED_RESISTANCE = ATTRIBUTES.register("scorch_resistance",()->new RangedAttribute("attribute.cti.scorch_resistance",0,-1024,1024D).setSyncable(true));
    public static final RegistryObject<Attribute> FROZEN_RESISTANCE = ATTRIBUTES.register("frozen_resistance",()->new RangedAttribute("attribute.cti.frozen_resistance",0,-1024,1024D).setSyncable(true));
    public static final RegistryObject<Attribute> PRESSURE_RESISTANCE = ATTRIBUTES.register("pressure_resistance",()->new RangedAttribute("attribute.cti.pressure_resistance",0,-1024,1024D).setSyncable(true));
    public static final RegistryObject<Attribute> IONIZE_RESISTANCE = ATTRIBUTES.register("ionize_resistance",()->new RangedAttribute("attribute.cti.ionize_resistance",0,-1024,1024D).setSyncable(true));
    public static final RegistryObject<Attribute> MAX_INSATIABLE = ATTRIBUTES.register("max_insatiable",()->new RangedAttribute("attribute.cti.max_insatiable",0,0,Short.MAX_VALUE).setSyncable(true));
    /** 掣光值上限（显示用，默认 50；实际数值由 {@code RadianceHandler#syncMaxRadianceAttribute} 每 tick 从主手工具算出来写入）。 */
    public static final RegistryObject<Attribute> MAX_RADIANCE = ATTRIBUTES.register("max_radiance",()->new RangedAttribute("attribute.cti.max_radiance",50,0,Short.MAX_VALUE).setSyncable(true));
    public static final RegistryObject<Attribute> BURNT_INFLICT = ATTRIBUTES.register("burnt_inflict",()->new RangedAttribute("attribute.cti.burnt_inflict",0,0,Integer.MAX_VALUE).setSyncable(true));
    public static final RegistryObject<Attribute> BURNT_ATTACK_SPEED = ATTRIBUTES.register("burnt_attack_speed",()->new RangedAttribute("attribute.cti.burnt_attack_speed",2,0.1,20).setSyncable(true));
}
