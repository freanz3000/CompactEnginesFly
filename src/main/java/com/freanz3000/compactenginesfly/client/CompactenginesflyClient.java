package com.freanz3000.compactenginesfly.client;

import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.freanz3000.compactenginesfly.client.render.BuggySuspensionRenderer;
import com.freanz3000.compactenginesfly.client.render.CompactEngineRenderer;
import com.freanz3000.compactenginesfly.client.screen.EngineScreen;
import com.freanz3000.compactenginesfly.client.screen.SeatBindScreen;
import com.freanz3000.compactenginesfly.client.sound.EngineSoundManager;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.freanz3000.compactenginesfly.registry.ModMenus;
import com.zurrtum.create.client.content.fluids.tank.FluidTankRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.gui.screens.MenuScreens;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class CompactenginesflyClient implements ClientModInitializer {
    private static final Set<CompactEngineBlockEntity> ENGINES = ConcurrentHashMap.newKeySet();

    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(ModBlockEntities.COMPACT_ENGINE.get(), CompactEngineRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.BUGGY_SUSPENSION.get(), BuggySuspensionRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.BRASS_FLUID_TANK.get(), FluidTankRenderer::new);
        MenuScreens.register(ModMenus.ENGINE_MENU.get(), EngineScreen::new);
        MenuScreens.register(ModMenus.SEAT_BIND_MENU.get(), SeatBindScreen::new);
        ClientSeatInput.register();

        ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> {
            if (blockEntity instanceof CompactEngineBlockEntity engine) {
                ENGINES.add(engine);
            }
        });
        ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((blockEntity, level) -> {
            if (blockEntity instanceof CompactEngineBlockEntity engine) {
                ENGINES.remove(engine);
                EngineSoundManager.stopEngine(engine.getBlockPos());
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ENGINES.clear();
            EngineSoundManager.stopAll();
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null) {
                ENGINES.clear();
                EngineSoundManager.stopAll();
                return;
            }
            for (CompactEngineBlockEntity engine : ENGINES) {
                if (engine.getLevel() == client.level && !engine.isRemoved()) {
                    EngineSoundManager.tickEngine(engine);
                }
            }
            EngineSoundManager.cleanupRemoved();
        });
    }
}
