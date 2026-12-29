package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.menu.EngineMenu;
import com.freanz3000.compactenginesfly.menu.SeatBindMenu;
import net.fabricmc.fabric.api.screenhandler.v1.FabricMenuType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    private static final String MOD_ID = "createcompactengines";
    public static final RegistryEntry<MenuType<EngineMenu>> ENGINE_MENU = register("engine", FabricMenuType.create(EngineMenu::new));
    public static final RegistryEntry<MenuType<SeatBindMenu>> SEAT_BIND_MENU = register("seat_bind", FabricMenuType.create(SeatBindMenu::new));

    private static <T extends net.minecraft.world.inventory.AbstractContainerMenu> RegistryEntry<MenuType<T>> register(String name, MenuType<T> type) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        return new RegistryEntry<>(id, BuiltInRegistries.MENU.register(id, type));
    }
    private ModMenus() {}
}
