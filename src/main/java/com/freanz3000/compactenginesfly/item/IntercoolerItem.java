package com.freanz3000.compactenginesfly.item; // seems to be ok

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class IntercoolerItem extends Item {
    public IntercoolerItem(Item.Properties properties) {
        super(properties);
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.createcompactengines.intercooler.power"));
        tooltip.add(Component.translatable("tooltip.createcompactengines.intercooler.rpm"));
        tooltip.add(Component.translatable("tooltip.createcompactengines.intercooler.fuel"));
    }
}
