package net.neverandy.moredyes.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.neverandy.moredyes.MoreDyes;
import net.neverandy.moredyes.color.MixColor;
import net.neverandy.moredyes.color.MixColors;
import net.neverandy.moredyes.item.DyedBoatItem;
import net.neverandy.moredyes.toggle.Toggles;

/**
 * Boats and chest boats in every mixed color, named {@code boat_<hex>} and {@code chest_boat_<hex>}. All colors share
 * one entity type each ({@code moredyes:dyed_boat} and {@code moredyes:dyed_chest_boat}) that keeps its color, and the
 * client draws them from one grey texture in that color (client/DyedBoatRenderer), like the dyed blocks.
 */
public final class DyedBoats {

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MoreDyes.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MoreDyes.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<DyedBoat>> BOAT = ENTITIES.register("dyed_boat",
        () -> EntityType.Builder.<DyedBoat>of(DyedBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).eyeHeight(0.5625F)
            .clientTrackingRange(10).build(MoreDyes.MOD_ID + ":dyed_boat"));
    public static final DeferredHolder<EntityType<?>, EntityType<DyedChestBoat>> CHEST_BOAT = ENTITIES.register("dyed_chest_boat",
        () -> EntityType.Builder.<DyedChestBoat>of(DyedChestBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).eyeHeight(0.5625F)
            .clientTrackingRange(10).build(MoreDyes.MOD_ID + ":dyed_chest_boat"));

    /** The items by color index (MixColors.ALL); empty when the config turns boats off. */
    private static final List<DeferredItem<DyedBoatItem>> BOATS = new ArrayList<>();
    private static final List<DeferredItem<DyedBoatItem>> CHEST_BOATS = new ArrayList<>();

    private DyedBoats() {}

    public static void register(IEventBus modBus) {
        if (!Toggles.boats) {
            for (MixColor color : MixColors.ALL) {
                Toggles.leftOut(color.id("boat"));
                Toggles.leftOut(color.id("chest_boat"));
            }
            return;
        }
        for (int i = 0; i < MixColors.ALL.size(); i++) {
            int index = i;
            MixColor color = MixColors.ALL.get(i);
            BOATS.add(ITEMS.registerItem(color.id("boat"), p -> new DyedBoatItem(false, index, p.stacksTo(1))));
            CHEST_BOATS.add(ITEMS.registerItem(color.id("chest_boat"), p -> new DyedBoatItem(true, index, p.stacksTo(1))));
        }
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
    }

    /** Every dyed boat item, boats then chest boats, for the creative tab and the item colors. */
    public static List<DeferredItem<DyedBoatItem>> items() {
        List<DeferredItem<DyedBoatItem>> all = new ArrayList<>(BOATS);
        all.addAll(CHEST_BOATS);
        return all;
    }

    /** The item of a color, or null when boats are off. */
    public static Item item(boolean chest, int color) {
        List<DeferredItem<DyedBoatItem>> items = chest ? CHEST_BOATS : BOATS;
        return color < items.size() ? items.get(color).get() : null;
    }

    /** The color index saved as hex, or 0 (the first color) if it isn't one. */
    public static int colorOf(String hex) {
        return MixColors.byHex(hex).map(MixColors.ALL::indexOf).orElse(0);
    }

    /** A color index from the network or a save, kept in range. */
    public static int clamp(int color) {
        return color < 0 || color >= MixColors.ALL.size() ? 0 : color;
    }

    public static String hex(int color) {
        return MixColors.ALL.get(clamp(color)).hex();
    }
}
