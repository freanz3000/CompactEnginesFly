package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.block.entity.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    private static final String MOD_ID = "createcompactengines";
    public static final RegistryEntry<BlockEntityType<CompactEngineBlockEntity>> COMPACT_ENGINE = register("compact_engine",
        new BlockEntityType<>(CompactEngineBlockEntity::new, Set.of(ModBlocks.V4_ENGINE.get(), ModBlocks.V8_ENGINE.get(), ModBlocks.V16_ENGINE.get())));
    public static final RegistryEntry<BlockEntityType<BrassFluidTankBlockEntity>> BRASS_FLUID_TANK = register("brass_fluid_tank",
        new BlockEntityType<>(BrassFluidTankBlockEntity::new, Set.of(ModBlocks.BRASS_FLUID_TANK.get())));
    public static final RegistryEntry<BlockEntityType<BuggySuspensionBlockEntity>> BUGGY_SUSPENSION = register("buggy_suspension",
        new BlockEntityType<>(BuggySuspensionBlockEntity::new, Set.of(ModBlocks.BUGGY_SUSPENSION.get())));
    public static final RegistryEntry<BlockEntityType<RacingBucketSeatBlockEntity>> RACING_BUCKET_SEAT = register("racing_bucket_seat",
        new BlockEntityType<>(RacingBucketSeatBlockEntity::new, Set.of(ModBlocks.RACING_BUCKET_SEAT.get())));

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> RegistryEntry<BlockEntityType<T>> register(String name, BlockEntityType<T> type) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        return new RegistryEntry<>(id, Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type));
    }
    private ModBlockEntities() {}
}
