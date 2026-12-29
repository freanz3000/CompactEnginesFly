package com.freanz3000.compactenginesfly.client;

import com.freanz3000.compactenginesfly.client.model.BrassTankModel;
import com.freanz3000.compactenginesfly.registry.ModBlocks;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Map;
import net.minecraft.client.renderer.block.BlockModelShaper; //nope
import net.minecraft.client.resources.model.BakedModel; //nope
import net.minecraft.client.resources.model.ModelResourceLocation; //nope
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist; //no neoforge
import net.neoforged.bus.api.SubscribeEvent; //no neoforge
import net.neoforged.fml.common.EventBusSubscriber; //no neoforge
import net.neoforged.neoforge.client.event.ModelEvent; //no neoforge

@EventBusSubscriber(
        modid = "createcompactengines",
        value = {Dist.CLIENT}
)
public class ClientModels {
    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        Identifier blockId = ModBlocks.BRASS_FLUID_TANK.getId();
        UnmodifiableIterator var3 = ((Block)ModBlocks.BRASS_FLUID_TANK.get()).getStateDefinition().getPossibleStates().iterator();

        while(var3.hasNext()) {
            BlockState state = (BlockState)var3.next();
            ModelResourceLocation key = BlockModelShaper.stateToModelLocation(blockId, state);
            BakedModel original = (BakedModel)models.get(key);
            if (original != null && !(original instanceof BrassTankModel)) {
                models.put(key, new BrassTankModel(original));
            }
        }

    }
}
