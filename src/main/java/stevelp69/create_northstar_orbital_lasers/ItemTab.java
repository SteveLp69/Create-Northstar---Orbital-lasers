package stevelp69.create_northstar_orbital_lasers;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import java.util.List;

import static stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers.CREATIVE_MODE_TABS;

import net.neoforged.neoforge.registries.DeferredItem;
import org.slf4j.Logger;

import javax.annotation.Nullable;

public class ItemTab {
    private static final Logger LOGGER = LogUtils.getLogger();

    public DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_ITEM_TAB;

    public ItemTab(@Nullable DeferredItem<BlockItem> icon, @Nullable List<DeferredItem<Item>> ITEMS) {
        if (icon == null || ITEMS == null) {
            CREATIVE_ITEM_TAB = CREATIVE_MODE_TABS.register(
                    "create_northstar_orbital_lasers",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.create_northstar_orbital_lasers"))
                            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
                            .build()
            );
        } else {
            CREATIVE_ITEM_TAB = CREATIVE_MODE_TABS.register(
                    "create_northstar_orbital_lasers",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.create_northstar_orbital_lasers"))
                            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
                            .icon(() -> new ItemStack(icon.get()))
                            .displayItems((parameters, output) -> {
                                for (DeferredItem<Item> ITEM : ITEMS) {
                                    output.accept(ITEM.get());
                                    LOGGER.info("Added {}", ITEM.getId());
                                }
                            })
                            .build()
            );
        }
    }

    public DeferredHolder<CreativeModeTab, CreativeModeTab> getTab() {
        return CREATIVE_ITEM_TAB;
    }
}