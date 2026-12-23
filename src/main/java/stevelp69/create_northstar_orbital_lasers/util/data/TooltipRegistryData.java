package stevelp69.create_northstar_orbital_lasers.util.data;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;

import javax.annotation.Nullable;
import java.util.List;

public class TooltipRegistryData {
    public final Item item;

    public final List<MutableComponent> BaseTooltip;

    public final boolean canHaveShift;
    @Nullable public final List<MutableComponent> ShiftTooltip;

    public TooltipRegistryData(Item item, List<MutableComponent> BaseTooltip, boolean canHaveShift, @Nullable List<MutableComponent> ShiftTooltip) {
        this.item = item;

        this.BaseTooltip = BaseTooltip;

        // If its enabled and has data behind it
        this.canHaveShift = canHaveShift && ShiftTooltip != null && !ShiftTooltip.isEmpty();
        this.ShiftTooltip = ShiftTooltip;
    }
}
