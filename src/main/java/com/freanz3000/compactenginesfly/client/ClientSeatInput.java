package com.freanz3000.compactenginesfly.client;

import com.freanz3000.compactenginesfly.block.RacingBucketSeatBlock;
import com.freanz3000.compactenginesfly.network.SeatInputPayload;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

public final class ClientSeatInput {
    private static BlockPos lastPos;
    private static int lastKeys;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientSeatInput::tick);
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;

        BlockPos seatPos = null;
        int keys = 0;
        Entity vehicle = mc.player.getVehicle();
        if (vehicle instanceof SeatEntity seat
                && mc.level.getBlockState(seat.blockPosition()).getBlock() instanceof RacingBucketSeatBlock
                && mc.gui.screen() == null) {
            seatPos = seat.blockPosition();
            if (mc.options.keyUp.isDown()) keys |= SeatInputPayload.FORWARD;
            if (mc.options.keyDown.isDown()) keys |= SeatInputPayload.BACK;
            if (mc.options.keyLeft.isDown()) keys |= SeatInputPayload.LEFT;
            if (mc.options.keyRight.isDown()) keys |= SeatInputPayload.RIGHT;
            if (mc.options.keyJump.isDown()) keys |= SeatInputPayload.UP;
        }

        if (seatPos != null) {
            if (!seatPos.equals(lastPos) || keys != lastKeys) {
                if (lastPos != null && !seatPos.equals(lastPos))
                    ClientPlayNetworking.send(new SeatInputPayload(lastPos, 0));
                ClientPlayNetworking.send(new SeatInputPayload(seatPos, keys));
                lastPos = seatPos;
                lastKeys = keys;
            }
        } else if (lastPos != null) {
            ClientPlayNetworking.send(new SeatInputPayload(lastPos, 0));
            lastPos = null;
            lastKeys = 0;
        }
    }

    private ClientSeatInput() {}
}
