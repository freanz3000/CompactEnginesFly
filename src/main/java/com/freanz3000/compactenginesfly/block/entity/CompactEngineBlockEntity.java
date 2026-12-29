package com.freanz3000.compactenginesfly.block.entity;

import com.freanz3000.compactenginesfly.block.CompactEngineBlock;
import com.freanz3000.compactenginesfly.block.EngineType;
import com.freanz3000.compactenginesfly.client.sound.EngineSoundManager;
import com.freanz3000.compactenginesfly.menu.EngineMenu;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.freanz3000.compactenginesfly.registry.ModItems;
import com.zurrtum.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.zurrtum.create.foundation.fluid.SmartFluidTank; //wrong again
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack; //no neoforge
import net.neoforged.neoforge.fluids.capability.IFluidHandler;//no neoforge
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;//no neoforge
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;//no neoforge
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class CompactEngineBlockEntity extends GeneratingKineticBlockEntity implements MenuProvider {
    private final EngineType engineType;
    private final SmartFluidTank tank;
    private final ItemStackHandler upgradeSlot;
    private float currentFuelConsumption;
    private float fuelBuffer;
    private boolean hasIntercooler;
    private static final float BASE_HUGE_ENGINE_SPEED = 64.0F;
    private static final float BASE_HUGE_ENGINE_STRESS = 1024.0F;
    private static final float BASE_FUEL_PER_TICK = 0.25F;
    private boolean wasRunning;

    public CompactEngineBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, EngineType.V4);
    }

    public CompactEngineBlockEntity(BlockPos pos, BlockState state, EngineType type) {
        super((BlockEntityType)ModBlockEntities.COMPACT_ENGINE.get(), pos, state);
        this.upgradeSlot = new ItemStackHandler(1) {
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is((Item)ModItems.INTERCOOLER.get());
            }

            protected void onContentsChanged(int slot) {
                CompactEngineBlockEntity.this.setChanged();
                CompactEngineBlockEntity.this.updateGeneratedRotation();
                CompactEngineBlockEntity.this.sendData();
            }
        };
        this.currentFuelConsumption = 0.0F;
        this.fuelBuffer = 0.0F;
        this.hasIntercooler = false;
        this.wasRunning = false;
        this.engineType = type;
        this.tank = new SmartFluidTank(type.tankCapacity, this::onFluidChanged) {
            public boolean isFluidValid(FluidStack stack) {
                return !this.isEmpty() && !FluidStack.isSameFluidSameComponents(this.getFluid(), stack) ? false : CompactEngineBlockEntity.this.isValidFuel(stack);
            }
        };
    }

    private void onFluidChanged(FluidStack stack) {
        this.setChanged();
        this.sendData();
    }

    public EngineType getEngineType() {
        return this.engineType;
    }

    public FluidTank getTank() {
        return this.tank;
    }

    public ItemStackHandler getUpgradeSlot() {
        return this.upgradeSlot;
    }

    public boolean hasIntercooler() {
        ItemStack stack = this.upgradeSlot.getStackInSlot(0);
        return !stack.isEmpty() && stack.is((Item)ModItems.INTERCOOLER.get());
    }

    public float getCurrentFuelConsumption() {
        return this.currentFuelConsumption;
    }

    public int getFuelAmount() {
        return this.tank.getFluidAmount();
    }

    public FluidStack getFuel() {
        return this.tank.getFluid();
    }

    public float calculateAddedStressCapacity() {
        if (this.hasFuel() && this.isEngineRunning()) {
            float base = 1024.0F * (float)this.engineType.powerMultiplier;
            if (this.hasFuel()) {
                base *= this.currentFuelQuality()[0];
            } else {
                base = 0.0F;
            }

            if (this.hasIntercooler()) {
                base *= 1.25F;
            }

            return base;
        } else {
            return 0.0F;
        }
    }

    private boolean hasFuel() {
        return !this.tank.isEmpty() && this.isValidFuel(this.tank.getFluid());
    }

    private String fuelId(FluidStack fluid) {
        if (fluid.isEmpty()) {
            return "";
        } else {
            ResourceKey<Fluid> key = fluid.getFluid().builtInRegistryHolder().key();
            return key == null ? "" : key.location().toString();
        }
    }

    private boolean isValidFuel(FluidStack fluid) {
        if (fluid.isEmpty()) {
            return false;
        } else {
            String id = this.fuelId(fluid);
            if (id.isEmpty()) {
                return false;
            } else if (id.startsWith("createdieselgenerators:")) {
                return true;
            } else if (!id.equals("createaddition:seed_oil") && !id.equals("createaddition:bioethanol")) {
                return id.contains("diesel") || id.contains("biodiesel") || id.contains("gasoline") || id.contains("ethanol") || id.contains("plantoil") || id.contains("plant_oil") || id.contains("seed_oil") || id.contains("crude_oil") || id.contains("fuel");
            } else {
                return true;
            }
        }
    }

    private static float[] fuelQuality(String id) {
        if (id.isEmpty()) {
            return new float[]{0.0F, 0.0F};
        } else if (!id.contains("seed_oil") && !id.contains("plantoil") && !id.contains("plant_oil")) {
            if (!id.contains("ethanol") && !id.contains("bioethanol")) {
                if (id.contains("biodiesel")) {
                    return new float[]{0.9F, 1.05F};
                } else if (!id.contains("gasoline") && !id.contains("petrol")) {
                    if (id.contains("crude")) {
                        return new float[]{0.7F, 1.3F};
                    } else {
                        return !id.contains("diesel") && !id.startsWith("createdieselgenerators:") ? new float[]{0.8F, 1.1F} : new float[]{1.0F, 1.0F};
                    }
                } else {
                    return new float[]{1.1F, 1.2F};
                }
            } else {
                return new float[]{0.65F, 1.25F};
            }
        } else {
            return new float[]{0.45F, 1.15F};
        }
    }

    private float[] currentFuelQuality() {
        return fuelQuality(this.fuelId(this.tank.getFluid()));
    }

    private boolean isEngineRunning() {
        return true;
    }

    public void tick() {
        super.tick();
        if (this.level != null) {
            if (this.level.isClientSide) {
                EngineSoundManager.tickEngine(this);
            } else {
                boolean running = this.hasFuel() && this.isEngineRunning();
                if (running) {
                    float[] q = this.currentFuelQuality();
                    float consumption = 0.25F * this.engineType.fuelMultiplier * q[1];
                    if (this.hasIntercooler()) {
                        consumption *= 0.7F;
                    }

                    this.currentFuelConsumption = consumption;
                    this.fuelBuffer += consumption;
                    int whole = (int)this.fuelBuffer;
                    if (whole > 0) {
                        this.fuelBuffer -= (float)whole;
                        this.tank.drain(whole, FluidAction.EXECUTE);
                    }
                } else {
                    this.currentFuelConsumption = 0.0F;
                }

                if (running != this.wasRunning) {
                    this.wasRunning = running;
                    this.updateGeneratedRotation();
                    this.sendData();
                    this.setChanged();
                }

            }
        }
    }

    public boolean isSource() {
        return true;
    }

    public float getGeneratedSpeed() {
        if (this.hasFuel() && this.isEngineRunning()) {
            float base = 64.0F * (float)this.engineType.powerMultiplier;
            base *= this.currentFuelQuality()[0];
            if (this.hasIntercooler()) {
                base *= 1.25F;
            }

            return base;
        } else {
            return 0.0F;
        }
    }

    public void openMenu(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(this, (buf) -> buf.writeBlockPos(this.worldPosition));
        }

    }

    public void dropContents() {
        ItemStack upgrade = this.upgradeSlot.getStackInSlot(0);
        if (!upgrade.isEmpty() && this.level != null) {
            this.level.addFreshEntity(new ItemEntity(this.level, (double)this.worldPosition.getX() + (double)0.5F, (double)this.worldPosition.getY() + (double)0.5F, (double)this.worldPosition.getZ() + (double)0.5F, upgrade.copy()));
            this.upgradeSlot.setStackInSlot(0, ItemStack.EMPTY);
        }

    }

    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.put("Upgrade", this.upgradeSlot.serializeNBT(registries));
    }

    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.tank.readFromNBT(registries, tag.getCompound("Tank"));
        this.upgradeSlot.deserializeNBT(registries, tag.getCompound("Upgrade"));
        this.hasIntercooler = this.hasIntercooler();
    }

    public Component getDisplayName() {
        return Component.translatable("block.createcompactengines." + this.engineType.name().toLowerCase() + "_engine");
    }

    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new EngineMenu(id, inv, this);
    }

    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        if (side == null) {
            return this.tank;
        } else {
            BlockState state = this.getBlockState();
            if (!(state.getBlock() instanceof CompactEngineBlock)) {
                return this.tank;
            } else {
                Direction facing = (Direction)state.getValue(CompactEngineBlock.FACING);
                return side != facing.getClockWise() && side != facing.getCounterClockWise() ? null : this.tank;
            }
        }
    }
}
