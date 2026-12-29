package com.freanz3000.compactenginesfly.compat;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class WheelFlip {
    private static final Identifier FLIPPED_ID = Identifier.fromNamespaceAndPath("bigtires", "flipped");

    private WheelFlip() {
    }

    private static @Nullable DataComponentType<Boolean> type() {
        return (DataComponentType)BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(FLIPPED_ID).orElse((Object)null); //line may be broken
    }

    public static boolean isAvailable() {
        return type() != null;
    }

    public static boolean isFlipped(ItemStack stack) {
        DataComponentType<Boolean> t = type();
        return t != null && !stack.isEmpty() && Boolean.TRUE.equals(stack.get(t));
    }

    public static @Nullable Boolean toggle(ItemStack stack) {
        DataComponentType<Boolean> t = type();
        if (t != null && !stack.isEmpty()) {
            if (Boolean.TRUE.equals(stack.get(t))) {
                stack.remove(t);
                return Boolean.FALSE;
            } else {
                stack.set(t, Boolean.TRUE);
                return Boolean.TRUE;
            }
        } else {
            return null;
        }
    }
}
