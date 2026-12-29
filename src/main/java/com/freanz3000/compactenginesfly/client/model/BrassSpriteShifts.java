package com.freanz3000.compactenginesfly.client.model; // all working here

import com.zurrtum.create.client.foundation.block.connected.AllCTTypes;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShiftEntry;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShifter;
import net.minecraft.resources.Identifier;

public final class BrassSpriteShifts {
    public static final CTSpriteShiftEntry TANK_SIDE = rectangle("brass_fluid_tank");
    public static final CTSpriteShiftEntry TANK_TOP = rectangle("brass_fluid_tank_top");
    public static final CTSpriteShiftEntry TANK_INNER = rectangle("brass_fluid_tank_inner");
    private BrassSpriteShifts() {
    }

    private static CTSpriteShiftEntry rectangle(String name) {
        return CTSpriteShifter.getCT(AllCTTypes.RECTANGLE, Identifier.fromNamespaceAndPath("createcompactengines", "block/" + name), Identifier.fromNamespaceAndPath("createcompactengines", "block/" + name + "_connected"));
    }
}
