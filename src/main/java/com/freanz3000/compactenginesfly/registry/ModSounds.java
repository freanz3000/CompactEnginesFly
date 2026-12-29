package com.freanz3000.compactenginesfly.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    public static final RegistryEntry<SoundEvent> ENGINE_LOOP = register("engine_loop");
    public static final RegistryEntry<SoundEvent> ENGINE_START = register("engine_start");
    public static final RegistryEntry<SoundEvent> ENGINE_STOP = register("engine_stop");
    public static final RegistryEntry<SoundEvent> GENERATOR_IDLE = register("generator_idle");
    public static final RegistryEntry<SoundEvent> GENERATOR_LOAD = register("generator_load");
    public static final RegistryEntry<SoundEvent> GENERATOR_START = register("generator_start");
    public static final RegistryEntry<SoundEvent> GENERATOR_STOP = register("generator_stop");
    private static RegistryEntry<SoundEvent> register(String name) {
        Identifier id = Identifier.fromNamespaceAndPath("createcompactengines", name);
        return new RegistryEntry<>(id, Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id)));
    }
    private ModSounds() {}
}
