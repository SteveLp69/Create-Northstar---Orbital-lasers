package stevelp69.create_northstar_orbital_lasers.block_entities.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import stevelp69.create_northstar_orbital_lasers.block_entities.ModBlockEntities;

public class LaserBlockEntity extends BlockEntity {
    private BlockPos breakingPos = null;

    private int lenseType = -1;

    private float r = 1.0F;
    private float g = 0.0F;
    private float b = 0.0F;

    private final EnergyStorage energyStorage = new EnergyStorage(1000000, 10000, 10000) {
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

    public LaserBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.LASER_BE.get(), pos, blockState);
    }

    // Energy storage
    public EnergyStorage getEnergyStorage() { return energyStorage; }

    // Breaking pos
    public BlockPos getBreakingPos() { return breakingPos; }
    public void setBreakingPos(BlockPos pos) { this.breakingPos = pos; setChanged(); }

    // Lense type
    public int getLenseType() { return lenseType; }
    public void setLenseType(int lenseType) { this.lenseType = lenseType; }

    // Color
    public float getR() { return r; }
    public float getB() { return b; }
    public float getG() { return g; }

    public void setR(float r) { this.r = r; }
    public void setG(float g) { this.g = g; }
    public void setB(float b) { this.b = b; }

    // Saving and loading
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        tag.putFloat("r", this.r);
        tag.putFloat("g", this.g);
        tag.putFloat("b", this.b);
        tag.putInt("lense_type", this.lenseType);

        tag.putInt("Energy", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.contains("r")) this.r = tag.getFloat("r");
        if (tag.contains("g")) this.g = tag.getFloat("g");
        if (tag.contains("b")) this.b = tag.getFloat("b");
        if (tag.contains("lense_type")) this.lenseType = tag.getInt("lense_type");

        int loadedEnergy = tag.getInt("Energy");

        energyStorage.extractEnergy(energyStorage.getEnergyStored(), false);
        energyStorage.receiveEnergy(loadedEnergy, false);
    }
}
