package stevelp69.create_northstar_orbital_lasers.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.energy.EnergyStorage;
import org.jetbrains.annotations.Nullable;
import stevelp69.create_northstar_orbital_lasers.block_entities.custom.ForcefieldGeneratorBlockEntity;
import stevelp69.create_northstar_orbital_lasers.blocks.ModBlocks;
import stevelp69.create_northstar_orbital_lasers.util.data.ChunkBlockPosData;

import static stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers.covertChunks;

public class ForcefieldGeneratorBlock extends Block implements EntityBlock {
    public static final BooleanProperty enabled = BlockStateProperties.ENABLED;

    // Static data
    private static final VoxelShape shape = Shapes.or(
            Block.box(1, 0, 1, 15, 13, 15),

            Block.box(1, 13, 1, 2, 14, 15),   // Right
            Block.box(14, 13, 1, 15, 14, 15), // Left

            Block.box(2, 13, 1, 14 , 14, 2), // Bottom
            Block.box(2, 13, 14,14, 14, 15)  // Top
    );

    public ForcefieldGeneratorBlock(Properties properties) {
        super(properties);

        this.registerDefaultState(this.stateDefinition.any().setValue(enabled, false));
    }

    // Register for block properties
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(enabled);
    }

    // Block Entity
    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new ForcefieldGeneratorBlockEntity(blockPos, blockState);
    }

    // Misc
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (!level.isClientSide()) {
                if (level instanceof ServerLevel serverLevel) {
                    powerBreakBlock(serverLevel, pos);
                }

                if (covertChunks.has(pos, level)) {
                    covertChunks.CBPosList.remove(
                            new ChunkBlockPosData(pos, level)
                    );
                }

                level.invalidateCapabilities(pos);
            }

            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    // Place & Remove
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);

        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, 1);
        }
    }

    // Tick
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level instanceof ServerLevel serverLevel){
            ChunkPos chunkPos = new ChunkPos(pos);
            // Load the chunk
            serverLevel.setChunkForced(chunkPos.x, chunkPos.z, true);
        }

        if (level.getBlockEntity(pos) instanceof ForcefieldGeneratorBlockEntity forcefieldGenerator_BE) {
            EnergyStorage energyStorage = forcefieldGenerator_BE.getEnergyStorage();

            if (energyStorage.getEnergyStored() >= 100 && level.hasNeighborSignal(pos)) {
                energyStorage.extractEnergy(100, false);
                BlockState newState = state.setValue(enabled, true);
                level.setBlock(pos, newState, 3);

                powerSetBlock(level, pos);
            } else {
                BlockState newState = state.setValue(enabled, false);
                level.setBlock(pos, newState, 3);

                powerBreakBlock(level, pos);
            }
        }

        level.scheduleTick(pos, this, 1);
    }

    // power setBlock & breakBlock
    private void powerSetBlock(ServerLevel level, BlockPos pos) {
        if (!covertChunks.has(pos, level)) {
            covertChunks.CBPosList.add(
                    new ChunkBlockPosData(pos, level)
            );
        }

        int y_level = level.getMaxBuildHeight() - 2;

        ChunkPos chunkPos = new ChunkPos(pos);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX() + x, y_level, chunkPos.getMinBlockZ() + z);
                BlockState blockState = level.getBlockState(blockPos);

                if (blockState.isAir()) {
                    level.setBlockAndUpdate(blockPos, ModBlocks.FORCEFIELD_BLOCK.get().defaultBlockState());
                }
            }
        }
    }
    private void powerBreakBlock(ServerLevel level, BlockPos pos) {
        if (covertChunks.has(pos, level)) {
            covertChunks.CBPosList.remove(
                    new ChunkBlockPosData(pos, level)
            );
        }

        // If the chunk is already covert, skip break block processes
        if (covertChunks.has(new ChunkPos(pos), level)) return;

        int y_level = level.getMaxBuildHeight() - 2;

        ChunkPos chunkPos = new ChunkPos(pos);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX() + x, y_level, chunkPos.getMinBlockZ() + z);
                BlockState blockState = level.getBlockState(blockPos);

                if (blockState.is(ModBlocks.FORCEFIELD_BLOCK.get())) {
                    level.setBlockAndUpdate(blockPos, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }
}
