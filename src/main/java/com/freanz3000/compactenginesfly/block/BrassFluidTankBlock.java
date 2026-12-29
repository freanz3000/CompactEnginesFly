package com.freanz3000.compactenginesfly.block;

import com.freanz3000.compactenginesfly.block.entity.BrassFluidTankBlockEntity;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.zurrtum.create.content.fluids.tank.FluidTankBlock;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BrassFluidTankBlock extends FluidTankBlock {
    public BrassFluidTankBlock(BlockBehaviour.Properties properties) {
        super(properties, false);
    }

    public BlockEntityType<? extends FluidTankBlockEntity> getBlockEntityType() {
        return (BlockEntityType)ModBlockEntities.BRASS_FLUID_TANK.get(); // .get fucked
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BrassFluidTankBlockEntity(pos, state);
    }
}
