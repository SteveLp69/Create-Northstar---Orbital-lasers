package stevelp69.create_northstar_orbital_lasers.events;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers;
import stevelp69.create_northstar_orbital_lasers.block_entities.ModBlockEntities;

@EventBusSubscriber(modid = Create_northstar_orbital_lasers.MODID)
public class CapabilityRegistry {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.LASER_BE.get(),
                (blockEntity, side) -> blockEntity.getEnergyStorage()
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.ForcefieldGenerator_BE.get(),
                (blockEntity, side) -> blockEntity.getEnergyStorage()
        );
    }
}
