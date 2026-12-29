package com.freanz3000.compactenginesfly.client.render;

import com.freanz3000.compactenginesfly.block.CompactEngineBlock;
import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.content.kinetics.base.SingleKineticRenderState;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class CompactEngineRenderer extends KineticBlockEntityRenderer<CompactEngineBlockEntity, SingleKineticRenderState> {
    public CompactEngineRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public SingleKineticRenderState createRenderState() {
        return new SingleKineticRenderState();
    }

    @Override
    public void extractRenderState(
        CompactEngineBlockEntity be,
        SingleKineticRenderState state,
        float partialTicks,
        Vec3 cameraPosition,
        @Nullable CrumblingOverlay crumblingOverlay
    ) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
        Direction facing = state.blockState.getValue(CompactEngineBlock.FACING);
        float angle = KineticBlockEntityRenderer.getDegreesWithoutBeOffset(facing.getAxis(), be, state, level);
        PartialModel shaftModel = AllPartialModels.SHAFT_HALF;
        SuperByteBuffer shaft = CachedBuffers.partialFacing(shaftModel, state.blockState, facing);
        if (shaft == null) {
            shaft = CachedBuffers.partial(AllPartialModels.SHAFT, state.blockState);
        }
        state.model = shaft.cardinalLighting(SmartBlockEntityRenderer.getCardinalLighting(level)).light(state.lightCoords)
            .color(KineticBlockEntityRenderer.getTintColor(be))
            .extractRenderState();
        state.axis = facing.getAxis();
        state.angle = angle;
    }
}
