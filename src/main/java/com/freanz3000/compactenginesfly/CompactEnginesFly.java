package com.freanz3000.compactenginesfly;

import com.freanz3000.compactenginesfly.network.SeatInputPayload;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.freanz3000.compactenginesfly.registry.ModBlocks;
import com.freanz3000.compactenginesfly.registry.ModCapabilities;
import com.freanz3000.compactenginesfly.registry.ModCreativeTabs;
import com.freanz3000.compactenginesfly.registry.ModItems;
import com.freanz3000.compactenginesfly.registry.ModMenus;
import com.freanz3000.compactenginesfly.registry.ModSounds;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus; //no neo
import net.neoforged.fml.ModContainer; //no neo
import net.neoforged.fml.common.Mod; //no neo
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent; //no neo
import org.slf4j.Logger;

@Mod("createcompactengines")
public class CompactEnginesFly {
    public static final String MODID = "createcompactengines";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CompactEnginesFly(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModCapabilities::register);
        modEventBus.addListener((e) -> e.registrar("1").playToServer(SeatInputPayload.TYPE, SeatInputPayload.CODEC, SeatInputPayload::handle));
        LOGGER.info("Create Compact Engines initialized");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> LOGGER.info("Create Compact Engines common setup complete"));
    }
}
