package com.freanz3000.compactenginesfly.client;

import com.freanz3000.compactenginesfly.client.render.BuggySuspensionRenderer;
import com.freanz3000.compactenginesfly.client.render.CompactEngineRenderer;
import com.freanz3000.compactenginesfly.client.screen.EngineScreen;
import com.freanz3000.compactenginesfly.client.screen.SeatBindScreen;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.freanz3000.compactenginesfly.registry.ModBlocks;
import com.freanz3000.compactenginesfly.registry.ModMenus;
import com.zurrtum.create.client.content.fluids.tank.FluidTankRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes; //wrong
import net.minecraft.client.renderer.RenderType; //wrong
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist; //no neoforge
import net.neoforged.bus.api.SubscribeEvent; //no neoforge
import net.neoforged.fml.common.EventBusSubscriber; //no neoforge
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent; //no neoforge
import net.neoforged.neoforge.client.event.EntityRenderersEvent; //no neoforge
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent; //no neoforge

@EventBusSubscriber(
        modid = "createcompactengines",
        value = {Dist.CLIENT}
)
public class ClientSetup {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer((Block)ModBlocks.BRASS_FLUID_TANK.get(), RenderType.cutoutMipped()));
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register((MenuType)ModMenus.ENGINE_MENU.get(), EngineScreen::new);
        event.register((MenuType)ModMenus.SEAT_BIND_MENU.get(), SeatBindScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.COMPACT_ENGINE.get(), CompactEngineRenderer::new);
        event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.BUGGY_SUSPENSION.get(), BuggySuspensionRenderer::new);
        event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.BRASS_FLUID_TANK.get(), FluidTankRenderer::new);
    }
}
