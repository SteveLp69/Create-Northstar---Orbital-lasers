package stevelp69.create_northstar_orbital_lasers.blocks;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

import stevelp69.create_northstar_orbital_lasers.blocks.custom.ForcefieldGeneratorBlock;
import stevelp69.create_northstar_orbital_lasers.blocks.custom.ForcefieldBlock;
import stevelp69.create_northstar_orbital_lasers.blocks.custom.LaserBlock;

import static stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers.BLOCKS;
import static stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers.ITEMS;

public class ModBlocks {
    // Shown blocks
    public static final DeferredBlock<Block> ORBITAL_LASER_BLOCK = BLOCKS.registerBlock("orbital_laser",
            LaserBlock::new,
            BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .sound(SoundType.STONE)
                    .mapColor(MapColor.COLOR_BROWN)
                    .destroyTime(2.5F)
                    .explosionResistance(2.5F)
    );
    public static final DeferredItem<BlockItem> ORBITAL_LASER = ITEMS.registerSimpleBlockItem("orbital_laser", ORBITAL_LASER_BLOCK);

    public static final DeferredBlock<Block> FORCEFIELD_GENERATOR_BLOCK = BLOCKS.registerBlock("forcefield_generator",
            ForcefieldGeneratorBlock::new,
            BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .sound(SoundType.STONE)
                    .mapColor(MapColor.COLOR_BROWN)
                    .destroyTime(2.5F)
                    .explosionResistance(2.5F)
    );
    public static final DeferredItem<BlockItem> FORCEFIELD_GENERATOR = ITEMS.registerSimpleBlockItem("forcefield_generator", FORCEFIELD_GENERATOR_BLOCK);

    public static final DeferredBlock<Block> PROTECTED_GLASS_BLOCK = BLOCKS.registerBlock("protected_glass",
            Block::new,
            BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .sound(SoundType.GLASS)
                    .destroyTime(5.0F)
                    .explosionResistance(50.0F)
                    .mapColor(MapColor.NONE)
    );
    public static final DeferredItem<BlockItem> PROTECTED_GLASS = ITEMS.registerSimpleBlockItem("protected_glass", PROTECTED_GLASS_BLOCK);

    public List<DeferredItem<BlockItem>> getBlocks() {
        return List.of(
                ORBITAL_LASER,
                FORCEFIELD_GENERATOR,
                PROTECTED_GLASS
        );
    }

    // Hidden blocks
    public static final DeferredBlock<Block> FORCEFIELD_BLOCK = BLOCKS.registerBlock("forcefield",
            ForcefieldBlock::new,
            BlockBehaviour.Properties.of()
                    //.noCollission()
                    .noOcclusion()
                    .destroyTime(-1)
                    .explosionResistance(1000000)
                    .mapColor(MapColor.NONE)
    );
    public static final DeferredItem<BlockItem> FORCEFIELD = ITEMS.registerSimpleBlockItem("forcefield", FORCEFIELD_BLOCK);
}
