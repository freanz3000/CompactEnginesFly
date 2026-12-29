package com.freanz3000.compactenginesfly.registry;

import net.minecraft.resources.Identifier;

/** Small replacement for NeoForge's DeferredHolder/DeferredBlock API. */
public record RegistryEntry<T>(Identifier id, T value) {
    public T get() { return value; }
    public Identifier getId() { return id; }
}
