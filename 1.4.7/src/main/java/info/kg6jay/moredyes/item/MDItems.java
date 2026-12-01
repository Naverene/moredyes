package info.kg6jay.moredyes.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.Configuration;
import net.minecraftforge.oredict.OreDictionary;

public final class MDItems {

    public static Item dye;
    /** The dyed boat (see ItemDyedBoat); null when the config leaves boats out. */
    public static Item boat;

    private MDItems() {}

    public static void init(Configuration config) {
        dye = new ItemMoreDye(config.getItem("dye", 25600).getInt());
        // Any recipe that takes "dye" accepts a More Dyes dye.
        OreDictionary.registerOre("dye", new ItemStack(dye, 1, -1));
        if (config.get(Configuration.CATEGORY_GENERAL, "Boats", true,
            "Set to false to leave out the dyed boats; restart the game after changing it.").getBoolean(true)) {
            boat = new ItemDyedBoat(config.getItem("dyedBoat", 25602).getInt());
        }
    }
}
