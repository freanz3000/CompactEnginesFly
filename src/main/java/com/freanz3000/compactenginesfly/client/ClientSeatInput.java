package com.freanz3000.compactenginesfly.client;

import com.freanz3000.compactenginesfly.block.RacingBucketSeatBlock;
import com.freanz3000.compactenginesfly.network.SeatInputPayload;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist; //no neo
import net.neoforged.bus.api.SubscribeEvent; //no neo
import net.neoforged.fml.common.EventBusSubscriber; //no neo
import net.neoforged.neoforge.client.event.ClientTickEvent; //no neo
import net.neoforged.neoforge.network.PacketDistributor; //no neo

@EventBusSubscriber(
        modid = "createcompactengines",
        value = {Dist.CLIENT}
)
public class ClientSeatInput {
    private static BlockPos lastPos = null;
    private static int lastKeys = 0;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null) {
            BlockPos seatPos = null;
            int keys = 0;
            Entity var5 = mc.player.getVehicle();
            if (var5 instanceof SeatEntity) {
                SeatEntity seat = (SeatEntity)var5;
                if (mc.level.getBlockState(seat.blockPosition()).getBlock() instanceof RacingBucketSeatBlock && mc.screen == null) { //.screen fucked
                    seatPos = seat.blockPosition();
                    Options o = mc.options;
                    if (o.keyUp.isDown()) {
                        keys |= 1;
                    }

                    if (o.keyDown.isDown()) {
                        keys |= 2;
                    }

                    if (o.keyLeft.isDown()) {
                        keys |= 4;
                    }

                    if (o.keyRight.isDown()) {
                        keys |= 8;
                    }

                    if (o.keyJump.isDown()) {
                        keys |= 16;
                    }
                }
            }

            if (seatPos != null) {
                if (!seatPos.equals(lastPos) || keys != lastKeys) {
                    if (lastPos != null && !seatPos.equals(lastPos)) {
                        PacketDistributor.sendToServer(new SeatInputPayload(lastPos, 0), new CustomPacketPayload[0]);
                    }

                    PacketDistributor.sendToServer(new SeatInputPayload(seatPos, keys), new CustomPacketPayload[0]);
                    lastPos = seatPos;
                    lastKeys = keys;
                }
            } else if (lastPos != null) {
                PacketDistributor.sendToServer(new SeatInputPayload(lastPos, 0), new CustomPacketPayload[0]);
                lastPos = null;
                lastKeys = 0;
            }

        }
    }
}
