package com.freanz3000.compactenginesfly.block.entity; //class fully working

import com.freanz3000.compactenginesfly.CompactEnginesFly;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;

public final class SeatLinkTransmitter {
    private static boolean failed = false;
    private final Object proxy;
    private final LevelAccessor level;
    private final Object handler;
    private volatile boolean alive = true;
    private volatile boolean pressed = false;

    private SeatLinkTransmitter(Object proxy, LevelAccessor level, Object handler) {
        this.proxy = proxy;
        this.level = level;
        this.handler = handler;
    }

    public static SeatLinkTransmitter create(LevelAccessor level, BlockPos pos, ItemStack f1, ItemStack f2) {
        if (!failed && (!f1.isEmpty() || !f2.isEmpty())) {
            try {
                Class<?> freqCls = Class.forName("com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler$Frequency");
                Object a = freqCls.getMethod("of", ItemStack.class).invoke((Object)null, f1);
                Object b = freqCls.getMethod("of", ItemStack.class).invoke((Object)null, f2);
                Class<?> coupleCls = Class.forName("net.createmod.catnip.data.Couple");
                Object key = coupleCls.getMethod("create", Object.class, Object.class).invoke((Object)null, a, b);
                Class<?> linkable = Class.forName("com.simibubi.create.content.redstone.link.IRedstoneLinkable");
                Object handler = Class.forName("com.simibubi.create.Create").getField("REDSTONE_LINK_NETWORK_HANDLER").get((Object)null);
                SeatLinkTransmitter[] self = new SeatLinkTransmitter[1];
                InvocationHandler ih = (p, m, args) -> {
                    Object var10000;
                    switch (m.getName()) {
                        case "getTransmittedStrength" -> var10000 = self[0].pressed ? 15 : 0;
                        case "isListening" -> var10000 = false;
                        case "isAlive" -> var10000 = self[0].alive;
                        case "getNetworkKey" -> var10000 = key;
                        case "getLocation" -> var10000 = pos;
                        case "hashCode" -> var10000 = System.identityHashCode(p);
                        case "equals" -> var10000 = p == args[0];
                        case "toString" -> var10000 = "SeatLinkTransmitter@" + String.valueOf(pos);
                        default -> var10000 = null;
                    }

                    return var10000;
                };
                Object proxy = Proxy.newProxyInstance(linkable.getClassLoader(), new Class[]{linkable}, ih);
                self[0] = new SeatLinkTransmitter(proxy, level, handler);
                self[0].call("addToNetwork");
                return self[0];
            } catch (Throwable t) {
                failed = true;
                CompactEnginesFly.LOGGER.warn("Racing seat: Create redstone link API not reachable, using side redstone only", t);
                return null;
            }
        } else {
            return null;
        }
    }

    public void setPressed(boolean value) {
        if (this.pressed != value) {
            this.pressed = value;
            this.call("updateNetworkOf");
        }
    }

    public void remove() {
        this.alive = false;
        this.pressed = false;
        this.call("removeFromNetwork");
    }

    private void call(String name) {
        try {
            for(Method m : this.handler.getClass().getMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == 2) {
                    m.invoke(this.handler, this.level, this.proxy);
                    return;
                }
            }
        } catch (Throwable t) {
            failed = true;
            CompactEnginesFly.LOGGER.warn("Racing seat link call failed: " + name, t);
        }

    }
}
