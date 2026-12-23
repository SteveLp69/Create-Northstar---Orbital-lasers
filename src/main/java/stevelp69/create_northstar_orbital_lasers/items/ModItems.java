package stevelp69.create_northstar_orbital_lasers.items;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

import static stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers.ITEMS;

public class ModItems {
    private static final int LENSE_MAX_STACK_SIZE = 8;

    public static final DeferredItem<Item> LASER_CORE_ITEM = ITEMS.register("laser_core", () ->
            new Item(
                    new Item.Properties()
                            .stacksTo(16)
            )
    );

    // Lense
    public static final DeferredItem<Item> BASIC_LENSE_ITEM = ITEMS.register("basic_lense", () ->
            new Item(
                    new Item.Properties()
                            .stacksTo(LENSE_MAX_STACK_SIZE)
            )
    );

    public static final DeferredItem<Item> FOCUS_LENSE_ITEM = ITEMS.register("focus_lense", () ->
            new Item(
                    new Item.Properties()
                            .stacksTo(LENSE_MAX_STACK_SIZE)
            )
    );

    public static final DeferredItem<Item> WIDE_LENSE_ITEM = ITEMS.register("wide_lense", () ->
            new Item(
                    new Item.Properties()
                            .stacksTo(LENSE_MAX_STACK_SIZE)
            )
    );

    public static final DeferredItem<Item> ORBITAL_LENSE_ITEM = ITEMS.register("orbital_lense", () ->
            new Item(
                    new Item.Properties()
                            .stacksTo(LENSE_MAX_STACK_SIZE)
            )
    );

    public List<DeferredItem<Item>> getItems() {
        return List.of(
                LASER_CORE_ITEM,
                ORBITAL_LENSE_ITEM,
                WIDE_LENSE_ITEM,
                BASIC_LENSE_ITEM,
                FOCUS_LENSE_ITEM
        );
    }
}
