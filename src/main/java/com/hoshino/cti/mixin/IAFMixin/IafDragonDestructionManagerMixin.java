package com.hoshino.cti.mixin.IAFMixin;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafDragonDestructionManager;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.function.Consumer;

@Mixin(value = IafDragonDestructionManager.class,remap = false)
public class IafDragonDestructionManagerMixin {
    @Unique private static final ThreadLocal<Level> cti$level = new ThreadLocal<>();
    @Unique private static final ThreadLocal<EntityDragonBase> cti$dragon = new ThreadLocal<>();
    @Unique private static final ThreadLocal<Boolean> cti$canBreakBlocks = ThreadLocal.withInitial(() -> Boolean.FALSE);
    @Shadow private static void attackBlock(Level level, EntityDragonBase dragon, BlockPos position) {}

    @Inject(method = "destroyAreaBreath",at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/ForgeEventFactory;getMobGriefingEvent(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;)Z",shift = At.Shift.BY,by = 2),locals = LocalCapture.CAPTURE_FAILHARD)
    private static void fetchArgs(Level level, BlockPos center, EntityDragonBase dragon, CallbackInfo ci, int statusDuration, float damageScale, double damageRadius, boolean canBreakBlocks){
        cti$level.set(level);
        cti$dragon.set(dragon);
        cti$canBreakBlocks.set(canBreakBlocks);
    }
    @Inject(method = "destroyAreaBreath",at = @At("RETURN"))
    private static void discardArgs(Level level, BlockPos center, EntityDragonBase dragon, CallbackInfo ci){
        cti$level.remove();
        cti$dragon.remove();
        cti$canBreakBlocks.remove();
    }
    @Unique
    private static void cti$processBreathPos(BlockPos position) {
        Level level = cti$level.get();
        EntityDragonBase dragon = cti$dragon.get();
        if (level != null && dragon != null && level.isLoaded(position)) {
            BlockState state = level.getBlockState(position);
            if (state.hasBlockEntity() && level.getBlockEntity(position) instanceof TileEntityDragonforgeInput forge && ((TamableAnimal) dragon).isTame()) {
                forge.onHitWithFlame();
                return;
            }
            if (Boolean.TRUE.equals(cti$canBreakBlocks.get()) && DragonUtils.canGrief(dragon) && level.getRandom().nextBoolean()) {
                attackBlock(level, dragon, position);
            }
        }
    }
    @ModifyArg(method = "destroyAreaBreath",at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;forEach(Ljava/util/function/Consumer;)V",ordinal = 0))
    private static Consumer<BlockPos> rejectFuelingForge(Consumer<BlockPos> action){
        return IafDragonDestructionManagerMixin::cti$processBreathPos;
    }
    @ModifyArg(method = "destroyAreaBreath",at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;forEach(Ljava/util/function/Consumer;)V",ordinal = 1))
    private static Consumer<BlockPos> rejectFuelingForge2(Consumer<BlockPos> action){
        return IafDragonDestructionManagerMixin::cti$processBreathPos;
    }
}
