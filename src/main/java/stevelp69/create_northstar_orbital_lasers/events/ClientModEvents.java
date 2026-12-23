package stevelp69.create_northstar_orbital_lasers.events;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers;
import stevelp69.create_northstar_orbital_lasers.blocks.ModBlocks;

@EventBusSubscriber(modid = Create_northstar_orbital_lasers.MODID, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.PROTECTED_GLASS_BLOCK.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FORCEFIELD_GENERATOR_BLOCK.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FORCEFIELD_BLOCK.get(), RenderType.translucent());
        });
    }
}
