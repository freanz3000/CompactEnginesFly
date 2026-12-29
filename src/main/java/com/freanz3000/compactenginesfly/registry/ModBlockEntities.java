package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.block.entity.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    private static final String MOD_ID = "createcompactengines";
    public static final RegistryEntry<BlockEntityType<CompactEngineBlockEntity>> COMPACT_ENGINE = register("compact_engine",
        BlockEntityType.Builder.of(CompactEngineBlockEntity::new, new Block[]{ModBlocks.V4_ENGINE.get(), ModBlocks.V8_ENGINE.get(), ModBlocks.V16_ENGINE.get()}).build(null));
    public static final RegistryEntry<BlockEntityType<BrassFluidTankBlockEntity>> BRASS_FLUID_TANK = register("brass_fluid_tank",
        BlockEntityType.Builder.of(BrassFluidTankBlockEntity::new, ModBlocks.BRASS_FLUID_TANK.get()).build(null));
    public static final RegistryEntry<BlockEntityType<BuggySuspensionBlockEntity>> BUGGY_SUSPENSION = register("buggy_suspension",
        BlockEntityType.Builder.of(BuggySuspensionBlockEntity::new, ModBlocks.BUGGY_SUSPENSION.get()).build(null));
    public static final RegistryEntry<BlockEntityType<RacingBucketSeatBlockEntity>> RACING_BUCKET_SEAT = register("racing_bucket_seat",
        BlockEntityType.Builder.of(RacingBucketSeatBlockEntity::new, ModBlocks.RACING_BUCKET_SEAT.get()).build(null));

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> RegistryEntry<BlockEntityType<T>> register(String name, BlockEntityType<T> type) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        return new RegistryEntry<>(id, BuiltInRegistries.BLOCK_ENTITY_TYPE.register(id, type));
    }
    private ModBlockEntities() {}
}
