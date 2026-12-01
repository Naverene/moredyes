package net.neverandy.moredyes.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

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

    /** Null when the config turns boats off. */
    public static EntityType<DyedBoat> BOAT;
    public static EntityType<DyedChestBoat> CHEST_BOAT;

    private static final List<DyedBoatItem> BOATS = new ArrayList<>();
    private static final List<DyedBoatItem> CHEST_BOATS = new ArrayList<>();

    private DyedBoats() {}

    public static void register() {
        if (!Toggles.boats) {
            for (MixColor color : MixColors.ALL) {
                Toggles.leftOut(color.id("boat"));
                Toggles.leftOut(color.id("chest_boat"));
            }
            return;
        }
        BOAT = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("dyed_boat"),
            EntityType.Builder.<DyedBoat>of(DyedBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).eyeHeight(0.5625F)
                .clientTrackingRange(10).build(MoreDyes.MOD_ID + ":dyed_boat"));
        CHEST_BOAT = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("dyed_chest_boat"),
            EntityType.Builder.<DyedChestBoat>of(DyedChestBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).eyeHeight(0.5625F)
                .clientTrackingRange(10).build(MoreDyes.MOD_ID + ":dyed_chest_boat"));
        for (int i = 0; i < MixColors.ALL.size(); i++) {
            MixColor color = MixColors.ALL.get(i);
            BOATS.add(Registry.register(BuiltInRegistries.ITEM, id(color.id("boat")),
                new DyedBoatItem(false, i, new Item.Properties().stacksTo(1))));
            CHEST_BOATS.add(Registry.register(BuiltInRegistries.ITEM, id(color.id("chest_boat")),
                new DyedBoatItem(true, i, new Item.Properties().stacksTo(1))));
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MoreDyes.MOD_ID, path);
    }

    /** Every dyed boat item, boats then chest boats, for the creative tab and the item colors. */
    public static List<DyedBoatItem> items() {
        List<DyedBoatItem> all = new ArrayList<>(BOATS);
        all.addAll(CHEST_BOATS);
        return all;
    }

    /** The item of a color, or null when boats are off. */
    public static Item item(boolean chest, int color) {
        List<DyedBoatItem> items = chest ? CHEST_BOATS : BOATS;
        return color < items.size() ? items.get(color) : null;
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
