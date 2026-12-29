package com.hoshino.cti.mixin;

import com.hoshino.cti.register.CtiBlock;
import com.hoshino.cti.util.AluminiumGlassIndex;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunkSection.class)
public abstract class AluminiumGlassSectionMixin implements AluminiumGlassIndex.Access {
    @Unique private boolean cti$glassChecked;
    @Unique private AluminiumGlassIndex cti$glassIndex;

    @Override
    public AluminiumGlassIndex cti$getGlassIndex() {
        if (!cti$glassChecked) {
            LevelChunkSection section = (LevelChunkSection) (Object) this;
            var glass = CtiBlock.aluminium_glass.get();
            AluminiumGlassIndex index = null;
            if (section.maybeHas(state -> state.is(glass))) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                            if (!section.getBlockState(x, y, z).is(glass)) continue;
                            if (index == null) index = new AluminiumGlassIndex();
                            index.set(x, y, z, true);
                        }
                    }
                }
            }
            cti$glassIndex = index;
            cti$glassChecked = true;
        }
        return cti$glassIndex;
    }

    @Inject(method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("HEAD"))
    private void cti$updateGlass(int x, int y, int z, BlockState state, boolean lock,
                                 CallbackInfoReturnable<BlockState> cir) {
        if (!cti$glassChecked) return;
        var glass = CtiBlock.aluminium_glass.get();
        if (state.is(glass)) {
            if (cti$glassIndex == null) cti$glassIndex = new AluminiumGlassIndex();
            cti$glassIndex.set(x, y, z, true);
        } else if (cti$glassIndex != null) {
            cti$glassIndex.set(x, y, z, false);
            if (cti$glassIndex.isEmpty()) cti$glassIndex = null;
        }
    }

    @Inject(method = {"read", "recalcBlockCounts"}, at = @At("HEAD"))
    private void cti$invalidateGlass(CallbackInfo ci) {
        cti$glassChecked = false;
        cti$glassIndex = null;
    }
}
