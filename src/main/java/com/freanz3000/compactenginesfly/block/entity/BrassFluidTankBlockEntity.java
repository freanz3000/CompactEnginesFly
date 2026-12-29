package com.freanz3000.compactenginesfly.block.entity;

import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.foundation.fluid.FluidTank;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;

public class BrassFluidTankBlockEntity extends FluidTankBlockEntity {
    public static final int CAPACITY_PER_BLOCK = 12000;

    public BrassFluidTankBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType<?>) ModBlockEntities.BRASS_FLUID_TANK.get(), pos, state);
    }

    @Override
    protected FluidTank createInventory() {
        return new FluidTankInventory(CAPACITY_PER_BLOCK);
    }

    @Override
    public void applyFluidTankSize(int blocks) {
        tankInventory.setCapacity(blocks * CAPACITY_PER_BLOCK);
        int overflow = tankInventory.getFluid().getAmount() - tankInventory.getMaxAmountPerStack();
        if (overflow > 0) {
            tankInventory.extractAny(overflow);
        }
        forceFluidLevelUpdate = true;
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        if (isController()) {
            int capacity = getTotalTankSize() * CAPACITY_PER_BLOCK;
            if (tankInventory.getMaxAmountPerStack() != capacity) {
                tankInventory.setCapacity(capacity);
            }
        }
    }
}
