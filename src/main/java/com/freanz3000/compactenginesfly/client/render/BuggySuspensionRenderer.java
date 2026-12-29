package com.freanz3000.compactenginesfly.client.render;

import com.freanz3000.compactenginesfly.block.entity.BuggySuspensionBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource; //multi-non-existent
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.AABB;

public class BuggySuspensionRenderer implements BlockEntityRenderer<BuggySuspensionBlockEntity> {
    public BuggySuspensionRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    public void render(BuggySuspensionBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        ItemStack wheel = be.getWheel();
        if (!wheel.isEmpty() && be.getLevel() != null) {
            Direction facing = (Direction)be.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
            float modelYaw = (facing.toYRot() + 180.0F) % 360.0F;
            float hubY;
            if (be.isSablePresent()) {
                double ext = be.getLerpedExtension(partialTick);
                hubY = (float)Math.max(-0.3, Math.min(0.3, -(0.65 - ext) * 0.55));
            } else {
                float clearance = be.getClearance();
                float travel = (clearance - 0.5F) * 0.5F;
                float sag = (1.0F - be.getStiffness()) * 0.06F;
                hubY = -travel - sag;
            }

            pose.pushPose();
            pose.translate((double)0.5F, (double)0.5F, (double)0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(-modelYaw));
            pose.translate((double)0.0F, (double)hubY, (double)-1.40625F);
            float steerDeg = (float)Math.toDegrees(be.getLerpedYaw(partialTick));
            pose.mulPose(Axis.YP.rotationDegrees(steerDeg));
            if (be.isWheelFlipped()) {
                pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            }

            float camber = -3.5F - be.getClearance() * 2.5F;
            pose.mulPose(Axis.ZP.rotationDegrees(camber));
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            float time = (float)be.getLevel().getGameTime() + partialTick;
            float angle = be.advanceWheelAngle(time);
            pose.mulPose(Axis.YP.rotationDegrees(angle));
            pose.scale(1.12F, 1.12F, 1.12F);
            Minecraft.getInstance().getItemRenderer().renderStatic(wheel, ItemDisplayContext.NONE, light, overlay, pose, buffer, be.getLevel(), 0);
            pose.popPose();
        }
    }

    public AABB getRenderBoundingBox(BuggySuspensionBlockEntity be) {
        return (new AABB(be.getBlockPos())).inflate(2.8, 2.2, 2.8);
    }
}
