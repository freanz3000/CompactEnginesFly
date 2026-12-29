package com.freanz3000.compactenginesfly.network;

import com.freanz3000.compactenginesfly.block.RacingBucketSeatBlock;
import com.freanz3000.compactenginesfly.block.entity.RacingBucketSeatBlockEntity;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext; //no neoforge

public record SeatInputPayload(BlockPos pos, int keys) implements CustomPacketPayload {
    public static final int FORWARD = 1;
    public static final int BACK = 2;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;
    public static final int UP = 16;
    public static final CustomPacketPayload.Type<SeatInputPayload> TYPE = new CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("createcompactengines", "seat_input"));
    public static final StreamCodec<FriendlyByteBuf, SeatInputPayload> CODEC;

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SeatInputPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = ctx.player();
            Level level = player.level();
            if (level.isLoaded(payload.pos())) {
                if (level.getBlockState(payload.pos()).getBlock() instanceof RacingBucketSeatBlock) {
                    boolean var10000;
                    label32: {
                        Entity patt0$temp = player.getVehicle();
                        if (patt0$temp instanceof SeatEntity) {
                            SeatEntity seat = (SeatEntity)patt0$temp;
                            if (seat.blockPosition().equals(payload.pos())) {
                                var10000 = true;
                                break label32;
                            }
                        }

                        var10000 = false;
                    }

                    boolean sitting = var10000;
                    int keys = sitting ? payload.keys() & 31 : 0;
                    if (sitting || payload.keys() == 0) {
                        BlockEntity patt0$temp = level.getBlockEntity(payload.pos());
                        if (patt0$temp instanceof RacingBucketSeatBlockEntity) {
                            RacingBucketSeatBlockEntity be = (RacingBucketSeatBlockEntity)patt0$temp;
                            be.setKeys(keys);
                        }

                    }
                }
            }
        });
    }

    static {
        CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, SeatInputPayload::pos, ByteBufCodecs.VAR_INT, SeatInputPayload::keys, SeatInputPayload::new);
    }
}
