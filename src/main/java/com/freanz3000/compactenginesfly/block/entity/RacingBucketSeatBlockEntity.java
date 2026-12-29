package com.freanz3000.compactenginesfly.block.entity; // whole class working

import com.freanz3000.compactenginesfly.menu.SeatBindMenu;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.zurrtum.create.content.contraptions.actors.seat.SeatBlock;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RacingBucketSeatBlockEntity extends BlockEntity {
    public static final int KEY_COUNT = 5;
    private int keys = 0;
    private final ItemStack[] freq = new ItemStack[10];
    private final SeatLinkTransmitter[] links = new SeatLinkTransmitter[5];
    private int idleTicks = 0;

    public RacingBucketSeatBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModBlockEntities.RACING_BUCKET_SEAT.get(), pos, state);
        Arrays.fill(this.freq, ItemStack.EMPTY);
    }

    public ItemStack getFrequency(int slot) {
        return this.freq[slot];
    }

    public void setFrequency(int slot, ItemStack stack) {
        this.freq[slot] = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        int key = slot / 2;
        if (this.links[key] != null) {
            this.links[key].remove();
            this.links[key] = null;
        }

        this.setChanged();
        if (this.keys != 0) {
            this.updateLinks();
        }

    }

    private void updateLinks() {
        if (this.level != null && !this.level.isClientSide) {
            for(int i = 0; i < 5; ++i) {
                if (this.links[i] == null) {
                    this.links[i] = SeatLinkTransmitter.create(this.level, this.worldPosition, this.freq[i * 2], this.freq[i * 2 + 1]);
                }

                if (this.links[i] != null) {
                    this.links[i].setPressed((this.keys & 1 << i) != 0);
                }
            }

        }
    }

    public void setRemoved() {
        for(int i = 0; i < 5; ++i) {
            if (this.links[i] != null) {
                this.links[i].remove();
                this.links[i] = null;
            }
        }

        super.setRemoved();
    }

    public int getKeys() {
        return this.keys;
    }

    public void setKeys(int keys) {
        if (this.keys != keys && this.level != null) {
            this.keys = keys;
            this.setChanged();
            this.updateLinks();
            BlockState state = this.getBlockState();
            this.level.updateNeighborsAt(this.worldPosition, state.getBlock());

            for(Direction d : Direction.values()) {
                this.level.updateNeighborsAt(this.worldPosition.relative(d), state.getBlock());
            }

        }
    }

    public int signalOnSide(Direction facing, Direction side) {
        int bit;
        if (side == Direction.UP) {
            bit = 16;
        } else if (side == facing) {
            bit = 1;
        } else if (side == facing.getOpposite()) {
            bit = 2;
        } else if (side == facing.getCounterClockWise()) {
            bit = 4;
        } else {
            if (side != facing.getClockWise()) {
                return 0;
            }

            bit = 8;
        }

        return (this.keys & bit) != 0 ? 15 : 0;
    }

    public void serverTick() {
        if (this.keys != 0 && this.level != null) {
            if (++this.idleTicks >= 10) {
                this.idleTicks = 0;
                if (!SeatBlock.isSeatOccupied(this.level, this.worldPosition)) {
                    this.setKeys(0);
                }

            }
        }
    }

    public void openControlMenu(Player player) {
        if (player instanceof ServerPlayer sp) {
            BlockPos pos = this.worldPosition;
            sp.openMenu(new SimpleMenuProvider((id, inv, p) -> new SeatBindMenu(id, inv, this), Component.translatable("container.createcompactengines.seat_bind")), (buf) -> buf.writeBlockPos(pos));
        }

    }

    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        for(int i = 0; i < this.freq.length; ++i) {
            if (!this.freq[i].isEmpty()) {
                tag.put("Freq" + i, this.freq[i].save(registries));
            }
        }

    }

    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        for(int i = 0; i < this.freq.length; ++i) {
            this.freq[i] = tag.contains("Freq" + i) ? ItemStack.parseOptional(registries, tag.getCompound("Freq" + i)) : ItemStack.EMPTY;
        }

    }
}
