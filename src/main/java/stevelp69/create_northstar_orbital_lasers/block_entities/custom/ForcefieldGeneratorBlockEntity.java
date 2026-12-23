package stevelp69.create_northstar_orbital_lasers.block_entities.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import stevelp69.create_northstar_orbital_lasers.block_entities.ModBlockEntities;

public class ForcefieldGeneratorBlockEntity extends BlockEntity {
    private final EnergyStorage energyStorage = new EnergyStorage(10000, 1000, 1000) {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int received = super.receiveEnergy(maxReceive, simulate);
            if (!simulate && received > 0) {
                setChanged(); // Speichert die Änderung
            }
            return received;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            int extracted = super.extractEnergy(maxExtract, simulate);
            if (!simulate && extracted > 0) {
                setChanged(); // Speichert die Änderung
            }
            return extracted;
        }
    };

    public ForcefieldGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ForcefieldGenerator_BE.get(), pos, state);
    }

    // Energy storage
    public EnergyStorage getEnergyStorage() { return energyStorage; }

    // Saving and loading
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        tag.putInt("Energy", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        int loadedEnergy = tag.getInt("Energy");

        energyStorage.extractEnergy(energyStorage.getEnergyStored(), false);
        energyStorage.receiveEnergy(loadedEnergy, false);
    }
}
