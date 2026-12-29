package com.freanz3000.compactenginesfly.registry;

import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent; //no neo
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler; //no neo

public class ModCapabilities {
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(FluidHandler.BLOCK, (BlockEntityType)ModBlockEntities.COMPACT_ENGINE.get(), (be, side) -> be.getFluidHandler(side));
        event.registerBlockEntity(FluidHandler.BLOCK, (BlockEntityType)ModBlockEntities.BRASS_FLUID_TANK.get(), (be, side) -> {
            FluidTankBlockEntity controller = be.getControllerBE();
            return controller == null ? null : controller.getTankInventory();
        });
    }
}
