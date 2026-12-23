package stevelp69.create_northstar_orbital_lasers.util.data;

import net.minecraft.core.Vec3i;

public class Vec2i {
    public int x;
    public int y;

    public Vec2i(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Vec2i add(Vec2i other) {
        this.x += other.x;
        this.y += other.y;

        return this;
    }

    public boolean equals(Vec2i other) {
        return this.x == other.x && this.y == other.y;
    }

    public Vec3i setY(int y) {
        return new Vec3i(this.x, y, this.y);
    }
}
