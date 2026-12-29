package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.block.BrassFluidTankBlock;
import com.freanz3000.compactenginesfly.block.BuggySuspensionBlock;
import com.freanz3000.compactenginesfly.block.CompactEngineBlock;
import com.freanz3000.compactenginesfly.block.EnginePartBlock;
import com.freanz3000.compactenginesfly.block.EngineType;
import com.freanz3000.compactenginesfly.block.RacingBucketSeatBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock; //no neo
import net.neoforged.neoforge.registries.DeferredRegister; //no neo

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("createcompactengines");
    public static final DeferredBlock<Block> V4_ENGINE;
    public static final DeferredBlock<Block> V8_ENGINE;
    public static final DeferredBlock<Block> V16_ENGINE;
    public static final DeferredBlock<Block> ENGINE_PART;
    public static final DeferredBlock<Block> BRASS_FLUID_TANK;
    public static final DeferredBlock<Block> BUGGY_SUSPENSION;
    public static final DeferredBlock<Block> RACING_BUCKET_SEAT;

    static {
        V4_ENGINE = BLOCKS.register("v4_engine", () -> new CompactEngineBlock(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), EngineType.V4));
        V8_ENGINE = BLOCKS.register("v8_engine", () -> new CompactEngineBlock(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), EngineType.V8));
        V16_ENGINE = BLOCKS.register("v16_engine", () -> new CompactEngineBlock(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion(), EngineType.V16));
        ENGINE_PART = BLOCKS.register("engine_part", () -> new EnginePartBlock(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
        BRASS_FLUID_TANK = BLOCKS.register("brass_fluid_tank", () -> new BrassFluidTankBlock(Properties.of().mapColor(MapColor.GOLD).strength(3.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
        BUGGY_SUSPENSION = BLOCKS.register("buggy_suspension", () -> new BuggySuspensionBlock(Properties.of().mapColor(MapColor.METAL).strength(3.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).isViewBlocking((s, l, p) -> true).isSuffocating((s, l, p) -> true)));
        RACING_BUCKET_SEAT = BLOCKS.register("racing_bucket_seat", () -> new RacingBucketSeatBlock(Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F).sound(SoundType.WOOL).noOcclusion()));
    }
}
