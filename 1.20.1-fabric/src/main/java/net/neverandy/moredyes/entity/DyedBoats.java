package net.neverandy.moredyes.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neverandy.moredyes.item.DyedBoatItem;
import net.neverandy.moredyes.item.MDTabs;
import net.neverandy.moredyes.reference.ColorStrings;
import net.neverandy.moredyes.reference.Reference;
import net.neverandy.moredyes.toggle.Toggles;

/**
 * Boats and chest boats in every MoreDyes color, named "boat_<color>" and "chestboat_<color>". All colors share one
 * entity type each (moredyes:dyed_boat and moredyes:dyed_chest_boat) that keeps its color, and the client draws them
 * from one grey texture in that color (client/DyedBoatRenderer), like the dyed blocks.
 */
public final class DyedBoats
{
    /** Null when the config turns boats off. */
    public static EntityType<DyedBoat> BOAT;
    public static EntityType<DyedChestBoat> CHEST_BOAT;

    /** The items by color index (ColorStrings.ALL); null when the config turns boats off. */
    public static final DyedBoatItem[] boats = new DyedBoatItem[ColorStrings.ALL.length];
    public static final DyedBoatItem[] chestBoats = new DyedBoatItem[ColorStrings.ALL.length];

    private DyedBoats() {}

    public static void register()
    {
        if (!Toggles.boats)
        {
            for (String hex : ColorStrings.ALL)
            {
                Toggles.leftOut("boat_" + hex);
                Toggles.leftOut("chestboat_" + hex);
            }
            return;
        }
        BOAT = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("dyed_boat"),
                EntityType.Builder.<DyedBoat>of(DyedBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10)
                        .build(Reference.MOD_ID + ":dyed_boat"));
        CHEST_BOAT = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("dyed_chest_boat"),
                EntityType.Builder.<DyedChestBoat>of(DyedChestBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10)
                        .build(Reference.MOD_ID + ":dyed_chest_boat"));
        for (int i = 0; i < ColorStrings.ALL.length; i++)
        {
            boats[i] = Registry.register(BuiltInRegistries.ITEM, id("boat_" + ColorStrings.ALL[i]),
                    new DyedBoatItem(false, i, new Item.Properties().stacksTo(1)));
            MDTabs.TREES.add(boats[i]);
            chestBoats[i] = Registry.register(BuiltInRegistries.ITEM, id("chestboat_" + ColorStrings.ALL[i]),
                    new DyedBoatItem(true, i, new Item.Properties().stacksTo(1)));
            MDTabs.TREES.add(chestBoats[i]);
        }
    }

    private static ResourceLocation id(String name)
    {
        return new ResourceLocation(Reference.MOD_ID, name);
    }

    /** The color index saved as hex, or 0 (the first color) if it isn't one. */
    public static int colorOf(String hex)
    {
        for (int i = 0; i < ColorStrings.ALL.length; i++)
        {
            if (ColorStrings.ALL[i].equals(hex))
            {
                return i;
            }
        }
        return 0;
    }

    /** A color index from the network or a save, kept in range. */
    public static int clamp(int color)
    {
        return color < 0 || color >= ColorStrings.ALL.length ? 0 : color;
    }
}
