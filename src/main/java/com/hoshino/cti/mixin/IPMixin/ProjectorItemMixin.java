package com.hoshino.cti.mixin.IPMixin;

import blusunrize.immersiveengineering.api.tool.IUpgradeableTool;
import com.hoshino.cti.Items.IEMultiblockGenerator;
import com.hoshino.cti.integration.sophisticatedbackpacks.BackpackInventoryHelper;
import flaxbeard.immersivepetroleum.api.event.ProjectorEvent;
import flaxbeard.immersivepetroleum.common.items.IPItemBase;
import flaxbeard.immersivepetroleum.common.items.ProjectorItem;
import flaxbeard.immersivepetroleum.common.util.projector.MultiblockProjection;
import flaxbeard.immersivepetroleum.common.util.projector.Settings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static flaxbeard.immersivepetroleum.common.items.ProjectorItem.getSettings;

@Mixin(ProjectorItem.class)
public abstract class ProjectorItemMixin extends IPItemBase implements IUpgradeableTool {
    @Unique
    private static void cti_new$alignHit(BlockPos.MutableBlockPos hit, Player playerIn, Vec3i size, Rotation rotation, boolean mirror) {
        int x = (rotation.ordinal() % 2 == 0 ? size.getX() : size.getZ()) / 2;
        int z = (rotation.ordinal() % 2 == 0 ? size.getZ() : size.getX()) / 2;
        Direction facing = playerIn.getDirection();
        boolean xEven = size.getX() % 2 == 0;
        boolean zEven = size.getZ() % 2 == 0;
        switch (facing) {
            case NORTH -> hit.setWithOffset(hit, 0, 0, -z + (zEven ? 1 : 0));
            case SOUTH -> hit.setWithOffset(hit, 0, 0, z);
            case EAST -> hit.setWithOffset(hit, x, 0, 0);
            case WEST -> hit.setWithOffset(hit, -x + (xEven ? 1 : 0), 0, 0);
        }
    }


    @Unique
    private static boolean cti_new$isObstructing(BlockState current, net.minecraft.world.level.block.Block target) {
        if (current.is(target)) {
            return false;
        }
        if (current.isAir() || current.getMaterial().isReplaceable()) {
            return false;
        }
        return current.getFluidState().isEmpty();
    }


    @Unique
    private static List<IItemHandler> cti_new$collectItemSources(Player player) {
        List<IItemHandler> sources = new ArrayList<>();
        sources.add(new InvWrapper(player.getInventory()));
        if (ModList.get().isLoaded("sophisticatedbackpacks")) {
            BackpackInventoryHelper.collectAccessibleInventories(player, sources);
        }
        return sources;
    }

    @Unique
    private static int cti_new$countItem(List<IItemHandler> sources, Item item) {
        int count = 0;
        for (IItemHandler handler : sources) {
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack stack = handler.getStackInSlot(i);
                if (!stack.isEmpty() && stack.is(item)) {
                    count += stack.getCount();
                }
            }
        }
        return count;
    }

    @Unique
    private static void cti_new$extractItem(List<IItemHandler> sources, Item item, int amount) {
        for (IItemHandler handler : sources) {
            for (int i = 0; i < handler.getSlots() && amount > 0; i++) {
                ItemStack stack = handler.getStackInSlot(i);
                if (!stack.isEmpty() && stack.is(item)) {
                    ItemStack extracted = handler.extractItem(i, amount, false);
                    amount -= extracted.getCount();
                }
            }
            if (amount <= 0) {
                break;
            }
        }
    }

    @Inject(method = "m_6225_", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;m_6144_()Z"), cancellable = true, remap = false)
    private void onUse(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Level world = context.getLevel();
        Player playerIn = context.getPlayer();
        InteractionHand hand = context.getHand();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getClickedFace();

        if (playerIn == null || playerIn.isCreative()) return;
        if (!(playerIn.isCrouching())) return;

        ItemStack stack = playerIn.getItemInHand(hand);
        Settings settings = getSettings(stack);

        if (settings.getMode() == Settings.Mode.PROJECTION && settings.getPos() == null && settings.getMultiblock() != null) {
            var targetMultiblock = settings.getMultiblock();
            BlockPos.MutableBlockPos hit = pos.mutable();
            BlockState state = world.getBlockState(pos);
            if (!state.getMaterial().isReplaceable() && facing == Direction.UP) {
                hit.setWithOffset(hit, 0, 1, 0);
            }

            Vec3i size = targetMultiblock.getSize(world);
            cti_new$alignHit(hit, playerIn, size, settings.getRotation(), settings.isMirrored());

            if (!world.isClientSide) {
                List<IItemHandler> itemSources = cti_new$collectItemSources(playerIn);

                IItemHandler generatorHandler = null;
                int generatorSlot = -1;
                for (IItemHandler handler : itemSources) {
                    for (int i = 0; i < handler.getSlots(); i++) {
                        ItemStack invStack = handler.getStackInSlot(i);
                        if (invStack.getItem() instanceof IEMultiblockGenerator generator
                                && generator.getMultiblock() != null
                                && generator.getMultiblock().getUniqueName().equals(targetMultiblock.getUniqueName())) {
                            generatorHandler = handler;
                            generatorSlot = i;
                            break;
                        }
                    }
                    if (generatorHandler != null) {
                        break;
                    }
                }
                boolean usedGenerator = generatorHandler != null;

                if (targetMultiblock.getUniqueName().getPath().contains("excavator_demo") ||
                        targetMultiblock.getUniqueName().getPath().contains("bucket_wheel")) {
                    hit.setWithOffset(hit, 0, -2, 0);
                }

                MultiblockProjection projection = new MultiblockProjection(world, targetMultiblock);
                projection.setFlip(settings.isMirrored());
                projection.setRotation(settings.getRotation());

                Map<Item, Integer> requiredItems = usedGenerator ? null : new HashMap<>();
                BlockPos[] blockerPos = new BlockPos[]{
                        null
                };
                BlockState[] blockerState = new BlockState[]{null};
                projection.processAll((layer, info) -> {
                    BlockPos realPos = info.tPos.offset(hit);
                    BlockState requiredState = info.getModifiedState(world, realPos);
                    if (requiredState.getBlock().asItem() == Items.AIR) {
                        return false;
                    }
                    if (blockerPos[0] == null) {
                        BlockState currentState = world.getBlockState(realPos);
                        if (cti_new$isObstructing(currentState, requiredState.getBlock())) {
                            blockerPos[0] = realPos.immutable();
                            blockerState[0] = currentState;
                        }
                    }
                    if (requiredItems != null) {
                        requiredItems.merge(requiredState.getBlock().asItem(), 1, Integer::sum);
                    }
                    return false;
                });

                if (blockerPos[0] != null) {
                    playerIn.sendSystemMessage(Component.literal("有方块阻挡，无法放置多方块: ")
                            .append(blockerState[0].getBlock().getName())
                            .append(" @ " + blockerPos[0].getX() + ", " + blockerPos[0].getY() + ", " + blockerPos[0].getZ()));
                    cir.setReturnValue(InteractionResult.FAIL);
                    return;
                }

                if (requiredItems != null) {
                    boolean needMaterials = false;
                    for (Map.Entry<Item, Integer> entry : requiredItems.entrySet()) {
                        int countInInv = cti_new$countItem(itemSources, entry.getKey());
                        if (countInInv < entry.getValue()) {
                            playerIn.sendSystemMessage(Component.literal("缺少材料: ").append(entry.getKey().getDescription()).append(" x" + (entry.getValue() - countInInv)));
                            needMaterials = true;
                        }
                    }

                    if (needMaterials) {
                        cir.setReturnValue(InteractionResult.FAIL);
                        return;
                    }
                }

                MultiblockProjection finalProjection = new MultiblockProjection(world, targetMultiblock);
                finalProjection.setFlip(settings.isMirrored());
                finalProjection.setRotation(settings.getRotation());

                boolean[] placedAny = new boolean[]{false};
                finalProjection.processAll((layer, info) -> {
                    BlockPos realPos = info.tPos.offset(hit);
                    BlockState tstate0 = info.getModifiedState(world, realPos);
                    ProjectorEvent.PlaceBlock event = new ProjectorEvent.PlaceBlock(info.multiblock, info.templateWorld, info.tBlockInfo.pos, world, realPos, tstate0, settings.getRotation());

                    if (!MinecraftForge.EVENT_BUS.post(event)) {
                        BlockState tstate1 = event.getState();
                        if (world.setBlockAndUpdate(realPos, tstate1)) {
                            placedAny[0] = true;
                            ProjectorEvent.PlaceBlockPost postEvent = new ProjectorEvent.PlaceBlockPost(info.multiblock, info.templateWorld, event.getTemplatePos(), world, realPos, tstate1, settings.getRotation());
                            MinecraftForge.EVENT_BUS.post(postEvent);
                        }
                    }
                    return false;
                });

                if (placedAny[0]) {
                    if (usedGenerator) {
                        generatorHandler.extractItem(generatorSlot, 1, false);
                    } else {
                        for (Map.Entry<Item, Integer> entry : requiredItems.entrySet()) {
                            cti_new$extractItem(itemSources, entry.getKey(), entry.getValue());
                        }
                    }
                }
            }
            cir.setReturnValue(InteractionResult.sidedSuccess(world.isClientSide));
        }
    }
}
