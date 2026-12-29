package com.freanz3000.compactenginesfly.network;

import com.freanz3000.compactenginesfly.block.RacingBucketSeatBlock;
import com.freanz3000.compactenginesfly.block.entity.RacingBucketSeatBlockEntity;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public record SeatInputPayload(BlockPos pos, int keys) implements CustomPacketPayload {
    public static final int FORWARD = 1, BACK = 2, LEFT = 4, RIGHT = 8, UP = 16;
    public static final Type<SeatInputPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("createcompactengines", "seat_input"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SeatInputPayload> CODEC =
        StreamCodec.composite(BlockPos.STREAM_CODEC, SeatInputPayload::pos,
            ByteBufCodecs.VAR_INT, SeatInputPayload::keys, SeatInputPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register() {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playC2S().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
            context.server().execute(() -> handle(payload, context.player())));
    }

    private static void handle(SeatInputPayload payload, Player player) {
        Level level = player.level();
        if (!level.isLoaded(payload.pos())) return;
        if (!(level.getBlockState(payload.pos()).getBlock() instanceof RacingBucketSeatBlock)) return;

        Entity vehicle = player.getVehicle();
        boolean sitting = vehicle instanceof SeatEntity seat && seat.blockPosition().equals(payload.pos());
        int keys = sitting ? payload.keys() & 31 : 0;
        if (!sitting && payload.keys() != 0) return;

        BlockEntity blockEntity = level.getBlockEntity(payload.pos());
        if (blockEntity instanceof RacingBucketSeatBlockEntity seat) seat.setKeys(keys);
    }
}
