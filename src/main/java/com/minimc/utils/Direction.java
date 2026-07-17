package com.minimc.utils;

/** The six axis-aligned directions, used by meshing, raycasting and placement. */
public enum Direction {
    UP(0, 1, 0),
    DOWN(0, -1, 0),
    NORTH(0, 0, -1),
    SOUTH(0, 0, 1),
    EAST(1, 0, 0),
    WEST(-1, 0, 0);

    public final int dx, dy, dz;

    Direction(int dx, int dy, int dz) {
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
    }

    public Direction opposite() {
        return values()[ordinal() % 2 == 0 ? ordinal() + 1 : ordinal() - 1];
    }

    public static final Direction[] ALL = values();
}
