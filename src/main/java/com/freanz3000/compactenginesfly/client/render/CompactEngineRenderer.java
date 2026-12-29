package com.freanz3000.compactenginesfly.client.render;

import com.freanz3000.compactenginesfly.block.CompactEngineBlock;
import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;

import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class CompactEngineRenderer extends KineticBlockEntityRenderer<CompactEngineBlockEntity, KineticBlockEntityRenderer.KineticRenderState> {
    public CompactEngineRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public KineticBlockEntityRenderer.KineticRenderState createRenderState() {
        return new KineticBlockEntityRenderer.KineticRenderState();
    }

    @Override
    public void extractRenderState(
        CompactEngineBlockEntity be,
        KineticBlockEntityRenderer.KineticRenderState state,
        float partialTicks,
        Vec3 cameraPosition,
        @Nullable CrumblingOverlay crumblingOverlay
    ) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
        Direction facing = be.getBlockState().getValue(CompactEngineBlock.FACING);
        float angle = KineticBlockEntityRenderer.getDegreesWithoutBeOffset(facing.getAxis(), be, state, level);
        PartialModel shaftModel = AllPartialModels.SHAFT_HALF;
        SuperByteBuffer shaft = CachedBuffers.partialFacing(shaftModel, be.getBlockState(), facing);
        if (shaft == null) {
            shaft = CachedBuffers.partial(AllPartialModels.SHAFT, be.getBlockState());
        }
        state.model = shaft.cardinalLighting(SmartBlockEntityRenderer.getCardinalLighting(level)).light(state.lightCoords)
            .color(KineticBlockEntityRenderer.getTintColor(be))
            .extractRenderState();
        state.axis = facing.getAxis();
        state.angle = angle;
    }
}
