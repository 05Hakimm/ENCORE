package com.hakimo.encore.run.room;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BoxRoomBuilder implements RoomBuilder {

    private static final BlockState WALL = Blocks.STONE_BRICKS.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState END_MARKER = Blocks.GOLD_BLOCK.defaultBlockState();
    private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    private static final int DOOR_HALF_WIDTH = 1;
    private static final int DOOR_HEIGHT = 3;
    private static final int TORCH_HEIGHT = 3;

    @Override
    public void build(ServerLevel level, BlockPos center, Room room) {
        buildShell(level, center, room);
        carveDoor(level, center, room, room.entrance());
        carveDoor(level, center, room, room.exit());
        placeTorches(level, center, room);
        markEnd(level, center, room);
    }

    private void buildShell(ServerLevel level, BlockPos center, Room room) {
        int wall = room.size() / 2 + 1;
        int top = room.height() + 1;
        for (int dx = -wall; dx <= wall; dx++) {
            for (int dz = -wall; dz <= wall; dz++) {
                for (int dy = 0; dy <= top; dy++) {
                    boolean solid = dy == 0 || dy == top || Math.abs(dx) == wall || Math.abs(dz) == wall;
                    BlockPos pos = new BlockPos(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    level.setBlock(pos, solid ? WALL : AIR, Block.UPDATE_ALL);
                }
            }
        }
    }

    private void carveDoor(ServerLevel level, BlockPos center, Room room, Direction side) {
        if (side == null) {
            return;
        }
        int wall = room.size() / 2 + 1;
        for (int lateral = -DOOR_HALF_WIDTH; lateral <= DOOR_HALF_WIDTH; lateral++) {
            for (int dy = 1; dy <= DOOR_HEIGHT; dy++) {
                level.setBlock(cell(center, side, wall, lateral, dy), AIR, Block.UPDATE_ALL);
            }
        }
    }

    private void placeTorches(ServerLevel level, BlockPos center, Room room) {
        int half = room.size() / 2;
        int offset = half - 2;
        for (Direction side : SIDES) {
            BlockState torch = Blocks.WALL_TORCH.defaultBlockState()
                    .setValue(WallTorchBlock.FACING, side.getOpposite());
            level.setBlock(cell(center, side, half, -offset, TORCH_HEIGHT), torch, Block.UPDATE_ALL);
            level.setBlock(cell(center, side, half, offset, TORCH_HEIGHT), torch, Block.UPDATE_ALL);
        }
    }

    private void markEnd(ServerLevel level, BlockPos center, Room room) {
        if (room.type() == RoomType.END) {
            level.setBlock(center, END_MARKER, Block.UPDATE_ALL);
        }
    }

    private static BlockPos cell(BlockPos center, Direction side, int depth, int lateral, int y) {
        Direction along = side.getClockWise();
        int x = center.getX() + side.getStepX() * depth + along.getStepX() * lateral;
        int z = center.getZ() + side.getStepZ() * depth + along.getStepZ() * lateral;
        return new BlockPos(x, center.getY() + y, z);
    }
}