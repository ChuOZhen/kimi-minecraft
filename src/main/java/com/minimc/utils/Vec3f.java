package com.minimc.utils;

/** Minimal mutable 3D float vector, dependency-free so game logic stays testable. */
public class Vec3f {

    public float x, y, z;

    public Vec3f() {
    }

    public Vec3f(float x, float y, float z) {
        set(x, y, z);
    }

    public Vec3f set(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public Vec3f set(Vec3f other) {
        return set(other.x, other.y, other.z);
    }

    public float distanceTo(float ox, float oy, float oz) {
        float dx = x - ox, dy = y - oy, dz = z - oz;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    @Override
    public String toString() {
        return String.format("(%.2f, %.2f, %.2f)", x, y, z);
    }
}
