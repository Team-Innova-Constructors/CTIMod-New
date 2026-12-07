package com.hoshino.cti.Blocks.BlockEntity.botania;

import com.c2h6s.etshtinker.init.etshtinkerParticleType;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.PParticleRingS2C;
import com.hoshino.cti.recipe.ReactiveFlowerRecipe;
import com.hoshino.cti.recipe.RecipeMap;
import com.hoshino.cti.register.CtiBlockEntityType;
import com.hoshino.cti.register.CtiRecipeTypes;
import com.hoshino.cti.util.ParticleContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vazkii.botania.api.BotaniaForgeCapabilities;
import vazkii.botania.api.BotaniaForgeClientCapabilities;
import vazkii.botania.api.block_entity.BindableSpecialFlowerBlockEntity;
import vazkii.botania.api.block_entity.GeneratingFlowerBlockEntity;
import vazkii.botania.api.block_entity.RadiusDescriptor;
import vazkii.botania.common.handler.BotaniaSounds;
import vazkii.botania.common.helper.DelayHelper;
import vazkii.botania.common.helper.EntityHelper;

import java.util.ArrayList;
import java.util.List;

import static com.hoshino.cti.recipe.RecipeMap.getReactiveFlowerRecipes;

public class ReactiveFLowerBE extends GeneratingFlowerBlockEntity {
    private static final String TAG_BURN_TIME = "burnTime";
    private static final String TAG_PER_GENERATION = "perGeneration";
    private static final int RANGE = 3;

    private int burnTime = 0;
    private int perGeneration = 0;
    private int blaze = 0;
    private int ice = 0;
    private int air = 0;
    private int earth = 0;
    private int tickCollecting = 0;
    private List<ElementalType> usedTypes = new ArrayList<>();
    private LazyOptional<?> wandHudCap = LazyOptional.empty();

    public ReactiveFLowerBE(BlockPos pos, BlockState state) {
        super(CtiBlockEntityType.REACTIVE_FLOWER.get(), pos, state);
    }

    @Override
    public void tickFlower() {
        super.tickFlower();


        if (getLevel().isClientSide) {
            if (burnTime > 0 && getLevel().random.nextInt(10) == 0) {
                emitParticle(etshtinkerParticleType.nova.get(), 0.2 + Math.random() * 0.6, 0.7, 0.2 + Math.random() * 0.6, 0.0D, 0.0D, 0.0D);
            }
            return;
        } else {
            if (burnTime > 0 && perGeneration > 0) {
                var needed = getMaxMana() - getMana();
                needed = Math.min(needed, perGeneration);
                needed = Math.min(burnTime, needed);
                addMana(needed);
                burnTime -= needed;
                burnTime = Math.max(0, burnTime);
                setChanged();
                if (burnTime == 0) {
                    sync();
                }
            }
        }

        if (burnTime <= 0) {
            if (tickCollecting <= 40 && usedTypes.size() < 4) {
                if (getMana() < getMaxMana()) {
                    if (tickCollecting % 5 == 0) {
                        for (ItemEntity item : getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(getEffectivePos().offset(-RANGE, -RANGE, -RANGE), getEffectivePos().offset(RANGE + 1, RANGE + 1, RANGE + 1)))) {
                            ItemStack stack = item.getItem();
                            ReactiveFlowerRecipe flowerRecipe = findRecipe(getLevel(), stack);
                            if (flowerRecipe != null) {
                                var type = flowerRecipe.elementalType;
                                if (usedTypes.contains(type)) continue;
                                int i = flowerRecipe.elementalValue;
                                switch (type) {
                                    case ICE -> ice += i;
                                    case BLAZE -> blaze += i;
                                    case EARTH -> earth += i;
                                    case AERIAL -> air += i;
                                }
                                usedTypes.add(type);
                                EntityHelper.shrinkItem(item);
                                setChanged();
                            }
                        }
                    }
                    if (!usedTypes.isEmpty())
                        tickCollecting++;
                }
            } else {
                tickCollecting = 0;
                int manaBlazeIce = Math.min(blaze, ice)*2;
                int manaAirEarth = Math.min(earth,air)*2;
                int manaTotal = manaBlazeIce>0?manaBlazeIce:manaAirEarth;
                manaTotal = manaAirEarth>0&&manaBlazeIce>0?Math.min(manaAirEarth,manaBlazeIce)*2:manaTotal;
                var manaPerTick = blaze>0&&ice>0&&air>0&&earth>0?Mth.clamp(manaTotal / 1000, 1, 2000):50;
                if (manaTotal > 0) {
                    burnTime = manaTotal;
                    perGeneration = manaPerTick;
                    blaze = 0;
                    ice = 0;
                    air = 0;
                    earth = 0;
                    usedTypes.clear();
                    setChanged();
                    level.playSound(null, getEffectivePos(), BotaniaSounds.endoflame, SoundSource.BLOCKS, 1F, 1F);
                    if (level instanceof ServerLevel serverLevel) {
                        CtiPacketHandler.sendToChunk(new PParticleRingS2C(0.5f, 0.05f, Vec3.atCenterOf(getBlockPos()).add(0, 0.2, 0), etshtinkerParticleType.quark_disassemble.get(), 30), serverLevel.getChunkAt(getBlockPos()));
                    }
                    sync();
                }
            }

        }
    }


    @Override
    public int getMaxMana() {
        return 2000;
    }

    @Override
    public int getColor() {
        return 0x7C56FF;
    }

    @Override
    public RadiusDescriptor getRadius() {
        return RadiusDescriptor.Rectangle.square(getEffectivePos(), RANGE);
    }

    @Override
    public void writeToPacketNBT(CompoundTag cmp) {
        super.writeToPacketNBT(cmp);
        cmp.putInt(TAG_BURN_TIME, burnTime);
        cmp.putInt(TAG_PER_GENERATION, perGeneration);
        cmp.putInt("blaze", blaze);
        cmp.putInt("ice", ice);
        cmp.putInt("air", air);
        cmp.putInt("earth", earth);
        cmp.putInt("tickCollecting", tickCollecting);
        int usedMask = 0;
        for (ElementalType type : usedTypes) {
            usedMask |= (1 << type.ordinal());
        }
        cmp.putInt("usedTypesMask", usedMask);
    }

    @Override
    public void readFromPacketNBT(CompoundTag cmp) {
        super.readFromPacketNBT(cmp);

        burnTime = cmp.getInt(TAG_BURN_TIME);
        perGeneration = cmp.getInt(TAG_PER_GENERATION);
        blaze = cmp.getInt("blaze");
        ice = cmp.getInt("ice");
        air = cmp.getInt("air");
        earth = cmp.getInt("earth");
        tickCollecting = cmp.getInt("tickCollecting");
        usedTypes.clear();
        int usedMask = cmp.getInt("usedTypesMask");
        for (ElementalType type : ElementalType.values()) {
            if ((usedMask & (1 << type.ordinal())) != 0) {
                usedTypes.add(type);
            }
        }
    }

    @Nullable
    public static ReactiveFlowerRecipe findRecipe(@Nullable Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        var item = stack.getItem();
        if (level != null) {
            for (ReactiveFlowerRecipe recipe : level.getRecipeManager().getAllRecipesFor(CtiRecipeTypes.REACTIVE_FLOWER.get())) {
                if (recipe.itemInput == item) {
                    return recipe;
                }
            }
        }
        return getReactiveFlowerRecipes().get(item);
    }

    public static int getElementalValue(ItemStack stack) {
        var item = stack.getItem();
        if (getReactiveFlowerRecipes().containsKey(item))
            return getReactiveFlowerRecipes().get(item).elementalValue;
        return 0;
    }

    @Nullable
    public static ElementalType getElementalType(ItemStack stack){
        var item = stack.getItem();
        if (getReactiveFlowerRecipes().containsKey(item))
            return getReactiveFlowerRecipes().get(item).elementalType;
        return null;
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.wandHudCap.invalidate();
        this.wandHudCap = LazyOptional.empty();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == BotaniaForgeClientCapabilities.WAND_HUD) {
            if (!this.wandHudCap.isPresent()) {
                this.wandHudCap = LazyOptional.of(() -> new BindableSpecialFlowerBlockEntity.BindableFlowerWandHud<>(this));
            }
            return this.wandHudCap.cast();
        }
        return super.getCapability(cap, side);
    }


    public enum ElementalType{
        EARTH,
        BLAZE,
        AERIAL,
        ICE
    }
}
