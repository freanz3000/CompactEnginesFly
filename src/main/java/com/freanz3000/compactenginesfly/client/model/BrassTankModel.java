package com.freanz3000.compactenginesfly.client.model;

import com.zurrtum.create.api.connectivity.ConnectivityHandler;
import com.zurrtum.create.client.foundation.block.connected.CTModel; // no CTModel
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.renderer.RenderType; //wrong
import net.minecraft.client.renderer.block.model.BakedQuad; //wrong
import net.minecraft.client.resources.model.BakedModel; //wrong
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter; //wrong
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData; //no neoforge
import net.neoforged.neoforge.client.model.data.ModelProperty; //no neoforge

public class BrassTankModel extends CTModel {
    protected static final ModelProperty<CullData> CULL_PROPERTY = new ModelProperty();

    public BrassTankModel(BakedModel originalModel) {
        super(originalModel, new BrassTankCTBehaviour());
    }

    protected ModelData.Builder gatherModelData(ModelData.Builder builder, BlockAndTintGetter world, BlockPos pos, BlockState state, ModelData blockEntityData) {
        super.gatherModelData(builder, world, pos, state, blockEntityData);
        CullData cullData = new CullData();

        for(Direction d : Plane.HORIZONTAL) {
            cullData.setCulled(d, ConnectivityHandler.isConnected(world, pos, pos.relative(d)));
        }

        return builder.with(CULL_PROPERTY, cullData);
    }

    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData extraData, RenderType renderType) {
        if (side != null) {
            return Collections.emptyList();
        } else {
            List<BakedQuad> quads = new ArrayList();

            for(Direction d : Direction.values()) {
                if (!extraData.has(CULL_PROPERTY) || !((CullData)extraData.get(CULL_PROPERTY)).isCulled(d)) {
                    quads.addAll(super.getQuads(state, d, rand, extraData, renderType));
                }
            }

            quads.addAll(super.getQuads(state, (Direction)null, rand, extraData, renderType));
            return quads;
        }
    }

    private static class CullData {
        private final boolean[] culledFaces = new boolean[6];

        void setCulled(Direction face, boolean culled) {
            this.culledFaces[face.get3DDataValue()] = culled;
        }

        boolean isCulled(Direction face) {
            return this.culledFaces[face.get3DDataValue()];
        }
    }
}
