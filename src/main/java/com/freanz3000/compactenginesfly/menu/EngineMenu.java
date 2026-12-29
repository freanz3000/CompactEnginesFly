package com.freanz3000.compactenginesfly.menu;

import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.freanz3000.compactenginesfly.registry.ModItems;
import com.freanz3000.compactenginesfly.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler; //no neoforge

public class EngineMenu extends AbstractContainerMenu {
    public static final int DATA_COUNT = 6;
    private final CompactEngineBlockEntity blockEntity;
    private final ContainerData data;

    public EngineMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (CompactEngineBlockEntity)inv.player.level().getBlockEntity(buf.readBlockPos()));
    }

    public EngineMenu(int id, Inventory inv, final CompactEngineBlockEntity be) {
        super((MenuType)ModMenus.ENGINE_MENU.get(), id);
        this.blockEntity = be;
        this.data = new ContainerData() {
            public int get(int index) {
                int var10000;
                switch (index) {
                    case 0 -> var10000 = be.getFuelAmount();
                    case 1 -> var10000 = be.getTank().getCapacity();
                    case 2 -> var10000 = Math.round(be.calculateAddedStressCapacity() * 10.0F);
                    case 3 -> var10000 = Math.round(be.getGeneratedSpeed() * 10.0F);
                    case 4 -> var10000 = Math.round(be.getCurrentFuelConsumption() * 100.0F);
                    case 5 -> var10000 = be.hasIntercooler() ? 1 : 0;
                    default -> var10000 = 0;
                }

                return var10000;
            }

            public void set(int index, int value) {
            }

            public int getCount() {
                return 6;
            }
        };
        this.addSlot(new SlotItemHandler(be.getUpgradeSlot(), 0, 80, 36) {
            public boolean mayPlace(ItemStack stack) {
                return stack.is((Item)ModItems.INTERCOOLER.get());
            }

            public int getMaxStackSize() {
                return 1;
            }
        });

        for(int row = 0; row < 3; ++row) {
            for(int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        for(int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 142));
        }

        this.addDataSlots(this.data);
    }

    public CompactEngineBlockEntity getBlockEntity() {
        return this.blockEntity;
    }

    public int getFuelAmount() {
        return this.data.get(0);
    }

    public int getFuelCapacity() {
        return this.data.get(1);
    }

    public float getStressCapacity() {
        return (float)this.data.get(2) / 10.0F;
    }

    public float getRpm() {
        return (float)this.data.get(3) / 10.0F;
    }

    public float getConsumption() {
        return (float)this.data.get(4) / 100.0F;
    }

    public boolean hasIntercooler() {
        return this.data.get(5) == 1;
    }

    public float getFuelRatio() {
        int cap = this.getFuelCapacity();
        return cap <= 0 ? 0.0F : Math.min(1.0F, (float)this.getFuelAmount() / (float)cap);
    }

    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = (Slot)this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(stack, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return result;
    }

    public boolean stillValid(Player player) {
        return this.blockEntity != null && !this.blockEntity.isRemoved() && player.distanceToSqr((double)this.blockEntity.getBlockPos().getX() + (double)0.5F, (double)this.blockEntity.getBlockPos().getY() + (double)0.5F, (double)this.blockEntity.getBlockPos().getZ() + (double)0.5F) <= (double)64.0F;
    }
}
