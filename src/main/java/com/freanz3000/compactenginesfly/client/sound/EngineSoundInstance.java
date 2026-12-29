package com.freanz3000.compactenginesfly.client.sound;

import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.freanz3000.compactenginesfly.registry.ModSounds;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation; //somehow unused
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class EngineSoundInstance extends AbstractTickableSoundInstance {
    private final CompactEngineBlockEntity engine;
    private float targetVolume = 0.0F;

    public EngineSoundInstance(CompactEngineBlockEntity engine) {
        super((SoundEvent)ModSounds.GENERATOR_LOAD.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom()); // .get fucked again
        this.engine = engine;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.pitch = 1.0F;
        Vec3 pos = Vec3.atCenterOf(engine.getBlockPos());
        this.x = pos.x;
        this.y = pos.y;
        this.z = pos.z;
        this.attenuation = Attenuation.LINEAR;
        this.relative = false;
    }

    public void tick() {
        if (!this.engine.isRemoved() && this.engine.getLevel() != null) {
            Vec3 pos = Vec3.atCenterOf(this.engine.getBlockPos());
            this.x = pos.x;
            this.y = pos.y;
            this.z = pos.z;
            float speed = Math.abs(this.engine.getGeneratedSpeed());
            boolean running = speed > 0.01F && this.engine.getFuelAmount() > 0;
            float load = Mth.clamp(speed / 80.0F, 0.35F, 1.0F);
            this.targetVolume = running ? 0.45F + 0.4F * load : 0.0F;
            this.volume = Mth.lerp(0.1F, this.volume, this.targetVolume);
            if (this.volume < 0.015F && !running) {
                this.stop();
            } else {
                float var10000;
                switch (this.engine.getEngineType()) {
                    case V4 -> var10000 = 0.82F;
                    case V8 -> var10000 = 1.0F;
                    case V16 -> var10000 = 1.18F;
                    default -> throw new MatchException((String)null, (Throwable)null);
                }

                float typePitch = var10000;
                float rpmFactor = Mth.clamp(speed / 64.0F, 0.6F, 1.35F);
                this.pitch = typePitch * (0.9F + 0.12F * rpmFactor);
            }
        } else {
            this.stop();
        }
    }

    public void stopSound() {
        this.stop();
    }

    public boolean isSameEngine(CompactEngineBlockEntity other) {
        return this.engine == other;
    }
}
