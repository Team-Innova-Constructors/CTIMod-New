package com.hoshino.cti.recipe;

import com.hoshino.cti.register.CtiRecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.common.ItemStackLoadable;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.data.loadable.primitive.FloatLoadable;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

import javax.annotation.Nullable;

/**
 * 电极损耗配方
 * 定义电极在阳极/阴极炉中的使用寿命(电解次数),以及损耗后替换电极的产物与概率
 * 序列化采用Mantle的Loadable体系
 */
public class ElectrodeWearRecipe implements Recipe<SimpleContainer> {
    /* 复用字段 */
    protected static final LoadableField<Ingredient, ElectrodeWearRecipe> ELECTRODE = IngredientLoadable.DISALLOW_EMPTY.requiredField("electrode", ElectrodeWearRecipe::getElectrode);
    protected static final LoadableField<Integer, ElectrodeWearRecipe> ANODE_LIFETIME = IntLoadable.FROM_ZERO.requiredField("anode_lifetime", r -> r.anodeLifetime);
    protected static final LoadableField<Integer, ElectrodeWearRecipe> CATHODE_LIFETIME = IntLoadable.FROM_ZERO.requiredField("cathode_lifetime", r -> r.cathodeLifetime);
    protected static final LoadableField<WearProduct, ElectrodeWearRecipe> ANODE_PRODUCT = WearProduct.LOADER.nullableField("anode_product", r -> r.anodeProduct.stack().isEmpty() ? null : r.anodeProduct);
    protected static final LoadableField<WearProduct, ElectrodeWearRecipe> CATHODE_PRODUCT = WearProduct.LOADER.nullableField("cathode_product", r -> r.cathodeProduct.stack().isEmpty() ? null : r.cathodeProduct);

    /** 加载器 */
    public static final RecordLoadable<ElectrodeWearRecipe> LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(), ELECTRODE, ANODE_LIFETIME, CATHODE_LIFETIME, ANODE_PRODUCT, CATHODE_PRODUCT,
            ElectrodeWearRecipe::new);

    private final ResourceLocation id;
    private final Ingredient electrode;
    private final int anodeLifetime;
    private final int cathodeLifetime;
    private final WearProduct anodeProduct;
    private final WearProduct cathodeProduct;

    public ElectrodeWearRecipe(ResourceLocation id, Ingredient electrode, int anodeLifetime, int cathodeLifetime, @Nullable WearProduct anodeProduct, @Nullable WearProduct cathodeProduct) {
        this.id = id;
        this.electrode = electrode;
        this.anodeLifetime = anodeLifetime;
        this.cathodeLifetime = cathodeLifetime;
        this.anodeProduct = anodeProduct == null ? WearProduct.EMPTY : anodeProduct;
        this.cathodeProduct = cathodeProduct == null ? WearProduct.EMPTY : cathodeProduct;
    }

    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && electrode.test(stack);
    }

    public Ingredient getElectrode() {
        return electrode;
    }

    public WearProduct getAnodeProduct() {
        return anodeProduct;
    }

    public WearProduct getCathodeProduct() {
        return cathodeProduct;
    }

    /**
     * 获取电极在指定炉侧的使用寿命(电解次数)
     */
    public int getLifetime(ElectrodeSide side) {
        return side.isAnode() ? anodeLifetime : cathodeLifetime;
    }

    /**
     * 获取电极在指定炉侧损耗后的替换产物与掉落概率
     */
    public WearProduct getProduct(ElectrodeSide side) {
        return side.isAnode() ? anodeProduct : cathodeProduct;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        return false;
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return false;
    }

    @Override
    public ItemStack getResultItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ctiRecipes.ELECTRODE_WEAR_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return CtiRecipeTypes.ELECTRODE_WEAR.get();
    }

    /**
     * 损耗产物:物品与掉落概率(未通过概率检定时只移除电极不给产物)
     */
    public record WearProduct(ItemStack stack, float chance) {
        public static final WearProduct EMPTY = new WearProduct(ItemStack.EMPTY, 0f);

        /* 字段 */
        private static final LoadableField<ItemStack, WearProduct> STACK = ItemStackLoadable.OPTIONAL_STACK_NBT.directField(WearProduct::stack);
        private static final LoadableField<Float, WearProduct> CHANCE = FloatLoadable.PERCENT.defaultField("chance", 1.0f, true, WearProduct::chance);

        /** 加载器 */
        public static final RecordLoadable<WearProduct> LOADER = RecordLoadable.create(STACK, CHANCE, WearProduct::new)
                .compact(ItemStackLoadable.OPTIONAL_ITEM.flatXmap(stack -> new WearProduct(stack, stack.isEmpty() ? 0f : 1.0f), WearProduct::stack),
                        p -> !p.stack().isEmpty() && p.stack().getCount() == 1 && !p.stack().hasTag() && p.chance() == 1.0f);

        public WearProduct {
            // 允许省略item字段或传入空物品;空产物概率统一归零
            if (stack == null || stack.isEmpty()) {
                stack = ItemStack.EMPTY;
                chance = 0f;
            }
        }
    }
}
