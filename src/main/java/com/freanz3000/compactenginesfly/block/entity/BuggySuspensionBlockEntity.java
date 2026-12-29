package com.freanz3000.compactenginesfly.block.entity; //shit needs to go all the create aeronautics stuff and sable out

import com.freanz3000.compactenginesfly.compat.WheelFlip;
import com.freanz3000.compactenginesfly.registry.ModBlockEntities;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.api.math.OrientedBoundingBox3d;
import dev.ryanhcode.sable.api.physics.force.ForceTotal;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.physics.mass.MassData;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.ClipContextExtension;
import dev.ryanhcode.sable.physics.config.block_properties.PhysicsBlockPropertyHelper;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class BuggySuspensionBlockEntity extends KineticBlockEntity implements BlockEntitySubLevelActor {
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
    private final Vector3d queuedForcePos;
    private final Vector3d queuedForce;
    private final ForceTotal forceTotal;
    private static final String[] NAMES = new String[]{"Clearance", "Stiffness", "Grip"};
    private static final double MAX_EXTENSION = 0.65;
    private static final double DEFAULT_RADIUS = (double)0.5F;
    private final boolean sablePresent;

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
        this.queuedForcePos = new Vector3d();
        this.queuedForce = new Vector3d();
        this.forceTotal = new ForceTotal();
        this.sablePresent = FabricLoader.getInstance().isModLoaded("sable");
        this.lastExtension = this.extension = (double)0.5F;
    }

    public void sable$physicsTick(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep) {
        if (this.sablePresent && this.level != null) {
            float radius = this.getWheelRadius();
            Direction facing = (Direction)this.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
            double hubOff = (double)1.40625F;
            Vec3 hubCenter = this.getBlockPos().getCenter().add((double)facing.getStepX() * hubOff, (double)0.0F, (double)facing.getStepZ() * hubOff);
            this.queuedForcePos.set(hubCenter.x, hubCenter.y, hubCenter.z);
            MassData massData = subLevel.getMassTracker();
            double normalMass = (double)1.0F / massData.getInverseNormalMass(this.queuedForcePos, OrientedBoundingBox3d.UP);
            double effectiveStrength = (double)2.0F + (double)this.stiffness * (double)18.0F;
            double normalMassScaling = Math.min(normalMass / effectiveStrength, (double)1.0F) * (double)10.0F;
            double strengthMul = effectiveStrength * normalMassScaling * (double)2.0F;
            double springStrength = effectiveStrength * normalMassScaling * (double)40.0F;
            double dampingStrength = effectiveStrength * normalMassScaling;
            double restLength = 0.35 + (double)this.clearance * 0.3;
            Pose3d pose = subLevel.logicalPose();
            Direction.Axis axis = facing.getAxis();
            Vec3i sideNormal = Direction.get(AxisDirection.POSITIVE, axis).getNormal();
            Vector3dc sideD = this.getRotatedWheelAxis(sideNormal);
            Vec3i downish = new Vec3i(sideNormal.getZ(), 0, sideNormal.getX());
            Vector3dc normalD = this.getRotatedWheelAxis(downish);
            TerrainCastResult cast = this.computeMaxExtensionToTerrain(normalD, pose, hubCenter);
            double maxExtension = cast.maxExtension();
            this.extension = Mth.lerp((double)1.0F, this.extension, maxExtension);
            if (maxExtension > 0.65 + (double)radius + (double)0.25F) {
                this.extension = 0.65;
            } else {
                double distance = 0.10833333333333334 + this.extension;
                double springLength = Mth.clamp(distance - (double)radius, (double)0.0F, 0.65);
                Vector3d velocity = Sable.HELPER.getVelocity(this.level, JOMLConversion.toJOML(hubCenter));
                Vector3d localVelocity = pose.transformNormalInverse(velocity);
                double dampingForce = -localVelocity.y * dampingStrength;
                double springForce = ((restLength - springLength) * springStrength + dampingForce) * timeStep;
                Vec3i rayHitNormal = cast.normal().getNormal();
                Vec3 localForce = new Vec3(springForce * (double)rayHitNormal.getX(), springForce * (double)rayHitNormal.getY(), springForce * (double)rayHitNormal.getZ());
                if (cast.subLevel() != null) {
                    localForce = cast.subLevel().logicalPose().transformNormal(localForce);
                }

                localForce = pose.transformNormalInverse(localForce);
                this.queuedForce.set(localForce.x, localForce.y, localForce.z);
                if (cast.minInteractingBlock() != null) {
                    double surfaceFric = PhysicsBlockPropertyHelper.getFriction(this.level.getBlockState(cast.minInteractingBlock()));
                    this.touchingFriction = fudgeFriction(surfaceFric);
                } else {
                    this.touchingFriction = (double)1.0F;
                }

                this.touchingFriction = Math.max(this.touchingFriction * (0.4 + (double)this.grip * 0.6), 0.05);
                double surfaceBraking = Math.min(this.touchingFriction, (double)1.0F);
                float kineticSpeed = facing.getAxis() == Axis.X ? this.getSpeed() : -this.getSpeed();
                this.queuedForce.fma(localVelocity.dot(normalD) * -0.075 * surfaceBraking * strengthMul * timeStep + (double)kineticSpeed * surfaceBraking * (double)1.75F * timeStep, normalD);
                this.queuedForce.fma(localVelocity.dot(sideD) * -0.6 * this.touchingFriction * strengthMul * timeStep, sideD);
                this.forceTotal.applyImpulseAtPoint(subLevel, this.queuedForcePos, this.queuedForce);
                handle.applyForcesAndReset(this.forceTotal);
            }
        }
    }

    private static double fudgeFriction(double realValue) {
        return realValue < (double)1.0F ? 0.1 + 0.9 * realValue : realValue;
    }

    private float getWheelRadius() {
        return this.wheel.isEmpty() ? 0.5F : 0.5F;
    }

    private Vector3dc getRotatedWheelAxis(Vec3i normal) {
        Vector3d v = new Vector3d((double)normal.getX(), (double)normal.getY(), (double)normal.getZ());
        v.rotateY((double)((float)this.chasingYaw));
        return v;
    }

    private TerrainCastResult computeMaxExtensionToTerrain(Vector3dc normalD, Pose3dc pose, Vec3 hubCenter) {
        double minExtension = (double)5.0F;
        Direction minNormal = Direction.UP;
        SubLevel minHitSubLevel = null;
        BlockPos minInteractingBlock = null;

        for(int i = -1; i <= 1; ++i) {
            Vec3 localPosO = hubCenter.add(JOMLConversion.toMojang(normalD).scale((double)i));
            ClipContext clipContext = new ClipContext(localPosO, localPosO.subtract((double)0.0F, (double)5.0F, (double)0.0F), Block.COLLIDER, Fluid.NONE, CollisionContext.empty());
            ((ClipContextExtension)clipContext).sable$setIgnoredSubLevel(Sable.HELPER.getContaining(this));
            BlockHitResult clipResult = this.level.clip(clipContext);
            if (clipResult.getType() != Type.MISS) {
                SubLevel hitSubLevel = Sable.HELPER.getContaining(this.level, clipResult.getLocation());
                Vec3 globalHit = clipResult.getLocation();
                if (hitSubLevel != null) {
                    globalHit = hitSubLevel.logicalPose().transformPosition(globalHit);
                }

                Vec3 localHitPos = pose.transformPositionInverse(globalHit);
                if (!(localHitPos.y > hubCenter.y) && !(localPosO.distanceTo(localHitPos) < 0.05)) {
                    double dist = hubCenter.y - localHitPos.y;
                    if (!(dist <= 1.0E-5)) {
                        Direction dir = clipResult.getDirection();
                        Vector3d hitNormal = new Vector3d((double)dir.getStepX(), (double)dir.getStepY(), (double)dir.getStepZ());
                        if (hitSubLevel != null) {
                            hitSubLevel.logicalPose().transformNormal(hitNormal);
                        }

                        pose.transformNormalInverse(hitNormal);
                        if (!(hitNormal.dot((double)0.0F, (double)1.0F, (double)0.0F) < (double)0.5F)) {
                            minExtension = Math.min(minExtension, dist);
                            minNormal = dir;
                            minHitSubLevel = hitSubLevel;
                            minInteractingBlock = clipResult.getBlockPos();
                        }
                    }
                }
            }
        }

        return new TerrainCastResult(minExtension, minNormal, minHitSubLevel, minInteractingBlock);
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
                if (!this.sablePresent) {
                    this.extension = Mth.lerp(0.15, this.extension, (double)0.5F + ((double)this.clearance - (double)0.5F) * 0.3);
                }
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
        String physicsNote = this.sablePresent ? String.format("§aSable physics + steering (signal %d)", sig) : "§7Visual only — install Sable for real ground collision + steering";
        return Component.literal(String.format("Buggy Suspension [%s]  Clearance %d%%  Stiffness %d%%  Grip %d%%\n%s", NAMES[this.selected], Math.round(this.clearance * 100.0F), Math.round(this.stiffness * 100.0F), Math.round(this.grip * 100.0F), physicsNote));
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

    public boolean isSablePresent() {
        return this.sablePresent;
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


    private static record TerrainCastResult(double maxExtension, Direction normal, SubLevel subLevel, BlockPos minInteractingBlock) {
    }
}
