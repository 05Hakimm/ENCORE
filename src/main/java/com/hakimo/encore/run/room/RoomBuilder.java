package com.hakimo.encore.run.room;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public interface RoomBuilder {
    void build(ServerLevel level, BlockPos floorCenter, Room room);
}