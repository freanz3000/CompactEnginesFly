package com.freanz3000.compactenginesfly.client.render;

import com.freanz3000.compactenginesfly.block.entity.BuggySuspensionBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class BuggySuspensionRenderer implements BlockEntityRenderer<BuggySuspensionBlockEntity, BuggySuspensionRenderer.RenderState> {
    private final ItemModelResolver itemModelResolver;

    public BuggySuspensionRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RenderState createRenderState() {
        return new RenderState();
    }

    @Override
    public void extractRenderState(
        BuggySuspensionBlockEntity be,
        RenderState state,
        float partialTick,
        Vec3 cameraPosition,
        @Nullable CrumblingOverlay crumblingOverlay
    ) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
        ItemStack wheel = be.getWheel();
        if (level == null || wheel.isEmpty()) {
            return;
        }

        ItemStackRenderState item = new ItemStackRenderState();
        item.displayContext = ItemDisplayContext.NONE;
        itemModelResolver.appendItemLayers(item, wheel, ItemDisplayContext.NONE, level, null, 0);
        state.item = item;

        Direction facing = state.blockState.getValue(HorizontalDirectionalBlock.FACING);
        state.modelYaw = (facing.toYRot() + 180.0F) % 360.0F;
        if (be.isSablePresent()) {
            double extension = be.getLerpedExtension(partialTick);
            state.hubY = (float) Math.max(-0.3, Math.min(0.3, -(0.65 - extension) * 0.55));
        } else {
            float travel = (be.getClearance() - 0.5F) * 0.5F;
            float sag = (1.0F - be.getStiffness()) * 0.06F;
            state.hubY = -travel - sag;
        }
        state.steerRadians = (float) be.getLerpedYaw(partialTick);
        state.flipped = be.isWheelFlipped();
        state.camberRadians = Mth.DEG_TO_RAD * (-3.5F - be.getClearance() * 2.5F);
        state.wheelRadians = Mth.DEG_TO_RAD * be.advanceWheelAngle((float) level.getGameTime() + partialTick);
    }

    @Override
    public void submit(RenderState state, PoseStack pose, SubmitNodeCollector queue, CameraRenderState cameraState) {
        if (state.item == null) {
            return;
        }

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.rotate(Axis.YP, Mth.DEG_TO_RAD * -state.modelYaw);
        pose.translate(0.0, state.hubY, -1.40625);
        pose.rotate(Axis.YP, state.steerRadians);
        if (state.flipped) {
            pose.rotate(Axis.YP, (float) Math.PI);
        }
        pose.rotate(Axis.ZP, state.camberRadians);
        pose.rotate(Axis.XP, (float) (Math.PI / 2.0));
        pose.rotate(Axis.YP, state.wheelRadians);
        pose.scale(1.12F, 1.12F, 1.12F);
        state.item.submit(pose, queue, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    public static class RenderState extends BlockEntityRenderState {
        @Nullable public ItemStackRenderState item;
        public float modelYaw;
        public float hubY;
        public float steerRadians;
        public float camberRadians;
        public float wheelRadians;
        public boolean flipped;
    }
}
