package com.freanz3000.compactenginesfly.block.entity;

import com.freanz3000.compactenginesfly.compat.WheelFlip;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class BuggySuspensionBlockEntity extends KineticBlockEntity {
    private float clearance = 0.55F;
    private float stiffness = 0.45F;
    private float grip = 0.65F;
    private int selected = 0;
    private ItemStack wheel;
    private float wheelAngle;
    private float lastRenderTime;
    private double extension;
    private double lastExtension;
    private double touchingFriction;
    private boolean liftedUp;
    private double chasingYaw;
    private double lastChasingYaw;
    private int clientSteeringSignal;
    private int clientSteeringSignalLeft;
    private int clientSteeringSignalRight;
    private int lastServerSteeringSignal;
    private int lastServerSteeringSignalLeft;
    private int lastServerSteeringSignalRight;
    private static final String[] NAMES = new String[]{"Clearance", "Stiffness", "Grip"};
    private static final double MAX_EXTENSION = 0.65;
    private static final double DEFAULT_RADIUS = (double)0.5F;

    public BuggySuspensionBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModBlockEntities.BUGGY_SUSPENSION.get(), pos, state);
        this.wheel = ItemStack.EMPTY;
        this.wheelAngle = 0.0F;
        this.lastRenderTime = Float.NaN;
        this.extension = (double)0.5F;
        this.lastExtension = (double)0.5F;
        this.touchingFriction = (double)1.0F;
        this.liftedUp = false;
        this.chasingYaw = (double)0.0F;
        this.lastChasingYaw = (double)0.0F;
        this.clientSteeringSignal = 0;
        this.clientSteeringSignalLeft = 0;
        this.clientSteeringSignalRight = 0;
        this.lastServerSteeringSignal = 0;
        this.lastServerSteeringSignalLeft = 0;
        this.lastServerSteeringSignalRight = 0;
        this.lastExtension = this.extension = (double)0.5F;
    }

    private float getWheelRadius() {
        return this.wheel.isEmpty() ? 0.5F : 0.5F;
    }

    protected int getSteeringSignal() {
        if (this.level == null) {
            return 0;
        } else if (this.level.isClientSide()) {
            return this.clientSteeringSignal;
        } else {
            Direction facing = (Direction)this.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
            Direction d1 = facing.getClockWise();
            Direction d2 = facing.getCounterClockWise();
            BlockPos pos = this.getBlockPos();
            int signalLeft = this.level.getSignal(pos.relative(d1), d1);
            int signalRight = this.level.getSignal(pos.relative(d2), d2);
            int signal = signalLeft - signalRight;
            boolean changed = signal != this.lastServerSteeringSignal || signalLeft != this.lastServerSteeringSignalLeft || signalRight != this.lastServerSteeringSignalRight;
            this.lastServerSteeringSignal = signal;
            this.lastServerSteeringSignalLeft = signalLeft;
            this.lastServerSteeringSignalRight = signalRight;
            if (changed) {
                this.sendData();
            }

            return signal;
        }
    }

    protected double computeYaw() {
        int signal = this.getSteeringSignal();
        return signal == 0 ? (double)0.0F : (double)(-signal) / (double)15.0F * Math.PI / (double)4.0F * 0.6666666666666666;
    }

    public double getLerpedYaw(float partialTick) {
        return Mth.lerp((double)partialTick, this.lastChasingYaw, this.chasingYaw);
    }

    public double getChasingYaw() {
        return this.chasingYaw;
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(this.worldPosition).inflate(2.8, 2.2, 2.8);
    }

    public void tick() {
        super.tick();
        if (this.level != null) {
            this.lastChasingYaw = this.chasingYaw;
            this.chasingYaw = Mth.lerp(0.4, this.chasingYaw, this.computeYaw());
            if (this.level.isClientSide()) {
                this.lastExtension = this.extension;
                this.extension = Mth.lerp(0.15, this.extension, (double)0.5F + ((double)this.clearance - (double)0.5F) * 0.3);
            }

        }
    }

    public ItemStack getWheel() {
        return this.wheel;
    }

    public void setWheel(ItemStack stack) {
        this.wheel = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        this.setChanged();
        this.sync();
    }

    public @Nullable Boolean flipWheel() {
        if (this.wheel.isEmpty()) {
            return null;
        } else {
            Boolean now = WheelFlip.toggle(this.wheel);
            if (now != null) {
                this.setChanged();
                this.sync();
            }

            return now;
        }
    }

    public boolean isWheelFlipped() {
        return WheelFlip.isFlipped(this.wheel);
    }

    public float advanceWheelAngle(float time) {
        float speed = this.getSpeed();
        if (!Float.isNaN(this.lastRenderTime)) {
            float dt = time - this.lastRenderTime;
            if (dt > 0.0F && dt < 40.0F && speed != 0.0F) {
                Direction facing = (Direction)this.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
                float dir = facing.getAxisDirection() == AxisDirection.POSITIVE ? 1.0F : -1.0F;
                this.wheelAngle = (this.wheelAngle + speed * 0.3F * dt * dir) % 360.0F;
            }
        }

        this.lastRenderTime = time;
        return this.wheelAngle;
    }

    public int getSelected() {
        return this.selected;
    }

    public void cycleSelected() {
        this.selected = (this.selected + 1) % 3;
        this.setChanged();
        this.sync();
    }

    public void stepSelected() {
        float var10000;
        switch (this.selected) {
            case 0 -> var10000 = this.clearance;
            case 1 -> var10000 = this.stiffness;
            default -> var10000 = this.grip;
        }

        float v = var10000;
        v = v >= 0.95F ? 0.0F : (float)Math.round((v + 0.1F) * 10.0F) / 10.0F;
        switch (this.selected) {
            case 0 -> this.setClearance(v);
            case 1 -> this.setStiffness(v);
            default -> this.setGrip(v);
        }

    }

    public Component describe() {
        int sig = this.level != null && this.level.isClientSide() ? this.clientSteeringSignal : this.lastServerSteeringSignal;
        return Component.literal(String.format("Buggy Suspension [%s]  Clearance %d%%  Stiffness %d%%  Grip %d%%\nSteering signal: %d", NAMES[this.selected], Math.round(this.clearance * 100.0F), Math.round(this.stiffness * 100.0F), Math.round(this.grip * 100.0F), sig));
    }

    public float getClearance() {
        return this.clearance;
    }

    public void setClearance(float v) {
        this.clearance = Math.clamp(v, 0.0F, 1.0F);
        this.setChanged();
        this.sync();
    }

    public float getStiffness() {
        return this.stiffness;
    }

    public void setStiffness(float v) {
        this.stiffness = Math.clamp(v, 0.0F, 1.0F);
        this.setChanged();
        this.sync();
    }

    public float getGrip() {
        return this.grip;
    }

    public void setGrip(float v) {
        this.grip = Math.clamp(v, 0.0F, 1.0F);
        this.setChanged();
        this.sync();
    }

    public double getExtension() {
        return this.extension;
    }

    public double getLerpedExtension(float partialTick) {
        return Mth.lerp((double)partialTick, this.lastExtension, this.extension);
    }

    /** Compatibility method: this build has no Sable integration. */
    public boolean isSablePresent() {
        return false;
    }

    private void sync() {
        if (this.level != null && !this.level.isClientSide()) {
            this.sendData();
        }

    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putFloat("Clearance", this.clearance);
        view.putFloat("Stiffness", this.stiffness);
        view.putFloat("Grip", this.grip);
        view.putInt("Selected", this.selected);
        view.putDouble("Extension", this.extension);
        if (!this.wheel.isEmpty()) {
            view.store("Wheel", ItemStack.CODEC, this.wheel);
        }
        if (clientPacket) {
            view.putInt("SteeringSignalStrength", this.lastServerSteeringSignal);
            view.putInt("SteeringSignalStrengthLeft", this.lastServerSteeringSignalLeft);
            view.putInt("SteeringSignalStrengthRight", this.lastServerSteeringSignalRight);
        }
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.clearance = view.getFloatOr("Clearance", 0.55F);
        this.stiffness = view.getFloatOr("Stiffness", 0.45F);
        this.grip = view.getFloatOr("Grip", 0.65F);
        this.selected = view.getIntOr("Selected", 0) % 3;
        this.extension = view.getDoubleOr("Extension", 0.5F);
        this.lastExtension = this.extension;
        this.wheel = view.read("Wheel", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (clientPacket) {
            this.clientSteeringSignal = view.getIntOr("SteeringSignalStrength", 0);
            this.clientSteeringSignalLeft = view.getIntOr("SteeringSignalStrengthLeft", 0);
            this.clientSteeringSignalRight = view.getIntOr("SteeringSignalStrengthRight", 0);
        }
    }

}
