package com.hoshino.cti.Blocks;

import com.c2h6s.etshtinker.init.etshtinkerParticleType;
import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.ElectrolyserControllerBlockEntity;
import com.hoshino.cti.register.CtiBlockEntityType;
import com.hoshino.cti.recipe.ElectrodeSide;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import slimeknights.mantle.util.BlockEntityHelper;
import slimeknights.tconstruct.smeltery.block.controller.HeatingControllerBlock;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 电解炉控制器方块(阴极/阳极)
 */
public class ElectrolyserControllerBlock extends HeatingControllerBlock {
    private final ElectrodeSide side;

    public ElectrolyserControllerBlock(Properties builder, ElectrodeSide side) {
        super(builder);
        this.side = side;
    }

    @Override
    public List<ItemStack> getDrops(BlockState pState, LootContext.Builder pBuilder) {
        return List.of(new ItemStack(this.asItem()));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new ElectrolyserControllerBlockEntity(pPos, pState, side);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> type) {
        BlockEntityType<ElectrolyserControllerBlockEntity> beType = side.isCathode() ? CtiBlockEntityType.ELECTROLYSER_CATHODE.get() : CtiBlockEntityType.ELECTROLYSER_ANODE.get();
        return HeatingStructureBlockEntity.getTicker(pLevel, type, beType);
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(worldIn, pos, state, placer, stack);
        BlockEntityHelper.get(ElectrolyserControllerBlockEntity.class, worldIn, pos).ifPresent(ElectrolyserControllerBlockEntity::updateStructure);
    }

    @Override
    public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!newState.is(this)) {
            BlockEntityHelper.get(ElectrolyserControllerBlockEntity.class, worldIn, pos).ifPresent(controller -> {
                controller.invalidateStructure();
                // 带有损耗值的槽内电极在破坏控制器时销毁,不参与掉落
                controller.dropInventoryContents();
            });
        }
        super.onRemove(state, worldIn, pos, newState, isMoving);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource rand) {
        if (state.getValue(ACTIVE)) {
            double x = pos.getX() + 0.5D;
            double y = (double) pos.getY() + (rand.nextFloat() * 6F + 2F) / 16F;
            double z = pos.getZ() + 0.5D;
            double frontOffset = 0.52D;
            double sideOffset = rand.nextDouble() * 0.6D - 0.3D;
            spawnFireParticles(world, state, x, y, z, frontOffset, sideOffset, etshtinkerParticleType.electric.get());
        }
    }

    @Override
    @Deprecated
    public BlockState rotate(BlockState state, Rotation rotation) {
        if (state.getValue(IN_STRUCTURE)) {
            return state;
        }
        return super.rotate(state, rotation);
    }

    @Override
    @Deprecated
    public BlockState mirror(BlockState state, Mirror mirror) {
        if (state.getValue(IN_STRUCTURE)) {
            return state;
        }
        return super.mirror(state, mirror);
    }
}
