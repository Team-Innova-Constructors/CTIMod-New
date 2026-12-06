package com.hoshino.cti.Blocks.BlockEntity.tinker.caster;

import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageHelper;
import com.hoshino.cti.register.CtiBlock;
import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryComponentBlockEntity;

import javax.annotation.Nullable;
import java.util.EnumSet;

/**
 * 硅碳物品端口
 * 可以放置在铸造炉的面、棱和角,接收铸造炉的冷却产物,内部有64格物品存储空间;
 * 可以接入AE2的ME网络,接入后持续尝试将存储空间中的物品存入ME网络(参考 appeng.blockentity.misc.InterfaceBlockEntity)
 */
public class SilicatedItemOutputBlockEntity extends SmelteryComponentBlockEntity implements IInWorldGridNodeHost, IGridTickable, IActionHost {
    public static final int SLOTS = 64;
    private static final String TAG_ITEMS = "items";
    private static final String TAG_NODE = "ae_node";

    /** 存储空间,变化时唤醒AE节点 */
    private final ItemStackHandler storage = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChangedFast();
            wakeUp();
        }
    };
    /** 对外暴露的物品能力:只允许取出,不允许外部存入 */
    private final LazyOptional<IItemHandler> itemCapability = LazyOptional.of(() -> new ExtractOnlyHandler(storage));

    /** AE网络节点 */
    private final IManagedGridNode mainNode = GridHelper.createManagedNode(this, NodeListener.INSTANCE)
            .setFlags(GridFlags.REQUIRE_CHANNEL)
            .setIdlePowerUsage(1.0)
            .setInWorldNode(true)
            .setExposedOnSides(EnumSet.allOf(Direction.class))
            .setTagName(TAG_NODE)
            .setVisualRepresentation(CtiBlock.SILICATED_ITEM_OUTPUT.get())
            .addService(IGridTickable.class, this);
    private final IActionSource actionSource = IActionSource.ofMachine(this);

    public SilicatedItemOutputBlockEntity(BlockPos pos, BlockState state) {
        this(CtiBlockEntityType.SILICATED_ITEM_OUTPUT.get(), pos, state);
    }

    protected SilicatedItemOutputBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 内部存储空间(铸造炉控制器通过它输出产物) */
    public IItemHandler getStorage() {
        return storage;
    }

    /**
     * 向存储空间插入物品
     * @param stack     物品
     * @param simulate  是否模拟
     * @return  未能插入的部分
     */
    public ItemStack insert(ItemStack stack, boolean simulate) {
        return ItemHandlerHelper.insertItemStacked(storage, stack, simulate);
    }

    /** 掉落存储空间内的所有物品 */
    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        for (int i = 0; i < storage.getSlots(); i++) {
            ItemStack stack = storage.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
                storage.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    private boolean hasItems() {
        for (int i = 0; i < storage.getSlots(); i++) {
            if (!storage.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** 存储空间变化时唤醒AE节点,尽快开始输出 */
    private void wakeUp() {
        mainNode.ifPresent((grid, node) -> {
            grid.getTickManager().wakeDevice(node);
            grid.getTickManager().alertDevice(node);
        });
    }

    /* AE网络 */

    /** 设置AE节点的所有者(用于安全终端权限) */
    public void setOwner(Player player) {
        mainNode.setOwningPlayer(player);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            GridHelper.onFirstTick(this, be -> be.mainNode.create(be.level, be.worldPosition));
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        mainNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        mainNode.destroy();
    }

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        return mainNode.getNode();
    }

    @Nullable
    @Override
    public IGridNode getActionableNode() {
        return mainNode.getNode();
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(5, 40, !hasItems(), true);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (!mainNode.isActive()) {
            return TickRateModulation.SLEEP;
        }
        boolean moved = pushToNetwork();
        if (!hasItems()) {
            return TickRateModulation.SLEEP;
        }
        // ME网络已满时降低频率,但持续尝试
        return moved ? TickRateModulation.URGENT : TickRateModulation.SLOWER;
    }

    /**
     * 将存储空间中的物品存入ME网络
     * @return  是否存入了任何物品
     */
    private boolean pushToNetwork() {
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return false;
        }
        MEStorage inventory = grid.getStorageService().getInventory();
        IEnergyService energy = grid.getEnergyService();
        boolean moved = false;
        for (int i = 0; i < storage.getSlots(); i++) {
            ItemStack stack = storage.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            AEItemKey key = AEItemKey.of(stack);
            if (key == null) {
                continue;
            }
            long inserted = StorageHelper.poweredInsert(energy, inventory, key, stack.getCount(), actionSource);
            if (inserted > 0) {
                storage.extractItem(i, (int) Math.min(Integer.MAX_VALUE, inserted), false);
                moved = true;
            }
        }
        return moved;
    }

    /** 节点状态变化(上电、获得频道等)时唤醒 */
    private void onNodeStateChanged() {
        if (hasItems()) {
            wakeUp();
        }
    }

    /* 能力 */

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return itemCapability.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
    }

    /* NBT */

    @Override
    public void saveAdditional(CompoundTag tags) {
        super.saveAdditional(tags);
        tags.put(TAG_ITEMS, storage.serializeNBT());
        mainNode.saveToNBT(tags);
    }

    @Override
    public void load(CompoundTag tags) {
        super.load(tags);
        if (tags.contains(TAG_ITEMS)) {
            storage.deserializeNBT(tags.getCompound(TAG_ITEMS));
        }
        mainNode.loadFromNBT(tags);
    }

    /** AE节点监听器 */
    private static class NodeListener implements IGridNodeListener<SilicatedItemOutputBlockEntity> {
        private static final NodeListener INSTANCE = new NodeListener();

        @Override
        public void onSecurityBreak(SilicatedItemOutputBlockEntity owner, IGridNode node) {
            if (owner.level != null) {
                owner.level.destroyBlock(owner.worldPosition, true);
            }
        }

        @Override
        public void onSaveChanges(SilicatedItemOutputBlockEntity owner, IGridNode node) {
            owner.setChangedFast();
        }

        @Override
        public void onStateChanged(SilicatedItemOutputBlockEntity owner, IGridNode node, State state) {
            owner.onNodeStateChanged();
        }
    }

    /** 只允许取出的物品能力包装 */
    private record ExtractOnlyHandler(IItemHandler parent) implements IItemHandler {
        @Override
        public int getSlots() {
            return parent.getSlots();
        }

        @NotNull
        @Override
        public ItemStack getStackInSlot(int slot) {
            return parent.getStackInSlot(slot);
        }

        @NotNull
        @Override
        public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return stack;
        }

        @NotNull
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return parent.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return parent.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return false;
        }
    }
}
