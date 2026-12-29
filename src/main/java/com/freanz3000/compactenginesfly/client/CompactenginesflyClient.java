package com.freanz3000.compactenginesfly.client;

import com.freanz3000.compactenginesfly.client.render.BuggySuspensionRenderer;
import com.freanz3000.compactenginesfly.client.render.CompactEngineRenderer;
import com.freanz3000.compactenginesfly.client.screen.EngineScreen;
import com.freanz3000.compactenginesfly.client.screen.SeatBindScreen;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.freanz3000.compactenginesfly.registry.ModMenus;
import com.zurrtum.create.client.content.fluids.tank.FluidTankRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.gui.screens.MenuScreens;

public final class CompactenginesflyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(ModBlockEntities.COMPACT_ENGINE.get(), CompactEngineRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.BUGGY_SUSPENSION.get(), BuggySuspensionRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.BRASS_FLUID_TANK.get(), FluidTankRenderer::new);
        MenuScreens.register(ModMenus.ENGINE_MENU.get(), EngineScreen::new);
        MenuScreens.register(ModMenus.SEAT_BIND_MENU.get(), SeatBindScreen::new);
        ClientSeatInput.register();
    }
}
