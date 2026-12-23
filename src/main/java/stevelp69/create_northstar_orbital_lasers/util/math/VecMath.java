package stevelp69.create_northstar_orbital_lasers.util.math;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec2;
import org.joml.Vector2i;
import stevelp69.create_northstar_orbital_lasers.util.data.Vec2i;

import java.util.ArrayList;
import java.util.List;

public class VecMath {
    public List<Vec2i> drawSircle(Vec2i center, int radius) {
        List<Vec2i> positions = new ArrayList<>(List.of());

        for (int x = center.x - radius; x < center.x + radius; x++) {
            for (int y = center.y - radius; y < center.y + radius; y++) {
                if (Vector2i.distance(center.x, center.y, x, y) <= radius) {
                    positions.add(new Vec2i(x, y));
                }
            }
        }

        return positions;
    }

    public List<Vec3i> convertVec2iListToVec3iList(List<Vec2i> positions, int y) {
        List<Vec3i> new_positions = new ArrayList<>(List.of());

        for (Vec2i position : positions) {
            new_positions.add(position.setY(y));
        }

        return new_positions;
    }
    public List<BlockPos> convertVec2iListToBlockPosList(List<Vec2i> positions, int y) {
        List<BlockPos> new_positions = new ArrayList<>(List.of());

        for (Vec2i position : positions) {
            new_positions.add(Vec3iToBlockPos(position.setY(y)));
        }

        return new_positions;
    }

    public BlockPos Vec3iToBlockPos(Vec3i position) {
        return new BlockPos(position);
    }
    public Vec3i BlockPosToVec3i(BlockPos position) {
        return new Vec3i(position.getX(), position.getY(), position.getZ());
    }

    public Vec2i Vec2ToVec2i(Vec2 in) {
        return new Vec2i((int) in.x, (int) in.y);
    }
    public Vec2 Vec2iToVec2(Vec2i in) {
        return new Vec2(in.x, in.y);
    }

    public Vec2i Vec3iToVec2i(Vec3i in) {
        return new Vec2i(in.getX(), in.getZ());
    }
}
