package com.freanz3000.compactenginesfly.block;

import com.freanz3000.compactenginesfly.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class EngineStructure {
    private EngineStructure() {
    }

    public static BlockPos partPos(BlockPos master, Direction facing, int depth, int side) {
        return master.relative(facing.getOpposite(), depth).relative(facing.getClockWise(), side - 1);
    }

    public static BlockPos masterOf(BlockPos pos, Direction facing, int depth, int side) {
        return pos.relative(facing, depth).relative(facing.getCounterClockWise(), side - 1);
    }

    public static boolean canPlace(Level level, BlockPos master, Direction facing) {
        for(int d = 0; d < 3; ++d) {
            for(int s = 0; s < 3; ++s) {
                if (d != 0 || s != 1) {
                    BlockPos p = partPos(master, facing, d, s);
                    if (level.isOutsideBuildHeight(p)) {
                        return false;
                    }

                    if (!level.getBlockState(p).canBeReplaced()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public static void buildParts(Level level, BlockPos master, Direction facing, EngineType type) {
        BlockState base = (BlockState)((BlockState)((Block)ModBlocks.ENGINE_PART.get()).defaultBlockState().setValue(EnginePartBlock.FACING, facing)).setValue(EnginePartBlock.ENGINE, type); // "ENGINE_PART.get())" .get fucked

        for(int d = 0; d < 3; ++d) {
            for(int s = 0; s < 3; ++s) {
                if (d != 0 || s != 1) {
                    level.setBlock(partPos(master, facing, d, s), (BlockState)((BlockState)base.setValue(EnginePartBlock.DEPTH, d)).setValue(EnginePartBlock.SIDE, s), 3);
                }
            }
        }

    }

    public static void removeParts(Level level, BlockPos master, Direction facing) {
        if (!level.isClientSide()) {
            for(int d = 0; d < 3; ++d) {
                for(int s = 0; s < 3; ++s) {
                    if (d != 0 || s != 1) {
                        BlockPos p = partPos(master, facing, d, s);
                        BlockState st = level.getBlockState(p);
                        if (st.is((Block)ModBlocks.ENGINE_PART.get()) && st.getValue(EnginePartBlock.FACING) == facing && (Integer)st.getValue(EnginePartBlock.DEPTH) == d && (Integer)st.getValue(EnginePartBlock.SIDE) == s) {
                            level.removeBlock(p, false); //".ENGINE_PART.get())" .get is wrong
                        }
                    }
                }
            }

        }
    }
}
