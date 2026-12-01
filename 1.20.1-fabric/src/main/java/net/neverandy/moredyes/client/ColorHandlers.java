package net.neverandy.moredyes.client;

import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neverandy.moredyes.api.MoreDyesAPI;
import net.neverandy.moredyes.block.MDBlock;
import net.neverandy.moredyes.entity.DyedBoats;
import net.neverandy.moredyes.item.MDItem;
import net.neverandy.moredyes.item.MDItemDye;
import net.neverandy.moredyes.reference.Reference;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Colors every dyed block and item. Their textures are grey (textures/block/tinted), and the game multiplies
 * the faces a model marks with tintindex 0 by the color returned here, the same way it colors grass.
 * The color is the hex code in the registry name, such as "wool_334c59" or "334c59_dye".
 */
public final class ColorHandlers
{
    private static final Pattern HEX = Pattern.compile("(?:^|_)([0-9a-f]{6})(?:_|$)");
    private static final int WHITE = 0xFFFFFF;

    private ColorHandlers() {}

    /** The color a dyed block is drawn in: the dye color in its registry name, or white if it has none. */
    public static int colorOf(ResourceLocation name)
    {
        Matcher matcher = HEX.matcher(name.getPath());
        return matcher.find() ? vivid(Integer.parseInt(matcher.group(1), 16)) : WHITE;
    }

    /** The color a More Dyes block is drawn in, or -1 for any other block (such as a vanilla one). */
    public static int tintOf(Block block)
    {
        ResourceLocation name = BuiltInRegistries.BLOCK.getKey(block);
        return !Reference.MOD_ID.equals(name.getNamespace()) ? -1 : colorOf(name);
    }

    /**
     * The color a lit lamp is drawn in (tint index 1 of its model): the dye color brightened, keeping its hue, until
     * its brightest channel is full or it is 60% brighter. Dark colors stay darker than light ones, so lamps of
     * different shades still differ.
     */
    public static int glow(int rgb)
    {
        int r = rgb >> 16 & 0xFF, g = rgb >> 8 & 0xFF, b = rgb & 0xFF;
        int max = Math.max(1, Math.max(r, Math.max(g, b)));
        int percent = Math.min(160, 255 * 100 / max);
        return r * percent / 100 << 16 | g * percent / 100 << 8 | b * percent / 100;
    }

    /**
     * The palette comes from the muted 1.7 colors, so it is drawn more saturated and brighter, closer to the modern dyes.
     * The registry names keep the original hex, so worlds are unaffected.
     */
    public static int vivid(int rgb)
    {
        return MoreDyesAPI.displayColor(rgb);
    }

    public static void register()
    {
        for (Block block : MDBlock.BLOCKS)
        {
            int color = colorOf(BuiltInRegistries.BLOCK.getKey(block));
            ColorProviderRegistry.BLOCK.register((state, level, pos, tintIndex) -> tintIndex == 0 ? color : tintIndex == 1 ? glow(color) : WHITE, block);
        }
        for (Item item : MDBlock.ITEMS)
        {
            int color = colorOf(BuiltInRegistries.ITEM.getKey(item));
            ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? color : tintIndex == 1 ? glow(color) : WHITE, item);
        }
        for (MDItemDye dye : MDItem.dye)
        {
            int color = colorOf(BuiltInRegistries.ITEM.getKey(dye));
            ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? color : WHITE, dye);
        }
        // Dyed boats: layer 0 is the boat, layer 1 a chest boat's chest in its own colors.
        for (Item[] boats : new Item[][] {DyedBoats.boats, DyedBoats.chestBoats})
        {
            for (Item boat : boats)
            {
                if (boat != null)
                {
                    int color = colorOf(BuiltInRegistries.ITEM.getKey(boat));
                    ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? color : WHITE, boat);
                }
            }
        }
    }
}
