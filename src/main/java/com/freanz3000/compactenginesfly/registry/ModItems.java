package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.item.IntercoolerItem;
import com.freanz3000.compactenginesfly.item.MechanicWrenchItem;
import com.zurrtum.create.content.fluids.tank.FluidTankItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.function.Function;

public final class ModItems {
    private static final String MOD_ID = "createcompactengines";

    public static final RegistryEntry<Item> V4_ENGINE = register("v4_engine",
            properties -> new BlockItem((Block) ModBlocks.V4_ENGINE.get(), properties), Item.Properties::new);
    public static final RegistryEntry<Item> V8_ENGINE = register("v8_engine",
            properties -> new BlockItem((Block) ModBlocks.V8_ENGINE.get(), properties), Item.Properties::new);
    public static final RegistryEntry<Item> V16_ENGINE = register("v16_engine",
            properties -> new BlockItem((Block) ModBlocks.V16_ENGINE.get(), properties), Item.Properties::new);
    public static final RegistryEntry<Item> BRASS_FLUID_TANK = register("brass_fluid_tank",
            properties -> new FluidTankItem((Block) ModBlocks.BRASS_FLUID_TANK.get(), properties), Item.Properties::new);
    public static final RegistryEntry<Item> BUGGY_SUSPENSION = register("buggy_suspension",
            properties -> new BlockItem((Block) ModBlocks.BUGGY_SUSPENSION.get(), properties), Item.Properties::new);
    public static final RegistryEntry<Item> RACING_BUCKET_SEAT = register("racing_bucket_seat",
            properties -> new BlockItem((Block) ModBlocks.RACING_BUCKET_SEAT.get(), properties), Item.Properties::new);
    public static final RegistryEntry<Item> INTERCOOLER = register("intercooler",
            IntercoolerItem::new, () -> new Item.Properties().stacksTo(1));
    public static final RegistryEntry<Item> MECHANIC_WRENCH = register("mechanic_wrench",
            MechanicWrenchItem::new, () -> new Item.Properties().stacksTo(1));

    private static RegistryEntry<Item> register(
            String name,
            Function<Item.Properties, ? extends Item> factory,
            java.util.function.Supplier<Item.Properties> propertiesFactory
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        Item.Properties properties = propertiesFactory.get();

        // 26.3 requires the item id before Item/BlockItem construction.
        properties.setId(key);

        Item item = factory.apply(properties);
        return new RegistryEntry<>(id, Registry.register(BuiltInRegistries.ITEM, id, item));
    }

    private ModItems() {}
}
