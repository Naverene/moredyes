package net.neverandy.moredyes.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.neverandy.moredyes.MoreDyes;
import net.neverandy.moredyes.item.DyedBoatItem;
import net.neverandy.moredyes.reference.ColorStrings;
import net.neverandy.moredyes.reference.Reference;
import net.neverandy.moredyes.toggle.Toggles;

/**
 * Boats in every MoreDyes color, named "boat_<color>". All colors share one entity type (moredyes:dyed_boat) that keeps
 * its color, and the client draws it from one grey texture in that color (client/DyedBoatRenderer), like the dyed
 * blocks. 1.18.2 has no chest boats.
 */
public final class DyedBoats
{
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITIES, Reference.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Reference.MOD_ID);

    public static final RegistryObject<EntityType<DyedBoat>> BOAT = ENTITIES.register("dyed_boat",
            () -> EntityType.Builder.<DyedBoat>of(DyedBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10)
                    .build(Reference.MOD_ID + ":dyed_boat"));

    /** The items by color index (ColorStrings.ALL); null when the config turns boats off. */
    public static final DyedBoatItem[] boats = new DyedBoatItem[ColorStrings.ALL.length];

    private DyedBoats() {}

    public static void register(IEventBus modBus)
    {
        if (!Toggles.boats)
        {
            for (String hex : ColorStrings.ALL)
            {
                Toggles.leftOut("boat_" + hex);
            }
            return;
        }
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        for (int i = 0; i < ColorStrings.ALL.length; i++)
        {
            final int color = i;
            ITEMS.register("boat_" + ColorStrings.ALL[i],
                    () -> boats[color] = new DyedBoatItem(color, new Item.Properties().stacksTo(1).tab(MoreDyes.tabTrees)));
        }
    }

    /** Every dyed boat item, for the client's item colors. */
    public static Iterable<RegistryObject<Item>> items()
    {
        return ITEMS.getEntries();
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
