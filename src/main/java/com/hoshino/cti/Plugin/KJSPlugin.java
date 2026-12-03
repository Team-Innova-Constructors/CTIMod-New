package com.hoshino.cti.Plugin;

import com.hoshino.cti.Cti;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.fluid.InputFluid;
import dev.latvian.mods.kubejs.fluid.OutputFluid;
import dev.latvian.mods.kubejs.item.InputItem;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.FluidComponents;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;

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
        RecipeKey<OutputItem> ANODE_OUTPUT = ItemComponents.OUTPUT.key("anode_product");
        RecipeKey<OutputItem> CATHODE_OUTPUT = ItemComponents.OUTPUT.key("cathode_product");

        RecipeSchema SCHEMA = new RecipeSchema(INPUT,ANODE_LIFE,CATHODE_LIFE,ANODE_OUTPUT,CATHODE_OUTPUT);
    }
    interface ElectroplatingJS {
        RecipeKey<InputFluid> INPUT = FluidComponents.INPUT.key("fluid");
        RecipeKey<String> SIDE = StringComponent.ID.key("side");
        RecipeKey<InputItem> ELECTRODE = ItemComponents.INPUT.key("electrode");
        RecipeKey<OutputItem> OUTPUT = ItemComponents.OUTPUT.key("output");

        RecipeSchema SCHEMA = new RecipeSchema(INPUT,SIDE,ELECTRODE,OUTPUT);
    }
    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        event.register(Cti.getResource("electrolyser_anode"),ElectrolysisJS.SCHEMA);
        event.register(Cti.getResource("electrolyser_cathode"),ElectrolysisJS.SCHEMA);
        event.register(Cti.getResource("electrolyser_electrode_wear"),ElectrodeWearJS.SCHEMA);
        event.register(Cti.getResource("electrolyser_electroplating"),ElectroplatingJS.SCHEMA);
    }
}
