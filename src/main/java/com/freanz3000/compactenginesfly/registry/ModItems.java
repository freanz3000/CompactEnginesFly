package com.freanz3000.compactenginesfly.registry;

import com.freanz3000.compactenginesfly.item.IntercoolerItem;
import com.freanz3000.compactenginesfly.item.MechanicWrenchItem;
import com.zurrtum.create.content.fluids.tank.FluidTankItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem; //no neo
import net.neoforged.neoforge.registries.DeferredRegister; //no neo

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("createcompactengines");
    public static final DeferredItem<BlockItem> V4_ENGINE;
    public static final DeferredItem<BlockItem> V8_ENGINE;
    public static final DeferredItem<BlockItem> V16_ENGINE;
    public static final DeferredItem<BlockItem> BRASS_FLUID_TANK;
    public static final DeferredItem<BlockItem> BUGGY_SUSPENSION;
    public static final DeferredItem<BlockItem> RACING_BUCKET_SEAT;
    public static final DeferredItem<Item> INTERCOOLER;
    public static final DeferredItem<Item> MECHANIC_WRENCH;

    static {
        V4_ENGINE = ITEMS.register("v4_engine", () -> new BlockItem((Block)ModBlocks.V4_ENGINE.get(), new Item.Properties()));
        V8_ENGINE = ITEMS.register("v8_engine", () -> new BlockItem((Block)ModBlocks.V8_ENGINE.get(), new Item.Properties()));
        V16_ENGINE = ITEMS.register("v16_engine", () -> new BlockItem((Block)ModBlocks.V16_ENGINE.get(), new Item.Properties()));
        BRASS_FLUID_TANK = ITEMS.register("brass_fluid_tank", () -> new FluidTankItem((Block)ModBlocks.BRASS_FLUID_TANK.get(), new Item.Properties()));
        BUGGY_SUSPENSION = ITEMS.register("buggy_suspension", () -> new BlockItem((Block)ModBlocks.BUGGY_SUSPENSION.get(), new Item.Properties()));
        RACING_BUCKET_SEAT = ITEMS.register("racing_bucket_seat", () -> new BlockItem((Block)ModBlocks.RACING_BUCKET_SEAT.get(), new Item.Properties()));
        INTERCOOLER = ITEMS.register("intercooler", () -> new IntercoolerItem((new Item.Properties()).stacksTo(1)));
        MECHANIC_WRENCH = ITEMS.register("mechanic_wrench", () -> new MechanicWrenchItem((new Item.Properties()).stacksTo(1)));
    }
}
