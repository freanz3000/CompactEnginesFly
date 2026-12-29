package com.freanz3000.compactenginesfly;

import com.freanz3000.compactenginesfly.registry.*;
import com.freanz3000.compactenginesfly.network.SeatInputPayload;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CompactEnginesFly implements ModInitializer {
    public static final String MODID = "createcompactengines";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    @Override
    public void onInitialize() {
        // Referencing the registry classes runs their static registration code in dependency order.
        ModBlocks.V4_ENGINE.get();
        ModItems.V4_ENGINE.get();
        ModBlockEntities.COMPACT_ENGINE.get();
        ModMenus.ENGINE_MENU.get();
        ModCreativeTabs.MAIN_TAB.get();
        ModSounds.ENGINE_LOOP.get();
        ModCapabilities.register();
        SeatInputPayload.register();
        LOGGER.info("Create Compact Engines (Fabric) initialized");
    }
}
