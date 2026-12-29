package com.freanz3000.compactenginesfly.block;

import com.freanz3000.compactenginesfly.block.entity.BuggySuspensionBlockEntity;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.zurrtum.create.content.kinetics.base.KineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult; // non-existent
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty; // non-existent
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BuggySuspensionBlock extends KineticBlock implements IBE<BuggySuspensionBlockEntity> {
    public static final EnumProperty<Direction> FACING;
    private static final VoxelShape SHAPE_BASE;
    private static final VoxelShape WHEEL_NORTH;
    private static final VoxelShape WHEEL_SOUTH;
    private static final VoxelShape WHEEL_WEST;
    private static final VoxelShape WHEEL_EAST;
    public static final TagKey<Item> WHEELS;
    public static final double HUB_OFFSET = (double)1.40625F;

    public BuggySuspensionBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING});
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    public static boolean isWheel(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        } else if (stack.is(WHEELS)) {
            return true;
        } else {
            String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            return path.contains("tire") || path.contains("wheel");
        }
    }

    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (isWheel(stack)) {
            BlockEntity var9 = level.getBlockEntity(pos);
            if (var9 instanceof BuggySuspensionBlockEntity) {
                BuggySuspensionBlockEntity be = (BuggySuspensionBlockEntity)var9;
                if (be.getWheel().isEmpty()) {
                    if (!level.isClientSide) {
                        be.setWheel(stack);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                    }

                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
        }

        return InteractionResult.PASS;
    }

    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().isEmpty()) {
            BlockEntity var7 = level.getBlockEntity(pos);
            if (var7 instanceof BuggySuspensionBlockEntity) {
                BuggySuspensionBlockEntity be = (BuggySuspensionBlockEntity)var7;
                if (!be.getWheel().isEmpty()) {
                    if (!level.isClientSide) {
                        ItemStack w = be.getWheel();
                        be.setWheel(ItemStack.EMPTY);
                        if (!player.getInventory().add(w)) {
                            player.drop(w, false);
                        }
                    }

                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof BuggySuspensionBlockEntity be && !be.getWheel().isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, be.getWheel());
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    public static BlockPos hubBlockPos(BlockPos mount, Direction facing) {
        return mount.relative(facing);
    }

    public Direction.Axis getRotationAxis(BlockState state) {
        return ((Direction)state.getValue(FACING)).getAxis();
    }

    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == ((Direction)state.getValue(FACING)).getOpposite();
    }

    public Class<BuggySuspensionBlockEntity> getBlockEntityClass() {
        return BuggySuspensionBlockEntity.class;
    }

    public BlockEntityType<? extends BuggySuspensionBlockEntity> getBlockEntityType() {
        return (BlockEntityType)ModBlockEntities.BUGGY_SUSPENSION.get(); //.get fucked
    }

    static {
        FACING = BlockStateProperties.HORIZONTAL_FACING;
        SHAPE_BASE = Shapes.box(0.1, (double)0.0F, 0.1, 0.9, (double)1.0F, (double)1.0F);
        WHEEL_NORTH = Shapes.or(SHAPE_BASE, Shapes.box(0.05, -0.9, -1.6, 0.95, 0.6, -0.3));
        WHEEL_SOUTH = Shapes.or(SHAPE_BASE, Shapes.box(0.05, -0.9, 1.3, 0.95, 0.6, 2.6));
        WHEEL_WEST = Shapes.or(SHAPE_BASE, Shapes.box(-1.6, -0.9, 0.05, -0.3, 0.6, 0.95));
        WHEEL_EAST = Shapes.or(SHAPE_BASE, Shapes.box(1.3, -0.9, 0.05, 2.6, 0.6, 0.95));
        WHEELS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("createcompactengines", "wheels"));
    }
}
