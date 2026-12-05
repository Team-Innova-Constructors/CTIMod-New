package com.hoshino.cti.mixin.TconMixin;

import mekanism.api.inventory.IMekanismInventory;
import mekanism.common.capabilities.proxy.ProxyItemHandler;
import mekanism.common.tile.base.TileEntityUpdateable;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.tables.menu.TabbedContainerMenu;

/**
 * 防止匠魂带侧栏的工作台（部件制作台、改良工作台、合成站等）把相邻 Mekanism 方块实体挂载为侧边箱子。
 * <p>
 * TabbedContainerMenu#addChestSideInventory 优先以 direction == null 查询相邻方块的 ITEM_HANDLER，
 * Mekanism 会返回 readOnly == true 的 ProxyItemHandler（实现了 IItemHandlerModifiable）：
 * 其 isItemValid 会委托内部容器返回 true，但 setStackInSlot 在 readOnly 时静默丢弃写入，
 * 导致 Shift 快捷转移时源槽位被清空而目标未写入，物品被吞。
 */
@Mixin(value = TabbedContainerMenu.class, remap = false)
public abstract class TabbedContainerMenuMixin {

    @Inject(
            method = "isUsable(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/player/Player;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private static void cti$excludeMekanismTiles(BlockEntity tileEntity, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (tileEntity instanceof TileEntityUpdateable || tileEntity instanceof IMekanismInventory) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "hasItemHandler(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/core/Direction;)Z",
            at = @At("RETURN"),
            cancellable = true,
            require = 1
    )
    private static void cti$rejectMekanismProxyItemHandler(BlockEntity tileEntity, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            var cap = tileEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, direction).resolve();
            if (cap.isPresent() && cap.get() instanceof ProxyItemHandler) {
                cir.setReturnValue(false);
            }
        }
    }
}
