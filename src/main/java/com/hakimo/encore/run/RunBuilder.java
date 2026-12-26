package com.hakimo.encore.run;

import com.hakimo.encore.run.layout.GridPos;
import com.hakimo.encore.run.layout.PlacedRoom;
import com.hakimo.encore.run.layout.RunLayout;
import com.hakimo.encore.run.room.Room;
import com.hakimo.encore.run.room.RoomBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class RunBuilder {

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private final RoomBuilder roomBuilder;

    public RunBuilder(RoomBuilder roomBuilder) {
        this.roomBuilder = roomBuilder;
    }

    public void build(ServerLevel level, BlockPos origin, RunLayout layout) {
        clearArea(level, origin, layout);
        for (PlacedRoom placed : layout.rooms()) {
            roomBuilder.build(level, centerOf(origin, layout, placed.pos()), placed.room());
        }
    }

    private void clearArea(ServerLevel level, BlockPos origin, RunLayout layout) {
        Room reference = layout.start().room();
        int reach = (layout.gridSize() / 2) * pitch(reference) + reference.size() / 2 + 1;
        int top = reference.height() + 1;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                for (int dy = 0; dy <= top; dy++) {
                    level.setBlock(new BlockPos(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz), AIR, Block.UPDATE_ALL);
                }
            }
        }
    }

    private BlockPos centerOf(BlockPos origin, RunLayout layout, GridPos cell) {
        int pitch = pitch(layout.start().room());
        int middle = layout.gridSize() / 2;
        return new BlockPos(
                origin.getX() + (cell.x() - middle) * pitch,
                origin.getY(),
                origin.getZ() + (cell.z() - middle) * pitch);
    }

    private static int pitch(Room room) {
        return room.size() + 2;
    }
}