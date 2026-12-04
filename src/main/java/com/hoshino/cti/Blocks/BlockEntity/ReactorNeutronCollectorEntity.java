package com.hoshino.cti.Blocks.BlockEntity;

import com.hoshino.cti.Blocks.Machine.ReactorNeutronCollectorBlock;
import com.hoshino.cti.Screen.menu.ReactorNeutronCollectorMenu;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.PMachineEnergySync;
import com.hoshino.cti.recipe.ReactorNeutronCollectorRecipe;
import com.hoshino.cti.recipe.RecipeMap;
import com.hoshino.cti.register.CtiBlock;
import com.hoshino.cti.register.CtiBlockEntityType;
import com.hoshino.cti.register.CtiRecipeTypes;
import com.hoshino.cti.util.DimensionConstants;
import com.hoshino.cti.util.EmptyHandlers;
import com.hoshino.cti.util.ctiEnergyStore;
import committee.nova.mods.avaritia.init.registry.ModItems;
import mekanism.api.Action;
import mekanism.api.chemical.gas.Gas;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.chemical.gas.IGasHandler;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registries.MekanismGases;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.c2h6s.etshtinker.etshtinker.EtSHrnd;

public class ReactorNeutronCollectorEntity extends GeneralMachineEntity implements MenuProvider {
    public ReactorNeutronCollectorEntity(BlockPos blockPos, BlockState blockState) {
        super(CtiBlockEntityType.REACTOR_NEUTRON_COLLECTOR.get(), blockPos, blockState);
        this.DATA = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> ReactorNeutronCollectorEntity.this.PROGRESS & 0xFFFF;
                    case 1 -> (ReactorNeutronCollectorEntity.this.PROGRESS >>> 16) & 0xFFFF;
                    case 2 -> ReactorNeutronCollectorEntity.this.MAX_PROGRESS & 0xFFFF;
                    case 3 -> (ReactorNeutronCollectorEntity.this.MAX_PROGRESS >>> 16) & 0xFFFF;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> ReactorNeutronCollectorEntity.this.PROGRESS = (ReactorNeutronCollectorEntity.this.PROGRESS & 0xFFFF0000) | (value & 0xFFFF);
                    case 1 -> ReactorNeutronCollectorEntity.this.PROGRESS = (ReactorNeutronCollectorEntity.this.PROGRESS & 0x0000FFFF) | ((value & 0xFFFF) << 16);
                    case 2 -> ReactorNeutronCollectorEntity.this.MAX_PROGRESS = (ReactorNeutronCollectorEntity.this.MAX_PROGRESS & 0xFFFF0000) | (value & 0xFFFF);
                    case 3 -> ReactorNeutronCollectorEntity.this.MAX_PROGRESS = (ReactorNeutronCollectorEntity.this.MAX_PROGRESS & 0x0000FFFF) | ((value & 0xFFFF) << 16);
                }
            }

            @Override
            public int getCount() {
                return 4;
            }
        };
    }

    public ContainerData DATA;
    public int PROGRESS = 0;
    public int MAX_PROGRESS = 100000000;
    public int MAX_PROGRESS_STORAGE = 1000000000;
    public Item lastOutput = null;
    protected Component DISPLAY_NAME = Component.translatable("cti.machine.reactor_neutron_collector").withStyle(ChatFormatting.DARK_PURPLE);
    protected int MAX_ENERGY = 2000000000;
    protected int MAX_TRANSFER = 2000000000;
    protected int BASE_ENERGY_PERTICK = 100000;
    protected int BASE_SODIUM = 100000000;
    protected int BASE_SODIUM_PERTICK = 100000;
    public int CurrentEnergy = 0;


    public final ctiEnergyStore ENERGY_STORAGE = new ctiEnergyStore(getMaxEnergy(), getMaxTransfer()) {
        @Override
        public void onEnergyChange() {
            setChanged();
        }
    };

    private final ItemStackHandler itemStackHandler = new ItemStackHandler(1) {
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return true;
        }
    };

    private final IGasHandler gasHandler = new IGasHandler() {

        @Override
        public int getTanks() {
            return 0;
        }

        @Override
        public GasStack getChemicalInTank(int i) {
            return GasStack.EMPTY;
        }

        @Override
        public void setChemicalInTank(int i, GasStack stack) {

        }

        @Override
        public long getTankCapacity(int i) {
            return 0;
        }

        @Override
        public boolean isValid(int i, GasStack stack) {
            return false;
        }

        @Override
        public GasStack insertChemical(int i, GasStack stack, Action action) {
            return GasStack.EMPTY;
        }

        @Override
        public GasStack extractChemical(int i, long l, Action action) {
            return GasStack.EMPTY;
        }
    };

    public int getMaxEnergy() {
        return this.MAX_ENERGY;
    }

    public int getMaxTransfer() {
        return this.MAX_TRANSFER;
    }

    public int getMaxProgress() {
        return this.MAX_PROGRESS;
    }

    public int getEnergyPerTick() {
        return this.BASE_ENERGY_PERTICK;
    }


    private LazyOptional<ItemStackHandler> LazyitemStackHandler = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> LazyenergyHandler = LazyOptional.empty();
    private LazyOptional<IGasHandler> LazyGasHandler = LazyOptional.empty();

    public Component getDisplayName() {
        return DISPLAY_NAME;
    }


    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction direction) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return LazyitemStackHandler.cast();
        }
        if (capability == ForgeCapabilities.ENERGY) {
            return LazyenergyHandler.cast();
        }
        Direction locDir = this.getBlockState().getValue(ReactorNeutronCollectorBlock.FACING);
        if (capability == Capabilities.GAS_HANDLER && (direction == locDir.getClockWise() || direction == locDir.getCounterClockWise())) {
            return LazyGasHandler.cast();
        }
        return super.getCapability(capability, direction);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        LazyitemStackHandler = LazyOptional.of(() -> itemStackHandler);
        LazyenergyHandler = LazyOptional.of(() -> ENERGY_STORAGE);
        LazyGasHandler = LazyOptional.of(() -> gasHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        LazyitemStackHandler.invalidate();
        LazyenergyHandler.invalidate();
        LazyGasHandler.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag nbt) {
        nbt.put("inventory", itemStackHandler.serializeNBT());
        nbt.put("energy_store", ENERGY_STORAGE.serializeNBT());
        nbt.putInt("reactor_neutron_collector.progress", this.PROGRESS);
        if (this.lastOutput != null) {
            var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(this.lastOutput);
            if (key != null) {
                nbt.putString("reactor_neutron_collector.last_output", key.toString());
            }
        }
        super.saveAdditional(nbt);
    }

    @Override
    public void load(CompoundTag nbt) {
        itemStackHandler.deserializeNBT(nbt.getCompound("inventory"));
        ENERGY_STORAGE.deserializeNBT(nbt.get("energy_store"));
        this.PROGRESS = nbt.getInt("reactor_neutron_collector.progress");
        if (nbt.contains("reactor_neutron_collector.last_output")) {
            this.lastOutput = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(nbt.getString("reactor_neutron_collector.last_output")));
        } else {
            this.lastOutput = null;
        }
        super.load(nbt);
    }

    public void dropItem() {
        if (itemStackHandler.getSlots() > 0) {
            SimpleContainer container = new SimpleContainer(itemStackHandler.getSlots());
            for (int i = 0; i < itemStackHandler.getSlots(); i++) {
                container.setItem(i, itemStackHandler.getStackInSlot(i));
            }
            if (this.level != null) {
                Containers.dropContents(this.level, this.worldPosition, container);
            }
        }
    }

    @Nullable
    public ctiEnergyStore getEnergyStorage() {
        return ENERGY_STORAGE;
    }


    public static void tick(Level level, BlockPos blockPos, BlockState state, ReactorNeutronCollectorEntity entity) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return;
        }
        entity.syncEnergyIfNeeded(serverLevel, entity.ENERGY_STORAGE.getEnergyStored());
        if (!state.is(CtiBlock.reactor_neutron_collector.get())) {
            return;
        }
        for (Direction direction : Direction.values()) {
            if (entity.ENERGY_STORAGE.getEnergyStored() > 0) {
                BlockPos neighborPos = entity.getBlockPos().relative(direction);
                if (!level.isLoaded(neighborPos)) continue;
                BlockEntity energyContainer = level.getBlockEntity(neighborPos);
                if (energyContainer != null && energyContainer.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite()).isPresent()) {
                    IEnergyStorage storage = energyContainer.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite()).orElse(null);
                    int amount = Math.min(storage.receiveEnergy(entity.ENERGY_STORAGE.getEnergyStored(), true), entity.ENERGY_STORAGE.extractEnergy(entity.ENERGY_STORAGE.getEnergyStored(), true));
                    if (storage.receiveEnergy(amount, true) == amount) {
                        storage.receiveEnergy(amount, false);
                        entity.ENERGY_STORAGE.extractEnergy(amount, false);
                    }
                }
            } else break;
        }

        boolean good = level.dimension().equals(DimensionConstants.IONIZED_GLACIO);

        Direction direction = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        BlockPos inputPos = blockPos.relative(direction.getClockWise());
        BlockPos outputPos = blockPos.relative(direction.getCounterClockWise());
        BlockPos itemPos = blockPos.above();
        if (!level.isLoaded(inputPos) || !level.isLoaded(outputPos) || !level.isLoaded(itemPos)) {
            return;
        }
        BlockEntity inputContainer = level.getBlockEntity(inputPos);
        BlockEntity outputContainer = level.getBlockEntity(outputPos);
        BlockEntity itemContainer = level.getBlockEntity(itemPos);
        if (itemContainer == null || outputContainer == null || inputContainer == null) {
            return;
        }
        LazyOptional<IGasHandler> inputOptional = inputContainer.getCapability(Capabilities.GAS_HANDLER, direction.getCounterClockWise());
        LazyOptional<IGasHandler> outputOptional = outputContainer.getCapability(Capabilities.GAS_HANDLER, direction.getClockWise());
        LazyOptional<IItemHandler> itemOptional = itemContainer.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN);
        IGasHandler inputHandler = inputOptional.orElse(EmptyHandlers.GAS_EMPTY);
        IGasHandler outputHandler = outputOptional.orElse(EmptyHandlers.GAS_EMPTY);
        IItemHandler itemHandler = itemOptional.orElse(EmptyHandlers.ITEM_EMPTY);
        if (inputHandler.equals(EmptyHandlers.GAS_EMPTY) || outputHandler.equals(EmptyHandlers.GAS_EMPTY) || itemHandler.equals(EmptyHandlers.ITEM_EMPTY)) {
            return;
        }
        Gas heatedSodium = MekanismGases.SUPERHEATED_SODIUM.get();
        Gas sodium = MekanismGases.SODIUM.get();

        boolean canInput = false;
        boolean canOutput = false;
        boolean canOutputItem = false;
        float SodiumAmplifier = 1;
        float chanceConsume = 0;
        boolean notConsume = false;
        ItemStack catalyst = entity.itemStackHandler.getStackInSlot(0);
        ReactorNeutronCollectorRecipe recipe = getRecipe(level, catalyst);
        ItemStack output = new ItemStack(ModItems.neutron_nugget.get());
        if (recipe != null) {
            SodiumAmplifier += recipe.getEfficiency() * (float) (catalyst.getCount() / recipe.getCatalyst().getCount());
            chanceConsume = recipe.getConsumptionRate() * (float) (catalyst.getCount() / recipe.getCatalyst().getCount());
            output = recipe.getResultItem();
            if (output.getItem()!=entity.lastOutput){
                entity.lastOutput = output.getItem();
                entity.PROGRESS = 0;
            }
            notConsume = recipe.getConsumptionRate()<0.001f;
        }
        if (good) {
            SodiumAmplifier *= 2f;
            chanceConsume *= 0.75f;
        }
        boolean needProgress = entity.PROGRESS < entity.MAX_PROGRESS_STORAGE;
        boolean needEnergy = entity.ENERGY_STORAGE.getEnergyStored() < entity.ENERGY_STORAGE.getMaxEnergyStored();
        if (needProgress || needEnergy) {
            GasStack drain = GasStack.EMPTY;
            GasStack insert = GasStack.EMPTY;
            for (int a = 0; a < inputHandler.getTanks(); a++) {
                GasStack stack = inputHandler.getChemicalInTank(a);
                if (stack.getType() == heatedSodium) {
                    drain = new GasStack(heatedSodium, (long) Math.min(entity.BASE_SODIUM_PERTICK * SodiumAmplifier, stack.getAmount()));
                    GasStack gasStack = inputHandler.extractChemical(drain, Action.SIMULATE);
                    if (gasStack.getAmount() > 0) {
                        drain = gasStack;
                        canInput = true;
                        break;
                    } else {
                        drain = GasStack.EMPTY;
                    }
                }
            }
            for (int a = 0; a < outputHandler.getTanks(); a++) {
                if (drain.isEmpty()) {
                    break;
                }
                GasStack stack = outputHandler.getChemicalInTank(a);
                if (stack.getType() == sodium || stack.isEmpty()) {
                    insert = new GasStack(sodium, Math.min(drain.getAmount(), outputHandler.getTankCapacity(a) - stack.getAmount()));
                    if (!insert.isEmpty()) {
                        GasStack remainder = outputHandler.insertChemical(insert, Action.SIMULATE);
                        long accepted = insert.getAmount() - remainder.getAmount();
                        if (accepted > 0) {
                            insert = new GasStack(sodium, accepted);
                            canOutput = true;
                            break;
                        }
                    }
                    insert = GasStack.EMPTY;
                }
            }
            if (canInput && canOutput) {
                long amount = Math.min(drain.getAmount(), insert.getAmount());
                drain.setAmount(amount);
                insert.setAmount(amount);
                float fe = Math.min(Integer.MAX_VALUE, (float) amount / (float) entity.BASE_SODIUM_PERTICK);
                inputHandler.extractChemical(drain, Action.EXECUTE);
                outputHandler.insertChemical(insert, Action.EXECUTE);
                if (needEnergy) {
                    entity.ENERGY_STORAGE.receiveEnergy((int) (entity.getEnergyPerTick() * fe), false);
                }
                if (needProgress) {
                    entity.PROGRESS = (int) Math.min(entity.MAX_PROGRESS_STORAGE, (long) entity.PROGRESS + amount);
                    if (EtSHrnd().nextInt(100) == 1) {
                        if (!notConsume && EtSHrnd().nextDouble() <= chanceConsume) {
                            entity.itemStackHandler.extractItem(0, 1, false);
                        }
                    }
                }
                entity.setChanged();
            }
        }
        if (entity.PROGRESS >= entity.MAX_PROGRESS && !output.isEmpty()) {
            int unitCount = Math.max(1, output.getCount());
            int availableUnits = entity.PROGRESS / entity.MAX_PROGRESS;
            int maxBatchUnits = Math.max(1, output.getMaxStackSize() / unitCount);
            int insertedUnits = 0;
            while (availableUnits > 0) {
                int batchUnits = Math.min(availableUnits, maxBatchUnits);
                ItemStack toInsert = output.copy();
                toInsert.setCount(batchUnits * unitCount);
                if (ItemHandlerHelper.insertItemStacked(itemHandler, toInsert, true).isEmpty()) {
                    ItemHandlerHelper.insertItemStacked(itemHandler, toInsert, false);
                    insertedUnits += batchUnits;
                    availableUnits -= batchUnits;
                } else if (batchUnits > 1) {
                    boolean anyInserted = false;
                    for (int u = 0; u < batchUnits; u++) {
                        ItemStack single = output.copy();
                        if (ItemHandlerHelper.insertItemStacked(itemHandler, single, true).isEmpty()) {
                            ItemHandlerHelper.insertItemStacked(itemHandler, single, false);
                            insertedUnits++;
                            availableUnits--;
                            anyInserted = true;
                        } else {
                            break;
                        }
                    }
                    if (!anyInserted) {
                        break;
                    }
                } else {
                    break;
                }
            }
            if (insertedUnits > 0) {
                entity.PROGRESS -= entity.MAX_PROGRESS * insertedUnits;
                entity.setChanged();
            }
        }

    }

    public static ReactorNeutronCollectorRecipe getRecipe(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (level != null) {
            for (ReactorNeutronCollectorRecipe recipe : level.getRecipeManager().getAllRecipesFor(CtiRecipeTypes.REACTOR_NEUTRON_COLLECT.get())) {
                ItemStack catalyst = recipe.getCatalyst();
                if (catalyst.is(stack.getItem()) && stack.getCount() >= catalyst.getCount()) {
                    return recipe;
                }
            }
        }
        for (ReactorNeutronCollectorRecipe recipe : RecipeMap.NeutronRecipeList) {
            ItemStack catalyst = recipe.getCatalyst();
            if (catalyst.is(stack.getItem()) && stack.getCount() >= catalyst.getCount()) {
                return recipe;
            }
        }
        return null;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && this.level != null) {
            CtiPacketHandler.sendToPlayer(new PMachineEnergySync(this.ENERGY_STORAGE.getEnergyStored(), this.getBlockPos(), this.level.dimension()), serverPlayer);
        }
        return new ReactorNeutronCollectorMenu(i, inventory, this, this.DATA);
    }

    @Override
    public ItemStackHandler getItemHandler() {
        return itemStackHandler;
    }
}
