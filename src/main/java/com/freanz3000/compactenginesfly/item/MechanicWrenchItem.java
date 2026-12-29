package com.freanz3000.compactenginesfly.item;

import com.freanz3000.compactenginesfly.block.entity.BuggySuspensionBlockEntity;
import com.freanz3000.compactenginesfly.compat.WheelFlip;
import com.zurrtum.create.AllItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class MechanicWrenchItem extends Item {
    private static final TagKey<Item> WRENCH_TAG;
    private static volatile List<Item> otherWrenches;

    public MechanicWrenchItem(Item.Properties properties) {
        super(properties);
    }

    private static List<Item> otherWrenches() {
        List<Item> list = otherWrenches;
        if (list == null) {
            list = new ArrayList();

            for(Identifier id : BuiltInRegistries.ITEM.keySet()) {
                String ns = id.getNamespace();
                if (!ns.equals("createcompactengines") && !ns.equals("create")) {
                    Item item = (Item)BuiltInRegistries.ITEM.get(id); //line kinda broken
                    if (!(item instanceof MechanicWrenchItem) && (id.getPath().contains("wrench") || (new ItemStack(item)).is(WRENCH_TAG))) {
                        list.add(item);
                    }
                }
            }

            otherWrenches = list;
        }

        return list;
    }

    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.mayBuild()) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            BlockState state = level.getBlockState(pos);
            InteractionResult own = this.flipSuspensionWheel(context, player, level, pos, state);
            if (own != null) {
                return own;
            } else {
                BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), pos, context.isInside());
                Item create = (Item)AllItems.WRENCH.get(); //.get completely fucked
                InteractionResult r = create.useOn(new UseOnContext(level, player, context.getHand(), new ItemStack(create), hit));
                if (r.consumesAction()) {
                    return r;
                } else {
                    for(Item other : otherWrenches()) {
                        r = other.useOn(new UseOnContext(level, player, context.getHand(), new ItemStack(other), hit));
                        if (r.consumesAction()) {
                            return r;
                        }
                    }

                    return super.useOn(context);
                }
            }
        } else {
            return super.useOn(context);
        }
    }

    private InteractionResult flipSuspensionWheel(UseOnContext context, Player player, Level level, BlockPos pos, BlockState state) {
        if (!player.isShiftKeyDown() && WheelFlip.isAvailable()) {
            BlockEntity var7 = level.getBlockEntity(pos);
            if (var7 instanceof BuggySuspensionBlockEntity) {
                BuggySuspensionBlockEntity susp = (BuggySuspensionBlockEntity)var7;
                if (susp.getWheel().isEmpty()) {
                    return null;
                } else if (context.getClickedFace() != state.getValue(HorizontalDirectionalBlock.FACING)) {
                    return null;
                } else if (level.isClientSide()) {
                    return InteractionResult.SUCCESS;
                } else {
                    Boolean flipped = susp.flipWheel();
                    if (flipped == null) {
                        return null;
                    } else {
                        level.playSound((Player)null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4F, flipped ? 0.9F : 1.1F);
                        player.displayClientMessage(Component.translatable(flipped ? "item.createcompactengines.mechanic_wrench.wheel_flipped" : "item.createcompactengines.mechanic_wrench.wheel_unflipped"), true); //displayclientmessage broken
                        return InteractionResult.CONSUME;
                    }
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Item create = (Item)AllItems.WRENCH.get(); //.get fucked
        InteractionResult r = create.interactLivingEntity(new ItemStack(create), player, target, hand);
        if (r.consumesAction()) {
            return r;
        } else {
            for(Item other : otherWrenches()) {
                r = other.interactLivingEntity(new ItemStack(other), player, target, hand);
                if (r.consumesAction()) {
                    return r;
                }
            }

            return super.interactLivingEntity(stack, player, target, hand);
        }
    }

    static {
        WRENCH_TAG = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/wrench"));
    }
}
