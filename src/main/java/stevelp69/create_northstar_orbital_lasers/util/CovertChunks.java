package stevelp69.create_northstar_orbital_lasers.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import stevelp69.create_northstar_orbital_lasers.util.data.ChunkBlockPosData;

import java.util.ArrayList;
import java.util.List;

public class CovertChunks {
    public List<ChunkBlockPosData> CBPosList = new ArrayList<>();

    public boolean has(ChunkPos TargetChunkPos, Level TargetLevel) {
        for (ChunkBlockPosData CBPos : CBPosList) {
            if (CBPos.level == TargetLevel && CBPos.chunkPos.x == TargetChunkPos.x && CBPos.chunkPos.z == TargetChunkPos.z) {
                return true;
            }
        }
        return false;
    }
    public boolean has(BlockPos TargetBlockPos, Level TargetLevel) {
        return CBPosList.contains(
                new ChunkBlockPosData(TargetBlockPos, TargetLevel)
        );
    }
    public boolean has(ChunkBlockPosData TargetCBPos) {
        return CBPosList.contains(TargetCBPos);
    }
}
