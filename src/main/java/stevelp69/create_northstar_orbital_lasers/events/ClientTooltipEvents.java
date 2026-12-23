package stevelp69.create_northstar_orbital_lasers.events;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers;
import stevelp69.create_northstar_orbital_lasers.util.data.TooltipRegistryData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Create_northstar_orbital_lasers.MODID, value = Dist.CLIENT)
public class ClientTooltipEvents {
    private static List<TooltipRegistryData> TooltipRegistryDataList = new ArrayList<>();

    @SubscribeEvent
    public static void on(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        for (TooltipRegistryData tooltipRegistryData : TooltipRegistryDataList) {
            if (stack.is(tooltipRegistryData.item)) {
                for (MutableComponent baseTooltipPart : tooltipRegistryData.BaseTooltip) {
                    event.getToolTip().add(baseTooltipPart);
                }
                if (tooltipRegistryData.canHaveShift) {
                    event.getToolTip().add(Component.literal("Press §e[Shift]§7 for details.").withStyle(ChatFormatting.GRAY));
                    if (Screen.hasShiftDown()) {
                        event.getToolTip().add(Component.literal(""));
                        for (MutableComponent shiftTooltipPart : tooltipRegistryData.ShiftTooltip) {
                            event.getToolTip().add(shiftTooltipPart);
                        }
                    }
                }
            }
        }
    }

    public static boolean registerTooltip(TooltipRegistryData tooltipRegistryData) {
        return TooltipRegistryDataList.add(
                tooltipRegistryData
        );
    }
    public static boolean registerTooltip(Item item, List<MutableComponent> BaseTooltip, boolean canHaveShift, @Nullable List<MutableComponent> ShiftTooltip) {
        return TooltipRegistryDataList.add(
                new TooltipRegistryData(item, BaseTooltip, canHaveShift, ShiftTooltip)
        );
    }
}
