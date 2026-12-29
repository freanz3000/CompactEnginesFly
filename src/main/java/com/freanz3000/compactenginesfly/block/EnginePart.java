package com.freanz3000.compactenginesfly.block; //seems to be fully working

import net.minecraft.util.StringRepresentable;

public enum EnginePart implements StringRepresentable {
    CENTER("center"),
    FRONT("front"),
    LEFT("left"),
    RIGHT("right"),
    CORNER("corner");

    private final String name;

    private EnginePart(String name) {
        this.name = name;
    }

    public String getSerializedName() {
        return this.name;
    }
}
