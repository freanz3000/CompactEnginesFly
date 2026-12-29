package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.menu.EngineMenu;
import com.freanz3000.compactenginesfly.menu.SeatBindMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import com.freanz3000.compactenginesfly.block.entity.CompactEngineBlockEntity;
import com.freanz3000.compactenginesfly.block.entity.RacingBucketSeatBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    private static final String MOD_ID = "createcompactengines";
    public static final RegistryEntry<MenuType<EngineMenu>> ENGINE_MENU = register("engine", new ExtendedMenuType<>((id, inv, pos) -> new EngineMenu(id, inv, (CompactEngineBlockEntity) inv.player.level().getBlockEntity(pos)), BlockPos.STREAM_CODEC));
    public static final RegistryEntry<MenuType<SeatBindMenu>> SEAT_BIND_MENU = register("seat_bind", new ExtendedMenuType<>((id, inv, pos) -> new SeatBindMenu(id, inv, (RacingBucketSeatBlockEntity) inv.player.level().getBlockEntity(pos)), BlockPos.STREAM_CODEC));

    private static <T extends net.minecraft.world.inventory.AbstractContainerMenu> RegistryEntry<MenuType<T>> register(String name, MenuType<T> type) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        return new RegistryEntry<>(id, Registry.register(BuiltInRegistries.MENU, id, type));
    }
    private ModMenus() {}
}
