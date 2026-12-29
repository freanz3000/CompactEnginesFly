package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.item.IntercoolerItem;
import com.freanz3000.compactenginesfly.item.MechanicWrenchItem;
import com.zurrtum.create.content.fluids.tank.FluidTankItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModItems {
    private static final String MOD_ID = "createcompactengines";
    public static final RegistryEntry<Item> V4_ENGINE = register("v4_engine", new BlockItem((Block) ModBlocks.V4_ENGINE.get(), new Item.Properties()));
    public static final RegistryEntry<Item> V8_ENGINE = register("v8_engine", new BlockItem((Block) ModBlocks.V8_ENGINE.get(), new Item.Properties()));
    public static final RegistryEntry<Item> V16_ENGINE = register("v16_engine", new BlockItem((Block) ModBlocks.V16_ENGINE.get(), new Item.Properties()));
    public static final RegistryEntry<Item> BRASS_FLUID_TANK = register("brass_fluid_tank", new FluidTankItem((Block) ModBlocks.BRASS_FLUID_TANK.get(), new Item.Properties()));
    public static final RegistryEntry<Item> BUGGY_SUSPENSION = register("buggy_suspension", new BlockItem((Block) ModBlocks.BUGGY_SUSPENSION.get(), new Item.Properties()));
    public static final RegistryEntry<Item> RACING_BUCKET_SEAT = register("racing_bucket_seat", new BlockItem((Block) ModBlocks.RACING_BUCKET_SEAT.get(), new Item.Properties()));
    public static final RegistryEntry<Item> INTERCOOLER = register("intercooler", new IntercoolerItem(new Item.Properties().stacksTo(1)));
    public static final RegistryEntry<Item> MECHANIC_WRENCH = register("mechanic_wrench", new MechanicWrenchItem(new Item.Properties().stacksTo(1)));

    private static RegistryEntry<Item> register(String name, Item item) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        return new RegistryEntry<>(id, Registry.register(BuiltInRegistries.ITEM, id, item));
    }
    private ModItems() {}
}
