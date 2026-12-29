package com.freanz3000.compactenginesfly.block;

import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.freanz3000.compactenginesfly.registry.ModItems;
import com.zurrtum.create.content.kinetics.base.KineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty; // also non-existent
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CompactEngineBlock extends KineticBlock implements IBE<CompactEngineBlockEntity> {
    public static final EnumProperty<Direction> FACING;
    private final EngineType engineType;
    private static final VoxelShape SHAPE;

    public CompactEngineBlock(BlockBehaviour.Properties properties, EngineType type) {
        super(properties);
        this.engineType = type;
        this.registerDefaultState((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    public EngineType getEngineType() {
        return this.engineType;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING});
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is((Item)ModItems.MECHANIC_WRENCH.get())) {
            if (!level.isClientSide) {
                this.withBlockEntityDo(level, pos, (be) -> be.openMenu(player));
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        } else if (stack.isEmpty()) {
            if (!level.isClientSide) {
                this.withBlockEntityDo(level, pos, (be) -> be.openMenu(player));
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        } else {
            return InteractionResult.PASS;
        }
    }

    @Override
    public void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof CompactEngineBlockEntity engine) {
            engine.dropContents();
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }

    public Direction.Axis getRotationAxis(BlockState state) {
        return ((Direction)state.getValue(FACING)).getAxis();
    }

    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        Direction facing = (Direction)state.getValue(FACING);
        return face == facing || face == facing.getOpposite();
    }

    public Class<CompactEngineBlockEntity> getBlockEntityClass() {
        return CompactEngineBlockEntity.class;
    }

    public BlockEntityType<? extends CompactEngineBlockEntity> getBlockEntityType() {
        return (BlockEntityType)ModBlockEntities.COMPACT_ENGINE.get();
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CompactEngineBlockEntity(pos, state, this.engineType);
    }

    static {
        FACING = BlockStateProperties.HORIZONTAL_FACING;
        SHAPE = Shapes.box((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.875F, (double)1.0F);
    }
}
