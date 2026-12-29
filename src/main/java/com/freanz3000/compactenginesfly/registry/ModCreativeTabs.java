package com.freanz3000.compactenginesfly.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder; //no neo
import net.neoforged.neoforge.registries.DeferredRegister; //no neo

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS;
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB;

    static {
        CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "createcompactengines");
        MAIN_TAB = CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.createcompactengines")).icon(() -> new ItemStack((ItemLike)ModItems.V8_ENGINE.get())).displayItems((params, output) -> {
            output.accept((ItemLike)ModItems.V4_ENGINE.get());
            output.accept((ItemLike)ModItems.V8_ENGINE.get());
            output.accept((ItemLike)ModItems.V16_ENGINE.get());
            output.accept((ItemLike)ModItems.BRASS_FLUID_TANK.get());
            output.accept((ItemLike)ModItems.INTERCOOLER.get());
            output.accept((ItemLike)ModItems.MECHANIC_WRENCH.get());
            output.accept((ItemLike)ModItems.BUGGY_SUSPENSION.get());
            output.accept((ItemLike)ModItems.RACING_BUCKET_SEAT.get());
        }).build());
    }
}
