package com.freanz3000.compactenginesfly.block; //class fully working

import net.minecraft.util.StringRepresentable;

public enum EngineType implements StringRepresentable {
    V4(1, 1.0F, 1000),
    V8(2, 1.75F, 1000),
    V16(3, 2.5F, 1000);

    public final int powerMultiplier;
    public final float fuelMultiplier;
    public final int tankCapacity;

    private EngineType(int powerMultiplier, float fuelMultiplier, int tankCapacity) {
        this.powerMultiplier = powerMultiplier;
        this.fuelMultiplier = fuelMultiplier;
        this.tankCapacity = tankCapacity;
    }

    public String getSerializedName() {
        return this.name().toLowerCase();
    }
}
