package com.hakimo.encore.run.layout;

import com.hakimo.encore.run.room.Room;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class PathLayoutGenerator implements LayoutGenerator {

    private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    private final int gridSize;
    private final int roomCount;
    private final int roomSize;
    private final int roomHeight;

    public PathLayoutGenerator(int gridSize, int roomCount, int roomSize, int roomHeight) {
        if (gridSize < 3 || gridSize % 2 == 0) {
            throw new IllegalArgumentException("gridSize doit être impair et >= 3 (reçu : " + gridSize + ")");
        }
        if (roomCount < 2 || roomCount > gridSize * gridSize / 2) {
            throw new IllegalArgumentException("roomCount doit être entre 2 et " + gridSize * gridSize / 2 + " (reçu : " + roomCount + ")");
        }
        this.gridSize = gridSize;
        this.roomCount = roomCount;
        this.roomSize = roomSize;
        this.roomHeight = roomHeight;
    }

    @Override
    public RunLayout generate(long seed) {
        Random random = new Random(seed);
        List<GridPos> path = new ArrayList<>();
        path.add(new GridPos(gridSize / 2, gridSize / 2));
        if (!extend(path, random)) {
            throw new IllegalStateException("Aucun chemin trouvé pour la seed " + seed);
        }
        RunLayout layout = new RunLayout(seed, gridSize, toRooms(path));
        if (!layout.isCompletable()) {
            throw new IllegalStateException("Run non terminable pour la seed " + seed);
        }
        return layout;
    }

    private boolean extend(List<GridPos> path, Random random) {
        if (path.size() == roomCount) {
            return true;
        }
        GridPos last = path.get(path.size() - 1);
        List<Direction> order = new ArrayList<>(List.of(SIDES));
        Collections.shuffle(order, random);
        for (Direction side : order) {
            GridPos next = last.step(side);
            if (!isInGrid(next) || path.contains(next)) {
                continue;
            }
            path.add(next);
            if (extend(path, random)) {
                return true;
            }
            path.remove(path.size() - 1);
        }
        return false;
    }

    private List<PlacedRoom> toRooms(List<GridPos> path) {
        List<PlacedRoom> rooms = new ArrayList<>();
        int last = path.size() - 1;
        for (int i = 0; i <= last; i++) {
            Direction entrance = i > 0 ? directionBetween(path.get(i - 1), path.get(i)).getOpposite() : null;
            Direction exit = i < last ? directionBetween(path.get(i), path.get(i + 1)) : null;
            Room room;
            if (i == 0) {
                room = Room.start(roomSize, roomHeight, exit);
            } else if (i == last) {
                room = Room.end(roomSize, roomHeight, entrance);
            } else {
                room = Room.normal(roomSize, roomHeight, entrance, exit);
            }
            rooms.add(new PlacedRoom(path.get(i), room));
        }
        return rooms;
    }

    private Direction directionBetween(GridPos from, GridPos to) {
        for (Direction side : SIDES) {
            if (from.step(side).equals(to)) {
                return side;
            }
        }
        throw new IllegalStateException("Cases non adjacentes : " + from + " et " + to);
    }

    private boolean isInGrid(GridPos pos) {
        return pos.x() >= 0 && pos.x() < gridSize && pos.z() >= 0 && pos.z() < gridSize;
    }
}