package net.neverandy.moredyes.data.server;

import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.registries.ForgeRegistries;
import net.neverandy.moredyes.block.DyedShapes;
import net.neverandy.moredyes.block.MDBlock;
import net.neverandy.moredyes.entity.DyedBoats;
import net.neverandy.moredyes.item.DyedBoatItem;
import net.neverandy.moredyes.data.condition.WallsEnabledCondition;
import net.neverandy.moredyes.item.MDItem;
import net.neverandy.moredyes.item.crafting.BedRecipe;
import net.neverandy.moredyes.item.crafting.KeepNbtShapelessRecipe;
import net.neverandy.moredyes.reference.ColorStrings;
import net.neverandy.moredyes.reference.Reference;
import net.neverandy.moredyes.world.DyeTrees;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Every MoreDyes recipe, following 1.7.10:
 * <ul>
 * <li>dyes are mixed from two vanilla dyes, and a tulip makes one dye of its color. A pair that already makes a
 *     vanilla dye (white and blue make light blue) takes two of each instead, so the vanilla recipe keeps working;</li>
 * <li>eight vanilla blocks around a dye make eight dyed blocks ("dyeing/");</li>
 * <li>a dyed block with a water bucket gives the vanilla block back ("washing/");</li>
 * <li>dyed blocks turn into each other the way their vanilla blocks do (logs to planks, cobble to stone...).</li>
 * </ul>
 */
public class ModRecipeProvider extends RecipeProvider
{
    /** Result color, count, then the vanilla dyes mixed to make it. From 1.7.10's CraftManager. */
    private static final String[][] DYE_MIXES = {
        {"ecbf99", "2", "white", "orange"},
        {"d9a6ec", "2", "white", "magenta"},
        {"b3ccec", "2", "white", "light_blue"},
        {"f2f299", "2", "white", "yellow"},
        {"bfe68c", "2", "white", "lime"},
        {"f9bfd2", "2", "white", "pink"},
        {"cccccc", "2", "white", "light_gray"},
        {"a6bfcc", "2", "white", "cyan"},
        {"bf9fd9", "2", "white", "purple"},
        {"99a6d9", "4", "white", "white", "blue", "blue"},
        {"b3a699", "2", "white", "brown"},
        {"b3bf99", "4", "white", "white", "green", "green"},
        {"cc9999", "4", "white", "white", "red", "red"},
        {"c56685", "2", "orange", "magenta"},
        {"9f8c85", "2", "orange", "light_blue"},
        {"deb233", "2", "orange", "yellow"},
        {"aca526", "2", "orange", "lime"},
        {"e57f6c", "2", "orange", "pink"},
        {"92663f", "2", "orange", "gray"},
        {"b98c66", "2", "orange", "light_gray"},
        {"927f66", "2", "orange", "cyan"},
        {"ac5f72", "2", "orange", "purple"},
        {"866672", "2", "orange", "blue"},
        {"9f6633", "2", "orange", "brown"},
        {"9f7f33", "2", "orange", "green"},
        {"b95933", "2", "orange", "red"},
        {"794c26", "2", "orange", "black"},
        {"8c72d8", "2", "magenta", "light_blue"},
        {"cb9886", "2", "magenta", "yellow"},
        {"998c79", "2", "magenta", "lime"},
        {"d265bf", "2", "magenta", "pink"},
        {"7f4c92", "2", "magenta", "gray"},
        {"a672b9", "2", "magenta", "light_gray"},
        {"7f65b9", "2", "magenta", "cyan"},
        {"9946c5", "2", "magenta", "purple"},
        {"734cc5", "2", "magenta", "blue"},
        {"8c4c86", "2", "magenta", "brown"},
        {"8c6586", "2", "magenta", "green"},
        {"a64086", "2", "magenta", "red"},
        {"663379", "2", "magenta", "black"},
        {"a5bf86", "2", "light_blue", "yellow"},
        {"72b279", "2", "light_blue", "lime"},
        {"ac8cbf", "2", "light_blue", "pink"},
        {"597392", "2", "light_blue", "gray"},
        {"7f99b9", "2", "light_blue", "light_gray"},
        {"598cb9", "2", "light_blue", "cyan"},
        {"726cc5", "2", "light_blue", "purple"},
        {"4d73c5", "2", "light_blue", "blue"},
        {"667386", "2", "light_blue", "brown"},
        {"668c86", "2", "light_blue", "green"},
        {"7f6686", "2", "light_blue", "red"},
        {"405979", "2", "light_blue", "black"},
        {"b2d926", "2", "yellow", "lime"},
        {"ebb26c", "2", "yellow", "pink"},
        {"99993f", "2", "yellow", "gray"},
        {"bfbf66", "2", "yellow", "light_gray"},
        {"99b266", "2", "yellow", "cyan"},
        {"b29272", "2", "yellow", "purple"},
        {"8c9972", "2", "yellow", "blue"},
        {"a69933", "2", "yellow", "brown"},
        {"a6b233", "2", "yellow", "green"},
        {"bf8c33", "4", "yellow", "yellow", "red", "red"},
        {"7f7f26", "2", "yellow", "black"},
        {"b8a65f", "2", "lime", "pink"},
        {"668c32", "2", "lime", "gray"},
        {"8cb359", "2", "lime", "light_gray"},
        {"66a659", "2", "lime", "cyan"},
        {"7f5665", "2", "lime", "purple"},
        {"598c65", "2", "lime", "blue"},
        {"738c26", "2", "lime", "brown"},
        {"73a626", "2", "lime", "green"},
        {"8c8026", "2", "lime", "red"},
        {"4c7319", "2", "lime", "black"},
        {"864c5f", "2", "pink", "gray"},
        {"c6596c", "2", "pink", "light_gray"},
        {"ac7f6c", "2", "pink", "cyan"},
        {"ac666c", "4", "pink", "pink", "purple", "purple"},
        {"9366ab", "2", "pink", "blue"},
        {"b95fab", "2", "pink", "brown"},
        {"9f7f9f", "2", "pink", "green"},
        {"c68c9f", "2", "pink", "red"},
        {"9f6679", "2", "pink", "black"},
        {"727272", "2", "gray", "light_gray"},
        {"4c6572", "2", "gray", "cyan"},
        {"65467f", "2", "gray", "purple"},
        {"404c7f", "2", "gray", "blue"},
        {"594c40", "2", "gray", "brown"},
        {"596540", "2", "gray", "green"},
        {"724040", "2", "gray", "red"},
        {"333333", "2", "gray", "black"},
        {"738c99", "2", "light_gray", "cyan"},
        {"8c6ca5", "2", "light_gray", "purple"},
        {"6673a5", "2", "light_gray", "blue"},
        {"807366", "2", "light_gray", "brown"},
        {"808c66", "2", "light_gray", "green"},
        {"996666", "2", "light_gray", "red"},
        {"595959", "2", "light_gray", "black"},
        {"655fa5", "2", "cyan", "purple"},
        {"4066a5", "2", "cyan", "blue"},
        {"596666", "2", "cyan", "brown"},
        {"597f66", "2", "cyan", "green"},
        {"725966", "2", "cyan", "red"},
        {"334c59", "2", "cyan", "black"},
        {"5945b2", "2", "purple", "blue"},
        {"734573", "2", "purple", "brown"},
        {"735f73", "2", "purple", "green"},
        {"8c3973", "2", "purple", "red"},
        {"4c2c66", "2", "purple", "black"},
        {"4c4c73", "2", "blue", "brown"},
        {"4c6573", "4", "blue", "blue", "green", "green"},
        {"664073", "4", "blue", "blue", "red", "red"},
        {"263366", "2", "blue", "black"},
        {"403326", "2", "brown", "green"},
        {"7f4033", "2", "brown", "red"},
        {"666533", "2", "brown", "black"},
        {"7f5933", "2", "green", "red"},
        {"404c26", "2", "green", "black"},
        {"592626", "2", "red", "black"},
    };

    private static final RecipeCategory BLOCKS = RecipeCategory.BUILDING_BLOCKS;
    private static final RecipeCategory MISC = RecipeCategory.MISC;

    private Consumer<FinishedRecipe> out;
    /** Every color of each washable type, by type ("wool"), and the vanilla item washing gives back. */
    private final Map<String, List<Block>> washing = new LinkedHashMap<>();
    private final Map<String, String> washedInto = new HashMap<>();

    public ModRecipeProvider(PackOutput output)
    {
        super(output);
    }

    /** Recipes unlock without advancements, so none are written. */
    @Override
    protected CompletableFuture<?> saveAdvancement(CachedOutput output, FinishedRecipe recipe, JsonObject advancement)
    {
        return null;
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> consumer)
    {
        out = consumer;
        for (String[] mix : DYE_MIXES)
        {
            int color = Arrays.asList(ColorStrings.ALL).indexOf(mix[0]);
            ShapelessRecipeBuilder builder = ShapelessRecipeBuilder.shapeless(MISC, MDItem.dye[color], Integer.parseInt(mix[1]));
            for (int d = 2; d < mix.length; d++)
            {
                builder.requires(mc(mix[d] + "_dye"));
            }
            builder.unlockedBy("has_dye", has(mc(mix[2] + "_dye"))).save(out, id("dye/" + mix[0]));
        }

        for (int i = 0; i < ColorStrings.ALL.length; i++)
        {
            ShapelessRecipeBuilder.shapeless(MISC, MDItem.dye[i]).requires(MDBlock.tulipArray[i])
                    .unlockedBy("has_tulip", has(MDBlock.tulipArray[i])).save(out, id("dye/" + ColorStrings.ALL[i] + "_from_tulip"));

            dyeable(i, MDBlock.woolArray[i], "white_wool");
            dyeable(i, MDBlock.stoneArray[i], "stone");
            dyeable(i, MDBlock.cobbleArray[i], "cobblestone");
            dyeable(i, MDBlock.stonebrickArray[i], "stone_bricks");
            dyeable(i, MDBlock.stonebrickCrackedArray[i], "cracked_stone_bricks");
            dyeable(i, MDBlock.stonebrickCarvedArray[i], "chiseled_stone_bricks");
            dyeable(i, MDBlock.brickArray[i], "bricks");
            dyeable(i, MDBlock.clayArray[i], "clay");
            dyeable(i, MDBlock.hardenedClayArray[i], "terracotta");
            dyeable(i, MDBlock.coalArray[i], "coal_block");
            dyeable(i, MDBlock.lapisArray[i], "lapis_block");
            dyeable(i, MDBlock.redstoneArray[i], "redstone_block");
            dyeable(i, MDBlock.quartzArray[i], "quartz_block");
            dyeable(i, MDBlock.obsidianArray[i], "obsidian");
            dyeable(i, MDBlock.glowstoneArray[i], "glowstone");
            dyeable(i, MDBlock.soulsandArray[i], "soul_sand");
            dyeable(i, MDBlock.sandArray[i], "sand");
            dyeable(i, MDBlock.sandstoneArray[i], "sandstone");
            dyeable(i, MDBlock.sandstoneCarvedArray[i], "chiseled_sandstone");
            dyeable(i, MDBlock.sandstoneSmoothArray[i], "cut_sandstone");
            dyeable(i, MDBlock.glassArray[i], "glass");
            dyeable(i, MDBlock.andesiteArray[i], "andesite");
            dyeable(i, MDBlock.dioriteArray[i], "diorite");
            dyeable(i, MDBlock.concreteArray[i], "white_concrete");
            boats(i);
            dyeable(i, MDBlock.concretePowderArray[i], "white_concrete_powder");
            washable(MDBlock.glassFoggyArray[i], "glass");
            lamps(i);

            // Like the vanilla blocks
            smelt(MDBlock.cobbleArray[i], MDBlock.stoneArray[i], 0.1F);
            smelt(MDBlock.stonebrickArray[i], MDBlock.stonebrickCrackedArray[i], 0.1F);
            smelt(MDBlock.sandArray[i], MDBlock.glassArray[i], 0.1F);
            smelt(MDBlock.glassArray[i], MDBlock.glassFoggyArray[i], 0.1F);
            smelt(MDBlock.clayArray[i], MDBlock.hardenedClayArray[i], 0.35F);
            square(MDBlock.stoneArray[i], MDBlock.stonebrickArray[i]);
            square(MDBlock.sandArray[i], MDBlock.sandstoneArray[i]);
            square(MDBlock.sandstoneArray[i], MDBlock.sandstoneSmoothArray[i]);
            unpack(MDBlock.redstoneArray[i], Items.REDSTONE);
            unpack(MDBlock.lapisArray[i], Items.LAPIS_LAZULI);

            Block[] allPlanks = new Block[DyeTrees.WOODS.length];
            for (int w = 0; w < DyeTrees.WOODS.length; w++)
            {
                wood(i, DyeTrees.WOODS[w]);
                allPlanks[w] = DyeTrees.planks(DyeTrees.WOODS[w])[i];
            }

            Block workbench = MDBlock.workbenchArray[i];
            ShapedRecipeBuilder.shaped(MISC, workbench).define('P', Ingredient.of(allPlanks)).pattern("PP").pattern("PP")
                    .unlockedBy("has_planks", has(allPlanks[0])).save(out, id(name(workbench)));
            ShapelessRecipeBuilder.shapeless(MISC, workbench).requires(Items.CRAFTING_TABLE).requires(MDItem.dye[i])
                    .unlockedBy("has_dye", has(MDItem.dye[i])).save(out, id("dyeing/" + name(workbench)));
            washable(workbench, "crafting_table");

            Block chest = MDBlock.chestArray[i];
            ShapedRecipeBuilder.shaped(MISC, chest).define('P', Ingredient.of(allPlanks)).pattern("PPP").pattern("P P").pattern("PPP")
                    .unlockedBy("has_planks", has(allPlanks[0])).save(out, id(name(chest)));
            ShapelessRecipeBuilder.shapeless(MISC, chest).requires(Items.CHEST).requires(MDItem.dye[i])
                    .unlockedBy("has_dye", has(MDItem.dye[i])).save(out, id("dyeing/" + name(chest)));
            washable(chest, "chest");

            // Like vanilla: six planks and a stick make three signs.
            Block sign = MDBlock.signArray[i];
            ShapedRecipeBuilder.shaped(MISC, sign, 3).define('P', Ingredient.of(allPlanks)).define('S', Items.STICK)
                    .pattern("PPP").pattern("PPP").pattern(" S ")
                    .unlockedBy("has_planks", has(allPlanks[0])).save(out, id(name(sign)));
            dyeable(i, sign, "oak_sign");

            furnishings(i);

            Block shelf = MDBlock.bookshelfArray[i];
            ShapedRecipeBuilder.shaped(BLOCKS, shelf).define('P', Ingredient.of(allPlanks)).define('B', Items.BOOK)
                    .pattern("PPP").pattern("BBB").pattern("PPP")
                    .unlockedBy("has_planks", has(allPlanks[0])).save(out, id(name(shelf)));
            dyeable(i, shelf, "bookshelf");

            // The vanilla piston recipe in dyed planks and dyed cobblestone of one color, and slime makes it sticky.
            Block piston = MDBlock.pistonArray[i];
            Block stickyPiston = MDBlock.stickyPistonArray[i];
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, piston).define('P', Ingredient.of(allPlanks)).define('C', MDBlock.cobbleArray[i])
                    .define('I', Items.IRON_INGOT).define('R', Items.REDSTONE)
                    .pattern("PPP").pattern("CIC").pattern("CRC")
                    .unlockedBy("has_planks", has(allPlanks[0])).save(out, id(name(piston)));
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, stickyPiston).define('S', Items.SLIME_BALL).define('P', piston)
                    .pattern("S").pattern("P")
                    .unlockedBy("has_piston", has(piston)).save(out, id(name(stickyPiston)));
            dyeable(i, piston, "piston");
            dyeable(i, stickyPiston, "sticky_piston");

            // Six glass make sixteen panes, like vanilla; clear panes can also be dyed and washed.
            panes(MDBlock.glassArray[i], MDBlock.glassPaneArray[i]);
            panes(MDBlock.glassFoggyArray[i], MDBlock.glassFoggyPaneArray[i]);
            dyeable(i, MDBlock.glassPaneArray[i], "glass_pane");

            dyeable(i, MDBlock.graniteArray[i], "granite");
            dyeable(i, MDBlock.polishedAndesiteArray[i], "polished_andesite");
            dyeable(i, MDBlock.polishedDioriteArray[i], "polished_diorite");
            dyeable(i, MDBlock.polishedGraniteArray[i], "polished_granite");
            dyeable(i, MDBlock.endstoneArray[i], "end_stone");
            dyeable(i, MDBlock.mossyCobbleArray[i], "mossy_cobblestone");
            dyeable(i, MDBlock.mossyStonebrickArray[i], "mossy_stone_bricks");
            dyeable(i, MDBlock.quartzBricksArray[i], "quartz_bricks");
            dyeable(i, MDBlock.quartzChiseledArray[i], "chiseled_quartz_block");
            dyeable(i, MDBlock.quartzPillarArray[i], "quartz_pillar");
            dyeable(i, MDBlock.quartzSmoothArray[i], "smooth_quartz");
            dyeable(i, MDBlock.boneBlockArray[i], "bone_block");
            dyeable(i, MDBlock.gravelArray[i], "gravel");
            dyeable(i, MDBlock.iceArray[i], "ice");
            dyeable(i, MDBlock.packedIceArray[i], "packed_ice");
            dyeable(i, MDBlock.snowArray[i], "snow_block");
            square(MDBlock.andesiteArray[i], MDBlock.polishedAndesiteArray[i]);
            square(MDBlock.dioriteArray[i], MDBlock.polishedDioriteArray[i]);
            square(MDBlock.graniteArray[i], MDBlock.polishedGraniteArray[i]);
            speckledGranite(MDBlock.graniteArray[i], MDBlock.speckledGraniteArray[i], MDBlock.smoothSpeckledGraniteArray[i]);
            square(MDBlock.quartzArray[i], MDBlock.quartzBricksArray[i]);
            smelt(MDBlock.quartzArray[i], MDBlock.quartzSmoothArray[i], 0.1F);
            mossy(MDBlock.cobbleArray[i], MDBlock.mossyCobbleArray[i]);
            mossy(MDBlock.stonebrickArray[i], MDBlock.mossyStonebrickArray[i]);
            ShapedRecipeBuilder.shaped(BLOCKS, MDBlock.quartzPillarArray[i], 2).define('Q', MDBlock.quartzArray[i]).pattern("Q").pattern("Q")
                    .unlockedBy("has_block", has(MDBlock.quartzArray[i])).save(out, id(name(MDBlock.quartzPillarArray[i])));
            ShapedRecipeBuilder.shaped(BLOCKS, MDBlock.packedIceArray[i]).define('I', MDBlock.iceArray[i])
                    .pattern("III").pattern("III").pattern("III")
                    .unlockedBy("has_block", has(MDBlock.iceArray[i])).save(out, id(name(MDBlock.packedIceArray[i])));
            unpack(MDBlock.boneBlockArray[i], Items.BONE_MEAL);

            dyeable(i, MDBlock.soulSoilArray[i], "soul_soil");
            dyeable(i, MDBlock.basaltArray[i], "basalt");
            dyeable(i, MDBlock.polishedBasaltArray[i], "polished_basalt");
            dyeable(i, MDBlock.smoothStoneArray[i], "smooth_stone");
            dyeable(i, MDBlock.smoothSandstoneArray[i], "smooth_sandstone");
            dyeable(i, MDBlock.netherBrickArray[i], "nether_bricks");
            dyeable(i, MDBlock.netherBrickCrackedArray[i], "cracked_nether_bricks");
            dyeable(i, MDBlock.netherBrickChiseledArray[i], "chiseled_nether_bricks");
            dyeable(i, MDBlock.endStoneBrickArray[i], "end_stone_bricks");
            dyeable(i, MDBlock.glazedTerracottaArray[i], "white_glazed_terracotta");
            dyeable(i, MDBlock.netheriteArray[i], "netherite_block");
            dyeable(i, MDBlock.cryingObsidianArray[i], "crying_obsidian");
            dyeable(i, MDBlock.chainArray[i], "chain");
            square(MDBlock.basaltArray[i], MDBlock.polishedBasaltArray[i]);
            square(MDBlock.endstoneArray[i], MDBlock.endStoneBrickArray[i]);
            smelt(MDBlock.stoneArray[i], MDBlock.smoothStoneArray[i], 0.1F);
            smelt(MDBlock.sandstoneArray[i], MDBlock.smoothSandstoneArray[i], 0.1F);
            smelt(MDBlock.netherBrickArray[i], MDBlock.netherBrickCrackedArray[i], 0.1F);
            smelt(MDBlock.hardenedClayArray[i], MDBlock.glazedTerracottaArray[i], 0.1F);

            // Dyed flowers are for decoration; they don't make dye, or eight flowers and a dye would make eight dyes.
            for (int f = 0; f < MDBlock.SMALL_FLOWERS.length; f++)
            {
                dyeable(i, MDBlock.smallFlowerArrays[f][i], MDBlock.SMALL_FLOWERS[f][1]);
            }
            for (int f = 0; f < MDBlock.TALL_FLOWERS.length; f++)
            {
                dyeable(i, MDBlock.tallFlowerArrays[f][i], MDBlock.TALL_FLOWERS[f][1]);
            }

            for (DyedShapes shapes : DyedShapes.ALL)
            {
                shapes(i, shapes);
            }
        }

        // One washing recipe per type takes any of its colors, rather than one recipe file per color.
        for (Map.Entry<String, List<Block>> entry : washing.entrySet())
        {
            List<Block> dyed = entry.getValue();
            ShapelessRecipeBuilder.shapeless(BLOCKS, mc(washedInto.get(entry.getKey())))
                    .requires(Ingredient.of(dyed.toArray(new Block[0]))).requires(Items.WATER_BUCKET)
                    .unlockedBy("has_block", has(dyed.get(0))).save(out, id("washing/" + entry.getKey()));
        }
        washing.clear();
    }

    /** The vanilla slab, stairs and wall recipes from the dyed full block, and the stonecutter for stone kinds. */
    private void shapes(int i, DyedShapes shapes)
    {
        Block full = shapes.full[i];
        Block slab = shapes.slabs[i];
        ShapedRecipeBuilder.shaped(BLOCKS, slab, 6).define('#', full).pattern("###")
                .unlockedBy("has_block", has(full)).save(out, id(name(slab)));
        boolean stone = shapes.isStone();
        if (stone)
        {
            stonecutting(full, slab, 2);
        }
        if (shapes.stairs.length > 0)
        {
            Block stairs = shapes.stairs[i];
            ShapedRecipeBuilder.shaped(BLOCKS, stairs, 4).define('#', full).pattern("#  ").pattern("## ").pattern("###")
                    .unlockedBy("has_block", has(full)).save(out, id(name(stairs)));
            if (stone)
            {
                stonecutting(full, stairs, 1);
            }
        }
        if (shapes.walls.length > 0)
        {
            // Only loaded while walls are turned on, since the wall items don't exist otherwise.
            Block wall = shapes.walls[i];
            ConditionalRecipe.builder().addCondition(WallsEnabledCondition.INSTANCE)
                    .addRecipe(ShapedRecipeBuilder.shaped(BLOCKS, wall, 6).define('#', full).pattern("###").pattern("###")
                            .unlockedBy("has_block", has(full))::save)
                    .build(out, id(name(wall)));
            if (stone)
            {
                ConditionalRecipe.builder().addCondition(WallsEnabledCondition.INSTANCE)
                        .addRecipe(c -> SingleItemRecipeBuilder.stonecutting(Ingredient.of(full), BLOCKS, wall, 1)
                                .unlockedBy("has_block", has(full)).save(c, id("stonecutting/" + name(wall))))
                        .build(out, id("stonecutting/" + name(wall)));
            }
        }
        if (shapes.type.equals("quartz"))
        {
            // Two quartz slabs make chiseled quartz, like vanilla.
            Block chiseled = MDBlock.quartzChiseledArray[i];
            ShapedRecipeBuilder.shaped(BLOCKS, chiseled).define('#', slab).pattern("#").pattern("#")
                    .unlockedBy("has_slab", has(slab)).save(out, id(name(chiseled)));
        }
    }

    /**
     * Eight dyed granite around a flint make eight speckled granite of that color, and speckled granite smelts (or is
     * cut) into smooth speckled granite. They wash back into vanilla granite and polished granite.
     */
    private void speckledGranite(Block granite, Block speckled, Block smooth)
    {
        ShapedRecipeBuilder.shaped(BLOCKS, speckled, 8).define('G', granite).define('F', Items.FLINT)
                .pattern("GGG").pattern("GFG").pattern("GGG")
                .unlockedBy("has_block", has(granite)).save(out, id(name(speckled)));
        smelt(speckled, smooth, 0.1F);
        stonecutting(speckled, smooth, 1);
        washable(speckled, "granite");
        washable(smooth, "polished_granite");
    }

    private void stonecutting(Block input, Block result, int count)
    {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(input), BLOCKS, result, count)
                .unlockedBy("has_block", has(input)).save(out, id("stonecutting/" + name(result)));
    }

    /** A dyed block and a vine make its mossy kind, like vanilla. */
    private void mossy(Block block, Block result)
    {
        ShapelessRecipeBuilder.shapeless(BLOCKS, result).requires(block).requires(Items.VINE)
                .unlockedBy("has_block", has(block)).save(out, id(name(result)));
    }

    private void wood(int i, String wood)
    {
        Block log = DyeTrees.logs(wood)[i];
        Block planks = DyeTrees.planks(wood)[i];
        Block fence = DyeTrees.fences(wood)[i];
        Block sapling = DyeTrees.saplings(wood)[i];
        dyeable(i, log, wood + "_log");
        dyeable(i, planks, wood + "_planks");
        dyeable(i, DyeTrees.leaves(wood)[i], wood + "_leaves");
        dyeable(i, fence, wood + "_fence");
        ShapelessRecipeBuilder.shapeless(MISC, sapling).requires(mc(wood + "_sapling")).requires(MDItem.dye[i])
                .unlockedBy("has_dye", has(MDItem.dye[i])).save(out, id("dyeing/" + name(sapling)));
        washable(sapling, wood + "_sapling");

        ShapelessRecipeBuilder.shapeless(BLOCKS, planks, 4).requires(log)
                .unlockedBy("has_log", has(log)).save(out, id(name(planks)));
        ShapedRecipeBuilder.shaped(MISC, fence, 3).define('W', planks).define('#', Items.STICK).pattern("W#W").pattern("W#W")
                .unlockedBy("has_planks", has(planks)).save(out, id(name(fence)));
    }

    /**
     * Eight vanilla redstone lamps around a dye make dyed lamps, which turn into solid lamps and back on their own. A
     * lamp of either style and a redstone torch make the inverted lamp, which goes back to a normal one on its own.
     * They all wash back to the vanilla lamp.
     */
    private void lamps(int i)
    {
        Block lamp = MDBlock.lampArray[i];
        Block solid = MDBlock.solidLampArray[i];
        dyeable(i, lamp, "redstone_lamp");
        washable(solid, "redstone_lamp");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, solid).requires(lamp)
                .unlockedBy("has_lamp", has(lamp)).save(out, id(name(solid)));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, lamp).requires(solid)
                .unlockedBy("has_lamp", has(solid)).save(out, id(name(lamp) + "_from_solid"));
        lamps(lamp, MDBlock.invertedLampArray[i]);
        lamps(solid, MDBlock.invertedSolidLampArray[i]);
    }

    /** A lamp and a redstone torch make the inverted lamp, which goes back to a normal one on its own. */
    private void lamps(Block lamp, Block inverted)
    {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, inverted).requires(lamp).requires(Items.REDSTONE_TORCH)
                .unlockedBy("has_lamp", has(lamp)).save(out, id(name(inverted)));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, lamp).requires(inverted)
                .unlockedBy("has_lamp", has(inverted)).save(out, id(name(lamp) + "_from_inverted"));
        washable(inverted, "redstone_lamp");
    }

    private void panes(Block glass, Block pane)
    {
        ShapedRecipeBuilder.shaped(MISC, pane, 16).define('G', glass).pattern("GGG").pattern("GGG")
                .unlockedBy("has_glass", has(glass)).save(out, id(name(pane)));
    }

    /** Carpets, beds, banners and shulker boxes, made like vanilla's from dyed wool, or dyed from vanilla's. */
    private void furnishings(int i)
    {
        Block wool = MDBlock.woolArray[i];
        Block carpet = MDBlock.carpetArray[i];
        ShapedRecipeBuilder.shaped(MISC, carpet, 3).define('W', wool).pattern("WW")
                .unlockedBy("has_wool", has(wool)).save(out, id(name(carpet)));
        dyeable(i, carpet, "white_carpet");

        // Beds remember their planks (see BedRecipe), also when they are dyed.
        Block bed = MDBlock.bedArray[i];
        bed(ShapedRecipeBuilder.shaped(MISC, bed).define('W', wool).define('P', ItemTags.PLANKS).pattern("WWW").pattern("PPP")
                .unlockedBy("has_wool", has(wool)), id(name(bed)));
        keepNbt(ShapelessRecipeBuilder.shapeless(MISC, bed).requires(Ingredient.of(Items.WHITE_BED, MDBlock.vanillaColorBed(DyeColor.WHITE)))
                .requires(MDItem.dye[i]).unlockedBy("has_dye", has(MDItem.dye[i])), id("dyeing/" + name(bed)));
        washable(bed, "white_bed");
        if (i == 0)
        {
            // Vanilla's bed recipes, which give the More Dyes bed in the same color for planks other than oak.
            for (DyeColor color : DyeColor.values())
            {
                Item vanilla = mc(color.getName() + "_bed");
                Item vanillaWool = mc(color.getName() + "_wool");
                bed(ShapedRecipeBuilder.shaped(MISC, vanilla).define('W', vanillaWool).define('P', ItemTags.PLANKS).pattern("WWW").pattern("PPP")
                        .group("bed").unlockedBy("has_wool", has(vanillaWool)), new ResourceLocation(color.getName() + "_bed"));
            }
        }

        // Banners and shulker boxes keep their patterns and contents when they are dyed.
        Block banner = MDBlock.bannerArray[i];
        ShapedRecipeBuilder.shaped(MISC, banner).define('W', wool).define('S', Items.STICK).pattern("WWW").pattern("WWW").pattern(" S ")
                .unlockedBy("has_wool", has(wool)).save(out, id(name(banner)));
        keepNbt(ShapelessRecipeBuilder.shapeless(MISC, banner).requires(Items.WHITE_BANNER).requires(MDItem.dye[i])
                .unlockedBy("has_dye", has(MDItem.dye[i])), id("dyeing/" + name(banner)));
        washable(banner, "white_banner");

        Block box = MDBlock.shulkerBoxArray[i];
        keepNbt(ShapelessRecipeBuilder.shapeless(MISC, box).requires(ModItemTagsProvider.SHULKER_BOXES).requires(MDItem.dye[i])
                .unlockedBy("has_dye", has(MDItem.dye[i])), id("dyeing/" + name(box)));
        if (i == 0)
        {
            keepNbt(ShapelessRecipeBuilder.shapeless(MISC, Items.SHULKER_BOX).requires(Ingredient.of(MDBlock.shulkerBoxArray))
                    .requires(Items.WATER_BUCKET).unlockedBy("has_block", has(box)), id("washing/shulkerbox"));
        }
    }

    /** Saves a shapeless recipe as moredyes:crafting_shapeless_keep_nbt, so its result keeps its first ingredient's NBT. */
    private void keepNbt(ShapelessRecipeBuilder builder, ResourceLocation id)
    {
        builder.save(recipe -> out.accept(as(recipe, KeepNbtShapelessRecipe.SERIALIZER)), id);
    }

    /** Saves a bed recipe as moredyes:crafting_bed, so the bed remembers its planks. */
    private void bed(ShapedRecipeBuilder builder, ResourceLocation id)
    {
        builder.save(recipe -> out.accept(as(recipe, BedRecipe.SERIALIZER)), id);
    }

    /** The recipe, saved with another recipe type that reads the same JSON. */
    private static FinishedRecipe as(FinishedRecipe recipe, RecipeSerializer<?> type)
    {
        return new FinishedRecipe()
        {
            @Override
            public void serializeRecipeData(JsonObject json)
            {
                recipe.serializeRecipeData(json);
            }

            @Override
            public ResourceLocation getId()
            {
                return recipe.getId();
            }

            @Override
            public RecipeSerializer<?> getType()
            {
                return type;
            }

            @Override
            public JsonObject serializeAdvancement()
            {
                return recipe.serializeAdvancement();
            }

            @Override
            public ResourceLocation getAdvancementId()
            {
                return recipe.getAdvancementId();
            }
        };
    }

    /** Eight vanilla blocks around a dye make eight dyed blocks, and water washes the color out again. */
    /**
     * Dyed boats: five dyed planks like a vanilla boat, a dyed boat and a chest for a chest boat, or any boat (dyed or
     * not) with a dye.
     */
    private void boats(int i)
    {
        DyedBoatItem boat = DyedBoats.boats[i];
        DyedBoatItem chestBoat = DyedBoats.chestBoats[i];
        Block planks = MDBlock.oakPlankArray[i];
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, boat).define('P', planks).pattern("P P").pattern("PPP")
                .group("boat").unlockedBy("in_water", insideOf(Blocks.WATER)).save(out, id(name(boat)));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, chestBoat).requires(Items.CHEST).requires(boat)
                .group("chest_boat").unlockedBy("has_boat", has(boat)).save(out, id(name(chestBoat)));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, boat).requires(ModItemTagsProvider.BOATS).requires(MDItem.dye[i])
                .unlockedBy("has_dye", has(MDItem.dye[i])).save(out, id("dyeing/" + name(boat)));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, chestBoat).requires(ItemTags.CHEST_BOATS).requires(MDItem.dye[i])
                .unlockedBy("has_dye", has(MDItem.dye[i])).save(out, id("dyeing/" + name(chestBoat)));
    }

    private static String name(Item item)
    {
        return ForgeRegistries.ITEMS.getKey(item).getPath();
    }

    private void dyeable(int i, Block dyed, String vanilla)
    {
        ShapedRecipeBuilder.shaped(BLOCKS, dyed, 8).define('S', mc(vanilla)).define('D', MDItem.dye[i])
                .pattern("SSS").pattern("SDS").pattern("SSS")
                .unlockedBy("has_dye", has(MDItem.dye[i])).save(out, id("dyeing/" + name(dyed)));
        washable(dyed, vanilla);
    }

    private void washable(Block dyed, String vanilla)
    {
        String name = name(dyed);
        // Registry names look like "<type>_<color>".
        String type = name.substring(0, name.lastIndexOf('_'));
        washing.computeIfAbsent(type, t -> new ArrayList<>()).add(dyed);
        washedInto.put(type, vanilla);
    }

    private void smelt(Block input, Block result, float xp)
    {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), BLOCKS, result, xp, 200)
                .unlockedBy("has_block", has(input)).save(out, id(name(result) + "_from_smelting"));
    }

    /** Four blocks in a square make four of the next block, like stone to stone bricks. */
    private void square(Block input, Block result)
    {
        ShapedRecipeBuilder.shaped(BLOCKS, result, 4).define('S', input).pattern("SS").pattern("SS")
                .unlockedBy("has_block", has(input)).save(out, id(name(result)));
    }

    private void unpack(Block block, ItemLike item)
    {
        ShapelessRecipeBuilder.shapeless(MISC, item, 9).requires(block)
                .unlockedBy("has_block", has(block)).save(out, id("unpacking/" + name(block)));
    }

    private static Item mc(String name)
    {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", name));
        if (item == null || item == Items.AIR)
        {
            throw new IllegalArgumentException("No vanilla item " + name);
        }
        return item;
    }

    private static ResourceLocation id(String path)
    {
        return new ResourceLocation(Reference.MOD_ID, path);
    }

    private static String name(Block block)
    {
        return ForgeRegistries.BLOCKS.getKey(block).getPath();
    }
}
