package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.block.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;

public final class ModBlocks {
    private static final String MOD_ID = "createcompactengines";

    public static final RegistryEntry<Block> V4_ENGINE = register("v4_engine",
            properties -> new CompactEngineBlock(properties, EngineType.V4),
            Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());

    public static final RegistryEntry<Block> V8_ENGINE = register("v8_engine",
            properties -> new CompactEngineBlock(properties, EngineType.V8),
            Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());

    public static final RegistryEntry<Block> V16_ENGINE = register("v16_engine",
            properties -> new CompactEngineBlock(properties, EngineType.V16),
            Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());

    public static final RegistryEntry<Block> ENGINE_PART = register("engine_part",
            EnginePartBlock::new,
            Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F)
                    .sound(SoundType.METAL).noOcclusion());

    public static final RegistryEntry<Block> BRASS_FLUID_TANK = register("brass_fluid_tank",
            BrassFluidTankBlock::new,
            Properties.of().mapColor(MapColor.GOLD).strength(3.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());

    public static final RegistryEntry<Block> BUGGY_SUSPENSION = register("buggy_suspension",
            BuggySuspensionBlock::new,
            Properties.of().mapColor(MapColor.METAL).strength(3.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL));

    public static final RegistryEntry<Block> RACING_BUCKET_SEAT = register("racing_bucket_seat",
            RacingBucketSeatBlock::new,
            Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F)
                    .sound(SoundType.WOOL).noOcclusion());

    private static RegistryEntry<Block> register(
            String name,
            Function<Properties, ? extends Block> factory,
            Properties properties
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);

        // In 26.3 the block id must be assigned before the Block constructor
        // evaluates its default loot-table configuration.
        properties.setId(key);

        Block block = factory.apply(properties);
        return new RegistryEntry<>(id, Registry.register(BuiltInRegistries.BLOCK, id, block));
    }

    private ModBlocks() {}
}
