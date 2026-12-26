package com.hakimo.encore.run.layout;

import com.hakimo.encore.run.room.RoomType;
import net.minecraft.core.Direction;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record RunLayout(long seed, int gridSize, List<PlacedRoom> rooms) {

    public RunLayout {
        rooms = List.copyOf(rooms);
    }

    public PlacedRoom start() {
        return rooms.get(0);
    }

    public PlacedRoom end() {
        return rooms.get(rooms.size() - 1);
    }

    public boolean isCompletable() {
        if (rooms.size() < 2) {
            return false;
        }
        if (start().room().type() != RoomType.START || end().room().type() != RoomType.END) {
            return false;
        }
        Set<GridPos> used = new HashSet<>();
        for (int i = 0; i < rooms.size(); i++) {
            PlacedRoom current = rooms.get(i);
            if (!isInGrid(current.pos()) || !used.add(current.pos())) {
                return false;
            }
            if (i < rooms.size() - 1 && !leadsTo(current, rooms.get(i + 1))) {
                return false;
            }
        }
        return true;
    }

    public String toAscii() {
        Map<GridPos, String> labels = new HashMap<>();
        for (int i = 0; i < rooms.size(); i++) {
            String label = i == 0 ? "S" : i == rooms.size() - 1 ? "E" : String.valueOf(i);
            labels.put(rooms.get(i).pos(), label);
        }
        StringBuilder out = new StringBuilder();
        for (int z = 0; z < gridSize; z++) {
            for (int x = 0; x < gridSize; x++) {
                out.append(String.format("%-3s", labels.getOrDefault(new GridPos(x, z), ".")));
            }
            out.append('\n');
        }
        return out.toString();
    }

    private boolean leadsTo(PlacedRoom from, PlacedRoom to) {
        Direction exit = from.room().exit();
        return exit != null
                && to.room().entrance() == exit.getOpposite()
                && to.pos().equals(from.pos().step(exit));
    }

    private boolean isInGrid(GridPos pos) {
        return pos.x() >= 0 && pos.x() < gridSize && pos.z() >= 0 && pos.z() < gridSize;
    }
}