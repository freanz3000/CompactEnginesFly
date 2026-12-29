package com.freanz3000.compactenginesfly.client.render;

import com.freanz3000.compactenginesfly.block.CompactEngineBlock;
import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource; //nope
import net.minecraft.client.renderer.RenderType; //nope
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class CompactEngineRenderer extends KineticBlockEntityRenderer<CompactEngineBlockEntity> {
    public CompactEngineRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    protected void renderSafe(CompactEngineBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        BlockState state = this.getRenderedBlockState(be);
        if (state != null) {
            Direction facing = (Direction)state.getValue(CompactEngineBlock.FACING);
            float angle = getAngleForBe(be, be.getBlockPos(), facing.getAxis());
            PartialModel shaftModel = AllPartialModels.SHAFT_HALF;
            SuperByteBuffer shaft = CachedBuffers.partialFacing(shaftModel, state, facing);
            if (shaft == null) {
                shaft = CachedBuffers.partial(AllPartialModels.SHAFT, state);
            }

            if (shaft != null) {
                kineticRotationTransform(shaft, be, facing.getAxis(), angle, light);
                ms.pushPose();
                VertexConsumer vc = buffer.getBuffer(RenderType.solid());
                shaft.renderInto(ms, vc);
                ms.popPose();
            }

        }
    }

    protected BlockState getRenderedBlockState(CompactEngineBlockEntity be) {
        return be.getBlockState();
    }
}
