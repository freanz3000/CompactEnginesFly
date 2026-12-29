package com.freanz3000.compactenginesfly.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class ModCreativeTabs {
    public static final RegistryEntry<CreativeModeTab> MAIN_TAB;
    static {
        Identifier id = Identifier.fromNamespaceAndPath("createcompactengines", "main");
        CreativeModeTab tab = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup.createcompactengines"))
            .icon(() -> new ItemStack(ModItems.V8_ENGINE.get()))
            .displayItems((params, output) -> {
                output.accept((ItemLike) ModItems.V4_ENGINE.get());
                output.accept((ItemLike) ModItems.V8_ENGINE.get());
                output.accept((ItemLike) ModItems.V16_ENGINE.get());
                output.accept((ItemLike) ModItems.BRASS_FLUID_TANK.get());
                output.accept((ItemLike) ModItems.INTERCOOLER.get());
                output.accept((ItemLike) ModItems.MECHANIC_WRENCH.get());
                output.accept((ItemLike) ModItems.BUGGY_SUSPENSION.get());
                output.accept((ItemLike) ModItems.RACING_BUCKET_SEAT.get());
            }).build();
        MAIN_TAB = new RegistryEntry<>(id, Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab));
    }
    private ModCreativeTabs() {}
}
