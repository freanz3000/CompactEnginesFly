package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.block.entity.BrassFluidTankBlockEntity;
import com.freanz3000.compactenginesfly.block.entity.BuggySuspensionBlockEntity;
import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.freanz3000.compactenginesfly.block.entity.RacingBucketSeatBlockEntity;
import com.mojang.datafixers.types.Type;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder; // no Builder
import net.neoforged.neoforge.registries.DeferredHolder; //no neo
import net.neoforged.neoforge.registries.DeferredRegister; //no neo

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompactEngineBlockEntity>> COMPACT_ENGINE;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BrassFluidTankBlockEntity>> BRASS_FLUID_TANK;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuggySuspensionBlockEntity>> BUGGY_SUSPENSION;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RacingBucketSeatBlockEntity>> RACING_BUCKET_SEAT;

    static {
        BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "createcompactengines");
        COMPACT_ENGINE = BLOCK_ENTITIES.register("compact_engine", () -> Builder.of(CompactEngineBlockEntity::new, new Block[]{(Block)ModBlocks.V4_ENGINE.get(), (Block)ModBlocks.V8_ENGINE.get(), (Block)ModBlocks.V16_ENGINE.get()}).build((Type)null));
        BRASS_FLUID_TANK = BLOCK_ENTITIES.register("brass_fluid_tank", () -> Builder.of(BrassFluidTankBlockEntity::new, new Block[]{(Block)ModBlocks.BRASS_FLUID_TANK.get()}).build((Type)null));
        BUGGY_SUSPENSION = BLOCK_ENTITIES.register("buggy_suspension", () -> Builder.of(BuggySuspensionBlockEntity::new, new Block[]{(Block)ModBlocks.BUGGY_SUSPENSION.get()}).build((Type)null));
        RACING_BUCKET_SEAT = BLOCK_ENTITIES.register("racing_bucket_seat", () -> Builder.of(RacingBucketSeatBlockEntity::new, new Block[]{(Block)ModBlocks.RACING_BUCKET_SEAT.get()}).build((Type)null));
    }
}
