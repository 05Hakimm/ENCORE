package com.hakimo.encore.run.layout;

import net.minecraft.core.Direction;

public record GridPos(int x, int z) {

    public GridPos step(Direction side) {
        return new GridPos(x + side.getStepX(), z + side.getStepZ());
    }
}