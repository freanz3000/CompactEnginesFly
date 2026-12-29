package com.freanz3000.compactenginesfly.menu;

import com.freanz3000.compactenginesfly.block.entity.RacingBucketSeatBlockEntity;
import com.freanz3000.compactenginesfly.registry.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction; //originally ClickType, but seems to work
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SeatBindMenu extends AbstractContainerMenu {
    public static final int GHOST_COUNT = 10;
    public static final int COL_X0 = 14;
    public static final int COL_W = 30;
    public static final int ROW1_Y = 36;
    public static final int ROW2_Y = 58;
    private final RacingBucketSeatBlockEntity be;
    private final SimpleContainer ghost;

    public SeatBindMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(id, inv, (RacingBucketSeatBlockEntity)inv.player.level().getBlockEntity(buf.readBlockPos()));
    }

    public SeatBindMenu(int id, Inventory inv, RacingBucketSeatBlockEntity be) {
        super((MenuType)ModMenus.SEAT_BIND_MENU.get(), id); //.get fucked
        this.ghost = new SimpleContainer(10);
        this.be = be;

        for(int i = 0; i < 10; ++i) {
            if (be != null) {
                this.ghost.setItem(i, be.getFrequency(i));
            }

            int key = i / 2;
            int row = i % 2;
            this.addSlot(new Slot(this.ghost, i, 14 + key * 30, row == 0 ? 36 : 58) {
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                public boolean mayPickup(Player player) {
                    return false;
                }
            });
        }

        for(int r = 0; r < 3; ++r) {
            for(int c = 0; c < 9; ++c) {
                this.addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            }
        }

        for(int c = 0; c < 9; ++c) {
            this.addSlot(new Slot(inv, c, 8 + c * 18, 142));
        }

    }

    public void clicked(int slotId, int button, ClickAction type, Player player) {
        if (slotId >= 0 && slotId < 10) {
            ItemStack carried = this.getCarried();
            ItemStack value = carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1);
            this.ghost.setItem(slotId, value);
            if (!player.level().isClientSide() && this.be != null) { //isClientSide fucked
                this.be.setFrequency(slotId, value);
            }

        } else {
            super.clicked(slotId, button, type, player); //type fucked
        }
    }

    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    public boolean stillValid(Player player) {
        return this.be != null && !this.be.isRemoved() && player.distanceToSqr((double)this.be.getBlockPos().getX() + (double)0.5F, (double)this.be.getBlockPos().getY() + (double)0.5F, (double)this.be.getBlockPos().getZ() + (double)0.5F) <= (double)64.0F;
    }
}
