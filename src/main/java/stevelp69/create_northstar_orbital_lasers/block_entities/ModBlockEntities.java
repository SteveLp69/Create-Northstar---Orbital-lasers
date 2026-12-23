package stevelp69.create_northstar_orbital_lasers.block_entities;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers;
import stevelp69.create_northstar_orbital_lasers.block_entities.custom.ForcefieldGeneratorBlockEntity;
import stevelp69.create_northstar_orbital_lasers.block_entities.custom.LaserBlockEntity;
import stevelp69.create_northstar_orbital_lasers.blocks.ModBlocks;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Create_northstar_orbital_lasers.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaserBlockEntity>> LASER_BE =
            BLOCK_ENTITIES.register("laser_be", () ->
                    BlockEntityType.Builder.of(
                            LaserBlockEntity::new,
                            ModBlocks.ORBITAL_LASER_BLOCK.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ForcefieldGeneratorBlockEntity>> ForcefieldGenerator_BE =
            BLOCK_ENTITIES.register("forcefieldgenerator_be", () ->
                    BlockEntityType.Builder.of(
                            ForcefieldGeneratorBlockEntity::new,
                            ModBlocks.FORCEFIELD_GENERATOR_BLOCK.get()
                    ).build(null)
            );
}
