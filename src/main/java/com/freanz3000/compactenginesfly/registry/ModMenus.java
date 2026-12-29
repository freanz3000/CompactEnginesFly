package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.menu.EngineMenu;
import com.freanz3000.compactenginesfly.menu.SeatBindMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension; //no neo
import net.neoforged.neoforge.registries.DeferredHolder; //no neo
import net.neoforged.neoforge.registries.DeferredRegister; //no neo

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS;
    public static final DeferredHolder<MenuType<?>, MenuType<EngineMenu>> ENGINE_MENU;
    public static final DeferredHolder<MenuType<?>, MenuType<SeatBindMenu>> SEAT_BIND_MENU;

    static {
        MENUS = DeferredRegister.create(Registries.MENU, "createcompactengines");
        ENGINE_MENU = MENUS.register("engine", () -> IMenuTypeExtension.create(EngineMenu::new));
        SEAT_BIND_MENU = MENUS.register("seat_bind", () -> IMenuTypeExtension.create(SeatBindMenu::new));
    }
}
