package stevelp69.create_northstar_orbital_lasers.util.data;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Objects;

public class ChunkBlockPosData {
    public final BlockPos blockPos;
    public final ChunkPos chunkPos;

    public final Level level;

    public ChunkBlockPosData(BlockPos blockPos, Level level) {
        this.blockPos = blockPos;
        this.chunkPos = new ChunkPos(blockPos);

        this.level = level;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChunkBlockPosData that = (ChunkBlockPosData) o;

        return Objects.equals(blockPos, that.blockPos) &&
                Objects.equals(chunkPos, that.chunkPos) &&
                Objects.equals(level, that.level);
    }

    @Override
    public int hashCode() {
        return Objects.hash(blockPos, chunkPos, level);
    }
}
