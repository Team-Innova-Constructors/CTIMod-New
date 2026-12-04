package com.hoshino.cti.recipe;

import appeng.core.definitions.AEParts;
import appeng.items.parts.PartItem;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.hoshino.cti.Cti;
import com.hoshino.cti.register.CtiRecipeTypes;
import com.hoshino.cti.util.PanelCondition;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.gas.Gas;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.chemical.infuse.InfusionStack;
import mekanism.api.chemical.pigment.PigmentStack;
import mekanism.api.chemical.slurry.SlurryStack;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.common.FluidStackLoadable;
import slimeknights.mantle.data.loadable.common.ItemStackLoadable;

import java.util.ArrayList;
import java.util.List;

public class AnnihilationPanelRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    public final PanelCondition condition;
    public final PartItem<?> panel;
    public final int ticks;
    public final ResourceKey<Level> dimension;
    public final List<ChemicalStack<?>> chemicalOutputs;
    public final List<FluidStack> fluidOutputs;
    public final List<ItemStack> itemOutputs;
    public final Component additionalCondition;
    @NotNull public final ItemStack itemInput;

    public static AnnihilationPanelRecipe EMPTY = new AnnihilationPanelRecipe(Cti.getResource("panel_recipe/empty"), AEParts.ANNIHILATION_PLANE.asItem(), PanelCondition.NULL, 0, null, List.of(), List.of(), List.of());

    public AnnihilationPanelRecipe(ResourceLocation id, PartItem<?> panel, PanelCondition condition, int ticks, ResourceKey<Level> dimension, List<ChemicalStack<?>> chemicalOutputs, List<FluidStack> fluidOutputs, List<ItemStack> itemOutputs) {
        this(id, panel, condition, ticks, dimension, chemicalOutputs, fluidOutputs, itemOutputs, null, ItemStack.EMPTY);
    }

    public AnnihilationPanelRecipe(ResourceLocation id, PartItem<?> panel, PanelCondition condition, int ticks, ResourceKey<Level> dimension, List<ChemicalStack<?>> chemicalOutputs, List<FluidStack> fluidOutputs, List<ItemStack> itemOutputs, Component component) {
        this(id, panel, condition, ticks, dimension, chemicalOutputs, fluidOutputs, itemOutputs, component, ItemStack.EMPTY);
    }

    public AnnihilationPanelRecipe(ResourceLocation id, PartItem<?> panel, PanelCondition condition, int ticks, ResourceKey<Level> dimension, List<ChemicalStack<?>> chemicalOutputs, List<FluidStack> fluidOutputs, List<ItemStack> itemOutputs, ItemStack input) {
        this(id, panel, condition, ticks, dimension, chemicalOutputs, fluidOutputs, itemOutputs, null, input);
    }

    public AnnihilationPanelRecipe(ResourceLocation id, PartItem<?> panel, PanelCondition condition, int ticks, @Nullable ResourceKey<Level> dimension, List<ChemicalStack<?>> chemicalOutputs, List<FluidStack> fluidOutputs, List<ItemStack> itemOutputs, @Nullable Component additionalCondition, @NotNull ItemStack itemInput) {
        this.id = id;
        this.condition = condition;
        this.panel = panel;
        this.ticks = ticks;
        this.dimension = dimension;
        this.chemicalOutputs = chemicalOutputs;
        this.fluidOutputs = fluidOutputs;
        this.itemOutputs = itemOutputs;
        this.additionalCondition = additionalCondition;
        this.itemInput = itemInput;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        return false;
    }

    @Override
    public @NotNull ItemStack assemble(SimpleContainer pContainer) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return false;
    }

    @Override
    public @NotNull ItemStack getResultItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return this.id;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ctiRecipes.PANEL_RECIPE_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return CtiRecipeTypes.PANEL_RECIPE.get();
    }

    public static class Type implements RecipeType<AnnihilationPanelRecipe> {
        public static Type type = new Type();
        public static final String ID = "panel_recipe";
    }

    public static class Serializer implements RecipeSerializer<AnnihilationPanelRecipe> {
        public static Serializer INSTANCE = new Serializer();

        private static PanelCondition parseCondition(String name) {
            for (PanelCondition cond : PanelCondition.values()) {
                if (cond.name().equalsIgnoreCase(name)) {
                    return cond;
                }
            }
            throw new JsonSyntaxException("Invalid PanelCondition: " + name);
        }

        @Override
        public AnnihilationPanelRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            Item panelItem = Loadables.ITEM.getOrDefault(pSerializedRecipe, "panel", AEParts.ANNIHILATION_PLANE.asItem());
            if (!(panelItem instanceof PartItem<?> partItem)) {
                throw new JsonSyntaxException("Panel item must be an AE2 PartItem: " + panelItem);
            }
            PanelCondition condition = parseCondition(GsonHelper.getAsString(pSerializedRecipe, "condition", "null"));
            int ticks = GsonHelper.getAsInt(pSerializedRecipe, "ticks", 200);
            ResourceKey<Level> dimension = pSerializedRecipe.has("dimension")
                    ? ResourceKey.create(Registry.DIMENSION_REGISTRY, new ResourceLocation(GsonHelper.getAsString(pSerializedRecipe, "dimension")))
                    : null;
            ItemStack itemInput = pSerializedRecipe.has("item_input")
                    ? ItemStackLoadable.OPTIONAL_STACK_NBT.getIfPresent(pSerializedRecipe, "item_input")
                    : ItemStack.EMPTY;
            List<ItemStack> itemOutputs = pSerializedRecipe.has("item_outputs")
                    ? ItemStackLoadable.REQUIRED_STACK_NBT.list(0).getIfPresent(pSerializedRecipe, "item_outputs")
                    : List.of();
            List<FluidStack> fluidOutputs = pSerializedRecipe.has("fluid_outputs")
                    ? FluidStackLoadable.REQUIRED_STACK_NBT.list(0).getIfPresent(pSerializedRecipe, "fluid_outputs")
                    : List.of();
            List<ChemicalStack<?>> chemicalOutputs = new ArrayList<>();
            if (pSerializedRecipe.has("gas_outputs")) {
                JsonArray gases = GsonHelper.getAsJsonArray(pSerializedRecipe, "gas_outputs");
                for (JsonElement element : gases) {
                    JsonObject obj = GsonHelper.convertToJsonObject(element, "gas_output");
                    ResourceLocation gasId = new ResourceLocation(GsonHelper.getAsString(obj, "gas"));
                    long amount = GsonHelper.getAsLong(obj, "amount");
                    Gas gas = MekanismAPI.gasRegistry().getValue(gasId);
                    if (gas == null || gas.isEmptyType()) {
                        throw new JsonSyntaxException("Unknown gas: " + gasId);
                    }
                    chemicalOutputs.add(new GasStack(gas, amount));
                }
            }
            Component additionalCondition = pSerializedRecipe.has("additional_condition")
                    ? Component.Serializer.fromJson(pSerializedRecipe.get("additional_condition"))
                    : null;
            return new AnnihilationPanelRecipe(pRecipeId, partItem, condition, ticks, dimension,
                    List.copyOf(chemicalOutputs), fluidOutputs, itemOutputs, additionalCondition, itemInput);
        }

        @Override
        public @Nullable AnnihilationPanelRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Item panelItem = Loadables.ITEM.decode(pBuffer);
            PartItem<?> partItem = panelItem instanceof PartItem<?> p ? p : AEParts.ANNIHILATION_PLANE.asItem();
            PanelCondition condition = pBuffer.readEnum(PanelCondition.class);
            int ticks = pBuffer.readVarInt();
            ResourceKey<Level> dimension = pBuffer.readBoolean()
                    ? ResourceKey.create(Registry.DIMENSION_REGISTRY, pBuffer.readResourceLocation())
                    : null;
            ItemStack itemInput = pBuffer.readItem();
            List<ItemStack> itemOutputs = pBuffer.readList(FriendlyByteBuf::readItem);
            List<FluidStack> fluidOutputs = pBuffer.readList(FriendlyByteBuf::readFluidStack);
            int chemCount = pBuffer.readVarInt();
            List<ChemicalStack<?>> chemicalOutputs = new ArrayList<>(chemCount);
            for (int i = 0; i < chemCount; i++) {
                byte kind = pBuffer.readByte();
                ChemicalStack<?> stack = switch (kind) {
                    case 0 -> GasStack.readFromPacket(pBuffer);
                    case 1 -> InfusionStack.readFromPacket(pBuffer);
                    case 2 -> PigmentStack.readFromPacket(pBuffer);
                    case 3 -> SlurryStack.readFromPacket(pBuffer);
                    default -> GasStack.EMPTY;
                };
                if (!stack.isEmpty()) {
                    chemicalOutputs.add(stack);
                }
            }
            Component additionalCondition = pBuffer.readBoolean() ? pBuffer.readComponent() : null;
            return new AnnihilationPanelRecipe(pRecipeId, partItem, condition, ticks, dimension,
                    List.copyOf(chemicalOutputs), fluidOutputs, itemOutputs, additionalCondition, itemInput);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, AnnihilationPanelRecipe pRecipe) {
            Loadables.ITEM.encode(pBuffer, pRecipe.panel);
            pBuffer.writeEnum(pRecipe.condition);
            pBuffer.writeVarInt(pRecipe.ticks);
            pBuffer.writeBoolean(pRecipe.dimension != null);
            if (pRecipe.dimension != null) {
                pBuffer.writeResourceLocation(pRecipe.dimension.location());
            }
            pBuffer.writeItem(pRecipe.itemInput);
            pBuffer.writeCollection(pRecipe.itemOutputs, FriendlyByteBuf::writeItem);
            pBuffer.writeCollection(pRecipe.fluidOutputs, FriendlyByteBuf::writeFluidStack);
            pBuffer.writeVarInt(pRecipe.chemicalOutputs.size());
            for (ChemicalStack<?> stack : pRecipe.chemicalOutputs) {
                if (stack instanceof GasStack) {
                    pBuffer.writeByte(0);
                    stack.writeToPacket(pBuffer);
                } else if (stack instanceof InfusionStack) {
                    pBuffer.writeByte(1);
                    stack.writeToPacket(pBuffer);
                } else if (stack instanceof PigmentStack) {
                    pBuffer.writeByte(2);
                    stack.writeToPacket(pBuffer);
                } else if (stack instanceof SlurryStack) {
                    pBuffer.writeByte(3);
                    stack.writeToPacket(pBuffer);
                } else {
                    pBuffer.writeByte(0);
                    GasStack.EMPTY.writeToPacket(pBuffer);
                }
            }
            pBuffer.writeBoolean(pRecipe.additionalCondition != null);
            if (pRecipe.additionalCondition != null) {
                pBuffer.writeComponent(pRecipe.additionalCondition);
            }
        }
    }
}
