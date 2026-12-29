package com.freanz3000.compactenginesfly.registry;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.CachedFluidInventoryBehaviour;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;

public final class ModCapabilities {
    private ModCapabilities() {}

    public static void register() {
        var engineType = ModBlockEntities.COMPACT_ENGINE.get();
        BlockEntityBehaviour.add(engineType,
            be -> new CachedFluidInventoryBehaviour<>(be, engine -> engine.getTank()));
        FluidStorage.SIDED.registerForBlockEntity(CachedFluidInventoryBehaviour::get, engineType);

        var tankType = ModBlockEntities.BRASS_FLUID_TANK.get();
        BlockEntityBehaviour.add(tankType, be -> new CachedFluidInventoryBehaviour<>(be, entity -> {
            FluidTankBlockEntity controller = entity.getControllerBE();
            return controller == null ? null : controller.getTankInventory();
        }));
        FluidStorage.SIDED.registerForBlockEntity(CachedFluidInventoryBehaviour::get, tankType);
    }
}
