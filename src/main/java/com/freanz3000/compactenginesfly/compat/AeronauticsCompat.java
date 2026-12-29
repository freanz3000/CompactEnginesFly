package com.freanz3000.compactenginesfly.compat;

import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AeronauticsCompat {
    private static final Logger LOGGER = LoggerFactory.getLogger("CreateCompactEngines/AeronauticsCompat");
    public static final boolean LOADED = FabricLoader.getInstance().isModLoaded("createaeronautics") || FabricLoader.getInstance().isModLoaded("simulated") || FabricLoader.getInstance().isModLoaded("create_aeronautics");

    private AeronauticsCompat() {
    }

    public static void tryClaimControl(Player player, BlockPos seatPos, Level level) {
        if (LOADED && !level.isClientSide()) {
            try {
                if (tryActivateNearbyTypewriter(player, seatPos, level)) {
                    LOGGER.debug("Activated nearby Linked Typewriter for player {}", player.getName().getString());
                    return;
                }

                if (tryCreateStyleControl(player, seatPos, level)) {
                    LOGGER.debug("Used Create-style startControlling for player {}", player.getName().getString());
                    return;
                }

                LOGGER.debug("No control claim method succeeded – seat works as normal Create seat");
            } catch (Throwable t) {
                LOGGER.warn("Aeronautics control claim failed (soft dep): {}", t.toString());
            }

        }
    }

    private static boolean tryActivateNearbyTypewriter(Player player, BlockPos seatPos, Level level) {
        int radius = 8;

        for(BlockPos pos : BlockPos.betweenClosed(seatPos.offset(-radius, -2, -radius), seatPos.offset(radius, 2, radius))) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                String className = be.getClass().getName().toLowerCase();
                if ((className.contains("typewriter") || className.contains("linkedtypewriter")) && invokeAny(be, player, "tryStartControlling", "enterControlMode", "startControlling", "setControllingPlayer", "activate", "use")) {
                    return true;
                }
            }
        }

        return false;
    }

    private static boolean tryCreateStyleControl(Player player, BlockPos seatPos, Level level) {
        return false;
    }

    private static boolean invokeAny(Object target, Player player, String... methodNames) {
        for(String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name, Player.class);
                m.invoke(target, player);
                return true;
            } catch (NoSuchMethodException var10) {
            } catch (Throwable var11) {
            }

            try {
                Method m = target.getClass().getMethod(name, UUID.class);
                m.invoke(target, player.getUUID());
                return true;
            } catch (NoSuchMethodException var8) {
            } catch (Throwable var9) {
            }
        }

        return false;
    }

    public static boolean isOnSimulatedContraption(BlockEntity be) {
        return LOADED && be != null ? false : false;
    }
}
