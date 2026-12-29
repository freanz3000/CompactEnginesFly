package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.block.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
    private static final String MOD_ID = "createcompactengines";
    public static final RegistryEntry<Block> V4_ENGINE = register("v4_engine", new CompactEngineBlock(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), EngineType.V4));
    public static final RegistryEntry<Block> V8_ENGINE = register("v8_engine", new CompactEngineBlock(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), EngineType.V8));
    public static final RegistryEntry<Block> V16_ENGINE = register("v16_engine", new CompactEngineBlock(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), EngineType.V16));
    public static final RegistryEntry<Block> ENGINE_PART = register("engine_part", new EnginePartBlock(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryEntry<Block> BRASS_FLUID_TANK = register("brass_fluid_tank", new BrassFluidTankBlock(Properties.of().mapColor(MapColor.GOLD).strength(3.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistryEntry<Block> BUGGY_SUSPENSION = register("buggy_suspension", new BuggySuspensionBlock(Properties.of().mapColor(MapColor.METAL).strength(3.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).isViewBlocking((s, l, p) -> true).isSuffocating((s, l, p) -> true)));
    public static final RegistryEntry<Block> RACING_BUCKET_SEAT = register("racing_bucket_seat", new RacingBucketSeatBlock(Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F).sound(SoundType.WOOL).noOcclusion()));

    private static RegistryEntry<Block> register(String name, Block block) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        return new RegistryEntry<>(id, BuiltInRegistries.BLOCK.register(id, block));
    }
    private ModBlocks() {}
}
