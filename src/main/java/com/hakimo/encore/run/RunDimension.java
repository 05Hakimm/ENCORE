package com.hakimo.encore.run;

import com.hakimo.encore.ENCORE;
import com.hakimo.encore.run.room.BoxRoomBuilder;
import com.hakimo.encore.run.room.Room;
import com.hakimo.encore.run.room.RoomBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class RunDimension {

    public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, ENCORE.id("run"));

    public static final double ARRIVAL_X = 0.5;
    public static final double ARRIVAL_Y = 65.0;
    public static final double ARRIVAL_Z = 2.5;
    public static final float ARRIVAL_YAW = 180f;

    private static final BlockPos START_ROOM_CENTER = new BlockPos(0, 64, 0);
    private static final BlockPos RETURN_PORTAL_POS = new BlockPos(0, 65, 0);
    private static final Room START_ROOM = Room.start(15, 6, Direction.NORTH);
    private static final RoomBuilder ROOM_BUILDER = new BoxRoomBuilder();

    private RunDimension() {
    }

    public static void prepareArrival(ServerLevel level, Block exitPortal) {
        ROOM_BUILDER.build(level, START_ROOM_CENTER, START_ROOM);
        level.setBlock(RETURN_PORTAL_POS, exitPortal.defaultBlockState(), Block.UPDATE_ALL);
    }
}