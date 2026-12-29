package com.freanz3000.compactenginesfly.client.sound;

import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.freanz3000.compactenginesfly.registry.ModSounds;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;


public final class EngineSoundManager {
    private static final Map<BlockPos, EngineSoundInstance> ACTIVE = new HashMap();

    private EngineSoundManager() {
    }

    public static void tickEngine(CompactEngineBlockEntity be) {
        if (be.getLevel() != null && be.getLevel().isClientSide()) {
            BlockPos pos = be.getBlockPos();
            boolean shouldPlay = Math.abs(be.getGeneratedSpeed()) > 0.01F && be.getFuelAmount() > 0;
            EngineSoundInstance existing = (EngineSoundInstance)ACTIVE.get(pos);
            if (shouldPlay) {
                if (existing == null || existing.isStopped()) {
                    playOneShot(be, (SoundEvent)ModSounds.GENERATOR_START.get(), 0.95F); //.get fucked
                    EngineSoundInstance loop = new EngineSoundInstance(be);
                    ACTIVE.put(pos.immutable(), loop);
                    Minecraft.getInstance().getSoundManager().play(loop);
                }
            } else if (existing != null) {
                existing.stopSound();
                ACTIVE.remove(pos);
                playOneShot(be, (SoundEvent)ModSounds.GENERATOR_STOP.get(), 0.6F); //.get fucked
            }

        }
    }

    public static void stopEngine(BlockPos pos) {
        EngineSoundInstance sound = ACTIVE.remove(pos);
        if (sound != null) {
            sound.stopSound();
        }
    }

    public static void stopAll() {
        ACTIVE.values().forEach(EngineSoundInstance::stopSound);
        ACTIVE.clear();
    }

    public static void cleanupRemoved() {
        Iterator<Map.Entry<BlockPos, EngineSoundInstance>> it = ACTIVE.entrySet().iterator();

        while(it.hasNext()) {
            if (((EngineSoundInstance)((Map.Entry)it.next()).getValue()).isStopped()) {
                it.remove();
            }
        }

    }

    private static void playOneShot(CompactEngineBlockEntity be, SoundEvent sound, float volume) {
        BlockPos p = be.getBlockPos();
        float var10000;
        switch (be.getEngineType()) {
            case V4 -> var10000 = 0.88F;
            case V8 -> var10000 = 1.0F;
            case V16 -> var10000 = 1.12F;
            default -> throw new MatchException((String)null, (Throwable)null);
        }

        float pitch = var10000;
        if (Minecraft.getInstance().level != null) {
            Minecraft.getInstance().level.playLocalSound((double)p.getX() + (double)0.5F, (double)p.getY() + (double)0.5F, (double)p.getZ() + (double)0.5F, sound, SoundSource.BLOCKS, volume, pitch, false);
        }

    }
}
