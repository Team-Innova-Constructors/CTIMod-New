package com.hoshino.cti.recipe;

import com.hoshino.cti.register.CtiItem;
import com.hoshino.cti.register.CtiRecipeTypes;
import lombok.Getter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.primitive.FloatLoadable;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.recipe.ICustomOutputRecipe;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;
import slimeknights.mantle.recipe.ingredient.FluidIngredient;
import slimeknights.tconstruct.library.recipe.fuel.IFluidContainer;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 铸造炉冷却剂配方,实现方式与匠魂的 MeltingFuel 类似
 * <pre>
 * {
 *   "type": "cti:caster_coolant",
 *   "fluid": {"fluid": "minecraft:water", "amount": 50},   // 冷却剂流体与单次消耗量
 *   "duration": 100,                                        // 单次消耗提供的冷却持续时间
 *   "speed": 0.5                                            // 冷却速度倍率(与控制器倍率相乘)
 * }
 * </pre>
 * KubeJS写法:{@code event.recipes.cti.caster_coolant(Fluid.of('minecraft:water', 50), 100, 1.5)}
 */
public class CasterCoolantRecipe implements ICustomOutputRecipe<IFluidContainer> {
    public static final RecordLoadable<CasterCoolantRecipe> LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(),
            LoadableRecipeSerializer.RECIPE_GROUP,
            FluidIngredient.LOADABLE.requiredField("fluid", r -> r.input),
            IntLoadable.FROM_ONE.requiredField("duration", CasterCoolantRecipe::getDuration),
            FloatLoadable.FROM_ZERO.requiredField("speed", CasterCoolantRecipe::getSpeed),
            CasterCoolantRecipe::new);

    @Getter
    private final ResourceLocation id;
    @Getter
    private final String group;
    private final FluidIngredient input;
    /** 单次消耗提供的冷却持续时间 */
    @Getter
    private final int duration;
    /** 冷却速度倍率 */
    @Getter
    private final float speed;

    public CasterCoolantRecipe(ResourceLocation id, String group, FluidIngredient input, int duration, float speed) {
        this.id = id;
        this.group = group;
        this.input = input;
        this.duration = duration;
        this.speed = speed;
    }

    @Override
    public boolean matches(IFluidContainer inv, Level level) {
        return matches(inv.getFluid());
    }

    /** 该冷却剂是否匹配给定流体 */
    public boolean matches(Fluid fluid) {
        return input.test(fluid);
    }

    /** 给定流体单次消耗的量 */
    public int getAmount(Fluid fluid) {
        return input.getAmount(fluid);
    }

    /** 所有可用的冷却剂流体(数量即单次消耗量) */
    public List<FluidStack> getInputs() {
        return input.getFluids();
    }

    @Override
    public RecipeType<?> getType() {
        return CtiRecipeTypes.CASTER_COOLANT.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ctiRecipes.CASTER_COOLANT_SERIALIZER.get();
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(CtiItem.BATCHED_CASTER_CONTROLLER.get());
    }

    /* 查找 */

    /** 流体 -> 冷却剂配方的查找缓存,配方重载时整体失效 */
    private static final Map<Fluid, Optional<CasterCoolantRecipe>> LOOKUP = new ConcurrentHashMap<>();
    private static volatile long lookupVersion = -1L;

    /**
     * 查找给定流体对应的冷却剂配方
     * @param level  用于获取配方管理器的世界(客户端/服务端均可)
     * @param fluid  流体
     * @return  冷却剂配方,不是冷却剂时返回null
     */
    @Nullable
    public static CasterCoolantRecipe find(@Nullable Level level, Fluid fluid) {
        if (level == null) {
            return null;
        }
        long version = ctiRecipes.getReloadVersion();
        if (lookupVersion != version) {
            LOOKUP.clear();
            lookupVersion = version;
        }
        Optional<CasterCoolantRecipe> cached = LOOKUP.get(fluid);
        if (cached != null) {
            return cached.orElse(null);
        }
        CasterCoolantRecipe found = null;
        for (CasterCoolantRecipe recipe : level.getRecipeManager().getAllRecipesFor(CtiRecipeTypes.CASTER_COOLANT.get())) {
            if (recipe.matches(fluid)) {
                found = recipe;
                break;
            }
        }
        LOOKUP.put(fluid, Optional.ofNullable(found));
        return found;
    }
}
