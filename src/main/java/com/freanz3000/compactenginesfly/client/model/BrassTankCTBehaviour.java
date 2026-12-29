package com.freanz3000.compactenginesfly.client.model;

import com.freanz3000.compactenginesfly.block.BrassFluidTankBlock;
import com.zurrtum.create.api.connectivity.ConnectivityHandler;
import com.zurrtum.create.content.fluids.tank.FluidTankBlock;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShiftEntry;
import com.zurrtum.create.client.foundation.block.connected.ConnectedTextureBehaviour;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BrassTankCTBehaviour extends ConnectedTextureBehaviour.Base {
    public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
        if (sprite != null && BrassSpriteShifts.TANK_INNER.getOriginal() == sprite) {
            return BrassSpriteShifts.TANK_INNER;
        } else {
            return direction.getAxis().isVertical() ? BrassSpriteShifts.TANK_TOP : BrassSpriteShifts.TANK_SIDE;
        }
    }

    public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos, BlockPos otherPos, Direction face, Direction primaryOffset, Direction secondaryOffset) {
        if (pos.above().equals(otherPos)) {
            return !(Boolean)state.getValue(FluidTankBlock.TOP);
        } else if (pos.below().equals(otherPos)) {
            return !(Boolean)state.getValue(FluidTankBlock.BOTTOM);
        } else {
            return other.getBlock() instanceof BrassFluidTankBlock && ConnectivityHandler.isConnected(reader, pos, otherPos);
        }
    }
}
