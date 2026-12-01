package info.kg6jay.moredyes.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import info.kg6jay.moredyes.MoreDyes;
import info.kg6jay.moredyes.api.MoreDyesAPI;
import info.kg6jay.moredyes.block.MDBlock;
import info.kg6jay.moredyes.entity.EntityMDBoat;
import info.kg6jay.moredyes.handler.ConfigHandler;

public class MDItem {

    public static Item[] dye;
    /** Dyed signs in every color (see MDItemDyedSign). */
    public static Item sign;
    /** Dyed beds in every color (see MDItemDyedBed). */
    public static Item bed;
    /** Dyed boats in every color (see MDItemDyedBoat); null when the config leaves them out. */
    public static Item boat;

    public static void initialize() {
        dye = new Item[MDBlock.colors.length];
        for (int i = 0; i < MDBlock.colors.length; i++) {
            dye[i] = new MDItemDye(MDBlock.colorStrings[i], MDBlock.colors[i], i);
        }
        sign = new MDItemDyedSign();
        bed = new MDItemDyedBed();
        if (ConfigHandler.boats) {
            boat = new MDItemDyedBoat();
        }
    }

    public static void register() {
        for (Item item : dye) {
            GameRegistry.registerItem(item, item.getUnlocalizedName());
        }
        GameRegistry.registerItem(sign, "sign");
        GameRegistry.registerItem(bed, "dyedBed");
        if (boat != null) {
            GameRegistry.registerItem(boat, "dyedBoat");
            // Tracked like the vanilla boat: 80 blocks, every 3 ticks, with its speed.
            EntityRegistry.registerModEntity(EntityMDBoat.class, "dyedBoat", 0, MoreDyes.instance, 80, 3, true);
        }
    }

    public static void registerOreDict() {
        for (Item item : dye) {
            OreDictionary.registerOre("dye", new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
            OreDictionary.registerOre(MoreDyesAPI.ORE_DYES, new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
        }
    }
}
