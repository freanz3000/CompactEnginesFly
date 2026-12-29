package com.freanz3000.compactenginesfly.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder; //no neo
import net.neoforged.neoforge.registries.DeferredRegister; //no neo

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS;
    public static final DeferredHolder<SoundEvent, SoundEvent> ENGINE_LOOP;
    public static final DeferredHolder<SoundEvent, SoundEvent> ENGINE_START;
    public static final DeferredHolder<SoundEvent, SoundEvent> ENGINE_STOP;
    public static final DeferredHolder<SoundEvent, SoundEvent> GENERATOR_IDLE;
    public static final DeferredHolder<SoundEvent, SoundEvent> GENERATOR_LOAD;
    public static final DeferredHolder<SoundEvent, SoundEvent> GENERATOR_START;
    public static final DeferredHolder<SoundEvent, SoundEvent> GENERATOR_STOP;

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("createcompactengines", name)));
    }

    static {
        SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "createcompactengines");
        ENGINE_LOOP = register("engine_loop");
        ENGINE_START = register("engine_start");
        ENGINE_STOP = register("engine_stop");
        GENERATOR_IDLE = register("generator_idle");
        GENERATOR_LOAD = register("generator_load");
        GENERATOR_START = register("generator_start");
        GENERATOR_STOP = register("generator_stop");
    }
}
