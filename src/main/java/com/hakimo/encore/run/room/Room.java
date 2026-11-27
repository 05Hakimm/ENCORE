package com.hakimo.encore.run.room;

import net.minecraft.core.Direction;

public record Room(RoomType type, int size, int height, Direction entrance, Direction exit) {

    public static final int MIN_SIZE = 9;
    public static final int MIN_HEIGHT = 4;

    public Room {
        if (type == null) {
            throw new IllegalArgumentException("Une salle doit avoir un type");
        }
        if (size < MIN_SIZE || size % 2 == 0) {
            throw new IllegalArgumentException("size doit être impair et >= " + MIN_SIZE + " (reçu : " + size + ")");
        }
        if (height < MIN_HEIGHT) {
            throw new IllegalArgumentException("height doit être >= " + MIN_HEIGHT + " (reçu : " + height + ")");
        }
        if (!isHorizontal(entrance) || !isHorizontal(exit)) {
            throw new IllegalArgumentException("Les portes doivent être sur un mur (nord, sud, est ou ouest)");
        }
        boolean needsEntrance = type != RoomType.START;
        boolean needsExit = type != RoomType.END;
        if (needsEntrance != (entrance != null)) {
            throw new IllegalArgumentException("Entrée incohérente pour une salle " + type);
        }
        if (needsExit != (exit != null)) {
            throw new IllegalArgumentException("Sortie incohérente pour une salle " + type);
        }
    }

    public static Room start(int size, int height, Direction exit) {
        return new Room(RoomType.START, size, height, null, exit);
    }

    public static Room normal(int size, int height, Direction entrance, Direction exit) {
        return new Room(RoomType.NORMAL, size, height, entrance, exit);
    }

    public static Room end(int size, int height, Direction entrance) {
        return new Room(RoomType.END, size, height, entrance, null);
    }

    private static boolean isHorizontal(Direction side) {
        return side == null || (side != Direction.UP && side != Direction.DOWN);
    }
}