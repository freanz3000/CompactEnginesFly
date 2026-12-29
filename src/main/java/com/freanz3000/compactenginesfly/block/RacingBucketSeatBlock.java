package com.freanz3000.compactenginesfly.block;

import com.freanz3000.compactenginesfly.block.entity.RacingBucketSeatBlockEntity;
import com.freanz3000.compactenginesfly.compat.AeronauticsCompat;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zurrtum.create.content.contraptions.actors.seat.SeatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RacingBucketSeatBlock extends SeatBlock implements EntityBlock {
    public static final MapCodec<RacingBucketSeatBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(BlockBehaviour.propertiesCodec()).apply(instance, RacingBucketSeatBlock::new));
    public static final EnumProperty<Direction> FACING;
    private static final VoxelShape SHAPE;

    public RacingBucketSeatBlock(BlockBehaviour.Properties properties) {
        super(properties, DyeColor.BLACK);
        this.registerDefaultState((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(new Property[]{FACING});
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState base = super.getStateForPlacement(ctx);
        if (base == null) {
            base = this.defaultBlockState();
        }

        return (BlockState)base.setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return InteractionResult.PASS;
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                BlockEntity var7 = level.getBlockEntity(pos);
                if (var7 instanceof RacingBucketSeatBlockEntity) {
                    RacingBucketSeatBlockEntity be = (RacingBucketSeatBlockEntity)var7;
                    be.openControlMenu(player);
                }
            }

            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        } else if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        } else if (isSeatOccupied(level, pos)) {
            return InteractionResult.PASS;
        } else {
            sitDown(level, pos, player);
            AeronauticsCompat.tryClaimControl(player, pos, level);
            return InteractionResult.SUCCESS;
        }
    }

    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockEntity var6 = level.getBlockEntity(pos);
        if (var6 instanceof RacingBucketSeatBlockEntity be) {
            return be.signalOnSide((Direction)state.getValue(FACING), direction.getOpposite());
        } else {
            return 0;
        }
    }

    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !level.isClientSide() && type == ModBlockEntities.RACING_BUCKET_SEAT.get() ? (l, p, st, be) -> ((RacingBucketSeatBlockEntity)be).serverTick() : null;
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RacingBucketSeatBlockEntity(pos, state);
    }

    static {
        FACING = HorizontalDirectionalBlock.FACING;
        SHAPE = Shapes.or(Shapes.box(0.1, (double)0.0F, 0.1, 0.9, 0.4, 0.9), Shapes.box(0.1, 0.4, 0.65, 0.9, (double)1.0F, 0.95));
    }
}
