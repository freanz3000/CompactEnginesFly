package com.freanz3000.compactenginesfly.block;

import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.freanz3000.compactenginesfly.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult; //wrong
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties; //unused somehow
import net.minecraft.world.level.block.state.properties.DirectionProperty; //wrong
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
 // isClientSide is often broken.
public class EnginePartBlock extends Block {
    public static final EnumProperty<Direction> FACING;
    public static final IntegerProperty DEPTH;
    public static final IntegerProperty SIDE;
    public static final EnumProperty<EngineType> ENGINE;
    private static final VoxelShape SHAPE;

    public EnginePartBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(DEPTH, 1)).setValue(SIDE, 0)).setValue(ENGINE, EngineType.V4));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING, DEPTH, SIDE, ENGINE});
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    public static BlockPos masterPos(BlockPos pos, BlockState state) {
        return EngineStructure.masterOf(pos, (Direction)state.getValue(FACING), (Integer)state.getValue(DEPTH), (Integer)state.getValue(SIDE));
    }

    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is((Item)ModItems.MECHANIC_WRENCH.get())) {
            if (!level.isClientSide) {
                BlockEntity var9 = level.getBlockEntity(masterPos(pos, state));
                if (var9 instanceof CompactEngineBlockEntity) {
                    CompactEngineBlockEntity be = (CompactEngineBlockEntity)var9;
                    be.openMenu(player);
                }
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        } else {
            return InteractionResult.PASS;
        }
    }

    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()) {
            BlockPos m = masterPos(pos, state);
            BlockState ms = level.getBlockState(m);
            if (ms.getBlock() instanceof CompactEngineBlock && ms.getValue(CompactEngineBlock.FACING) == state.getValue(FACING)) {
                level.removeBlock(m, false);
            }
        }

        return super.playerWillDestroy(level, pos, state, player);
    }

    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            BlockPos m = masterPos(pos, state);
            BlockState ms = level.getBlockState(m);
            if (ms.getBlock() instanceof CompactEngineBlock && ms.getValue(CompactEngineBlock.FACING) == state.getValue(FACING)) {
                level.destroyBlock(m, true);
            }
        }

        super.onRemove(state, level, pos, newState, isMoving); // no onRemove
    }

    static {
        FACING = BlockStateProperties.HORIZONTAL_FACING;
        DEPTH = IntegerProperty.create("depth", 0, 2);
        SIDE = IntegerProperty.create("side", 0, 2);
        ENGINE = EnumProperty.create("engine", EngineType.class);
        SHAPE = Block.box((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)14.0F, (double)16.0F);
    }
}
