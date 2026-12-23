package stevelp69.create_northstar_orbital_lasers;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import stevelp69.create_northstar_orbital_lasers.block_entities.ModBlockEntities;
import stevelp69.create_northstar_orbital_lasers.blocks.ModBlocks;
import stevelp69.create_northstar_orbital_lasers.events.ClientTooltipEvents;
import stevelp69.create_northstar_orbital_lasers.items.ModItems;
import stevelp69.create_northstar_orbital_lasers.particels.LaserParticle.LaserParticle;
import stevelp69.create_northstar_orbital_lasers.particels.ParticleTypes;
import stevelp69.create_northstar_orbital_lasers.util.CovertChunks;
import stevelp69.create_northstar_orbital_lasers.util.data.TooltipRegistryData;

import java.util.List;
import java.util.stream.Stream;

@Mod(Create_northstar_orbital_lasers.MODID)
public class Create_northstar_orbital_lasers {
    public static final String MODID = "create_northstar_orbital_lasers";

    // private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final CovertChunks covertChunks = new CovertChunks();

    public static final ModBlocks mod_blocks = new ModBlocks();
    public static final ModItems mod_items = new ModItems();
    public static final ItemTab itemTab = new ItemTab(ModBlocks.ORBITAL_LASER, joinLists(
            mod_blocks.getBlocks(),
            mod_items.getItems()
    ));

    public Create_northstar_orbital_lasers(IEventBus modEventBus, ModContainer modContainer) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ParticleTypes.PARTICLE_TYPES.register(modEventBus);

        modEventBus.register(this);
    }

    private static List<DeferredItem<Item>> joinLists(List list1, List list2) {
        return Stream.concat(
                list1.stream(),
                list2.stream()
        ).toList();
    }

    @SubscribeEvent
    public void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(this::registerTooltips);
    }

    @SubscribeEvent
    public void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ParticleTypes.LASER_PARTICLE.get(), LaserParticle.Provider::new);
    }

    private void registerTooltips() {
        ClientTooltipEvents.registerTooltip(ModItems.FOCUS_LENSE_ITEM.get(), List.of(), true, List.of(
                Component.literal("The lense focuses the beam to a 1x1 area,"),
                Component.literal("for power full and precise destruction.")
        ));
        ClientTooltipEvents.registerTooltip(ModItems.BASIC_LENSE_ITEM.get(), List.of(), true, List.of(
                Component.literal("The lense increases the beam area,"),
                Component.literal("for more destroyed blocks for one laser.")
        ));
        ClientTooltipEvents.registerTooltip(ModItems.WIDE_LENSE_ITEM.get(), List.of(), true, List.of(
                Component.literal("The lense increases the beam area by a large"),
                Component.literal("amount for the biggest destruction area.")
        ));
        ClientTooltipEvents.registerTooltip(ModItems.ORBITAL_LENSE_ITEM.get(), List.of(), true, List.of(
                Component.literal("The only lense that can be used in orbit,"),
                Component.literal("it destroys a massive are on the planet.")
        ));
        ClientTooltipEvents.registerTooltip(ModBlocks.FORCEFIELD_GENERATOR.asItem(), List.of(), true, List.of(
                Component.literal("Takes 100 FE/t to create a Forcefield at the"),
                Component.literal("Buildheight of the Dimension."),
                Component.literal("It protects the entirety of the"),
                Component.literal("Chunk its placed in.")
        ));
        ClientTooltipEvents.registerTooltip(ModBlocks.ORBITAL_LASER.asItem(), List.of(), true, List.of(
                Component.literal("Takes 1000 FE/t do to the large power of the Laser."),
                Component.literal("The mining area can be increased through Lenses.")
        ));
    }
}
