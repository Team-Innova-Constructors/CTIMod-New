package com.hoshino.cti.Plugin;

import com.hoshino.cti.Cti;
import com.hoshino.cti.recipe.ElectrodeSide;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.fluid.InputFluid;
import dev.latvian.mods.kubejs.fluid.OutputFluid;
import dev.latvian.mods.kubejs.item.InputItem;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.EnumComponent;
import dev.latvian.mods.kubejs.recipe.component.FluidComponents;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;

import java.util.Locale;

public class KJSPlugin extends KubeJSPlugin {
    interface ElectrolysisJS {
        RecipeKey<InputFluid> INPUT = FluidComponents.INPUT.key("input");
        RecipeKey<OutputFluid[]> OUTPUT = FluidComponents.OUTPUT_ARRAY.key("outputs");
        RecipeKey<Integer> ELECTRONS = NumberComponent.INT.key("electrons");
        RecipeKey<Integer> ENERGY = NumberComponent.INT.key("energy");

        RecipeSchema SCHEMA = new RecipeSchema(INPUT,OUTPUT,ELECTRONS,ENERGY);
    }
    interface ElectrodeWearJS {
        RecipeKey<InputItem> INPUT = ItemComponents.INPUT.key("electrode");
        RecipeKey<Integer> ANODE_LIFE = NumberComponent.INT.key("anode_lifetime");
        RecipeKey<Integer> CATHODE_LIFE = NumberComponent.INT.key("cathode_lifetime");
        RecipeKey<OutputItem> ANODE_OUTPUT = ItemComponents.OUTPUT.key("anode_product").optional(OutputItem.EMPTY).allowEmpty();
        RecipeKey<OutputItem> CATHODE_OUTPUT = ItemComponents.OUTPUT.key("cathode_product").optional(OutputItem.EMPTY).allowEmpty();

        RecipeSchema SCHEMA = new RecipeSchema(INPUT,ANODE_LIFE,CATHODE_LIFE,ANODE_OUTPUT,CATHODE_OUTPUT);
    }
    interface ElectroplatingJS {
        RecipeKey<InputFluid> INPUT = FluidComponents.INPUT.key("fluid");
        RecipeKey<ElectrodeSide> SIDE = new EnumComponent<>(
                ElectrodeSide.class,
                side -> side.name().toLowerCase(Locale.ROOT),
                (type, raw) -> {
                    String clean = raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")
                            ? raw.substring(1, raw.length() - 1)
                            : raw;
                    for (ElectrodeSide value : type.getEnumConstants()) {
                        if (value.name().equalsIgnoreCase(clean)) {
                            return value;
                        }
                    }
                    return null;
                }
        ).key("side");
        RecipeKey<InputItem> ELECTRODE = ItemComponents.INPUT.key("electrode");
        RecipeKey<OutputItem> OUTPUT = ItemComponents.OUTPUT.key("output");

        RecipeSchema SCHEMA = new RecipeSchema(INPUT,SIDE,ELECTRODE,OUTPUT);
    }
    /**
     * 铸造炉冷却剂:event.recipes.cti.caster_coolant(Fluid.of('minecraft:water', 50), 100, 1.5)
     * 参数依次为 冷却剂流体(数量即单次消耗量)、持续时间、冷却速度倍率(与控制器倍率相乘)
     */
    interface CasterCoolantJS {
        RecipeKey<InputFluid> FLUID = FluidComponents.INPUT.key("fluid");
        RecipeKey<Integer> DURATION = NumberComponent.INT.key("duration");
        RecipeKey<Float> SPEED = NumberComponent.FLOAT.key("speed");

        RecipeSchema SCHEMA = new RecipeSchema(FLUID, DURATION, SPEED);
    }
    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        event.register(Cti.getResource("electrolyser_anode"),ElectrolysisJS.SCHEMA);
        event.register(Cti.getResource("electrolyser_cathode"),ElectrolysisJS.SCHEMA);
        event.register(Cti.getResource("electrolyser_electrode_wear"),ElectrodeWearJS.SCHEMA);
        event.register(Cti.getResource("electrolyser_electroplating"),ElectroplatingJS.SCHEMA);
        event.register(Cti.getResource("caster_coolant"),CasterCoolantJS.SCHEMA);
    }
}
