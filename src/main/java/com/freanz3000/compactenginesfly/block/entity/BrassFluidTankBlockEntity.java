package com.freanz3000.compactenginesfly.block.entity;

import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.foundation.fluid.SmartFluidTank; //wrong
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction; // no neoforge lol

public class BrassFluidTankBlockEntity extends FluidTankBlockEntity {
    public static final int CAPACITY_PER_BLOCK = 12000;

    public BrassFluidTankBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModBlockEntities.BRASS_FLUID_TANK.get(), pos, state);
    }

    protected SmartFluidTank createInventory() {
        return new SmartFluidTank(12000, (x$0) -> this.onFluidStackChanged(x$0));
    }

    public void applyFluidTankSize(int blocks) {
        this.tankInventory.setCapacity(blocks * 12000);
        int overflow = this.tankInventory.getFluidAmount() - this.tankInventory.getCapacity();
        if (overflow > 0) {
            this.tankInventory.drain(overflow, FluidAction.EXECUTE);
        }

        this.forceFluidLevelUpdate = true;
    }

    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (this.isController()) {
            int capacity = this.getTotalTankSize() * 12000;
            if (this.tankInventory.getCapacity() != capacity) {
                this.tankInventory.setCapacity(capacity);
            }
        }

    }
}