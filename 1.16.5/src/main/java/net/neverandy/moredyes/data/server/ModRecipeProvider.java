package net.neverandy.moredyes.data.server;

import net.neverandy.moredyes.item.crafting.BedRecipe;
import net.minecraft.item.DyeColor;
import com.google.gson.JsonObject;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.data.CookingRecipeBuilder;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DirectoryCache;
import net.minecraft.data.IFinishedRecipe;
import net.minecraft.data.RecipeProvider;
import net.minecraft.data.ShapedRecipeBuilder;
import net.minecraft.data.ShapelessRecipeBuilder;
import net.minecraft.data.SingleItemRecipeBuilder;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.tags.ItemTags;
import net.neverandy.moredyes.item.crafting.KeepNbtShapelessRecipe;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.neverandy.moredyes.block.DyedShapes;
import net.neverandy.moredyes.data.condition.WallsEnabledCondition;
import net.neverandy.moredyes.block.MDBlock;
import net.neverandy.moredyes.entity.DyedBoats;
import net.neverandy.moredyes.item.DyedBoatItem;
import net.neverandy.moredyes.item.MDItem;
import net.neverandy.moredyes.reference.ColorStrings;
import net.neverandy.moredyes.reference.Reference;
import net.neverandy.moredyes.world.DyeTrees;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

    private Consumer<IFinishedRecipe> out;
    /** Every color of each washable type, by type ("wool"), and the vanilla item washing gives back. */
    private final Map<String, List<Block>> washing = new LinkedHashMap<>();
    private final Map<String, String> washedInto = new HashMap<>();

    public ModRecipeProvider(DataGenerator generatorIn)
    {
        super(generatorIn);
    }

    /** Recipes unlock without advancements, so none are written. */
    @Override
    protected void saveRecipeAdvancement(DirectoryCache cache, JsonObject json, Path path)
    {
    }

    @Override
    protected void registerRecipes(Consumer<IFinishedRecipe> consumer)
    {
        out = consumer;
        for (String[] mix : DYE_MIXES)
        {
            int color = Arrays.asList(ColorStrings.ALL).indexOf(mix[0]);
            ShapelessRecipeBuilder builder = ShapelessRecipeBuilder.shapelessRecipe(MDItem.dye[color], Integer.parseInt(mix[1]));
            for (int d = 2; d < mix.length; d++)
            {
                builder.addIngredient(mc(mix[d] + "_dye"));
            }
            builder.addCriterion("has_dye", hasItem(mc(mix[2] + "_dye"))).build(out, id("dye/" + mix[0]));
        }

        for (int i = 0; i < ColorStrings.ALL.length; i++)
        {
            ShapelessRecipeBuilder.shapelessRecipe(MDItem.dye[i]).addIngredient(MDBlock.tulipArray[i])
                    .addCriterion("has_tulip", hasItem(MDBlock.tulipArray[i])).build(out, id("dye/" + ColorStrings.ALL[i] + "_from_tulip"));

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
            ShapedRecipeBuilder.shapedRecipe(workbench).key('P', Ingredient.fromItems(allPlanks)).patternLine("PP").patternLine("PP")
                    .addCriterion("has_planks", hasItem(allPlanks[0])).build(out, id(name(workbench)));
            ShapelessRecipeBuilder.shapelessRecipe(workbench).addIngredient(Items.CRAFTING_TABLE).addIngredient(MDItem.dye[i])
                    .addCriterion("has_dye", hasItem(MDItem.dye[i])).build(out, id("dyeing/" + name(workbench)));
            washable(workbench, "crafting_table");

            Block chest = MDBlock.chestArray[i];
            ShapedRecipeBuilder.shapedRecipe(chest).key('P', Ingredient.fromItems(allPlanks)).patternLine("PPP").patternLine("P P").patternLine("PPP")
                    .addCriterion("has_planks", hasItem(allPlanks[0])).build(out, id(name(chest)));
            ShapelessRecipeBuilder.shapelessRecipe(chest).addIngredient(Items.CHEST).addIngredient(MDItem.dye[i])
                    .addCriterion("has_dye", hasItem(MDItem.dye[i])).build(out, id("dyeing/" + name(chest)));
            washable(chest, "chest");

            // Like vanilla: six planks and a stick make three signs.
            Block sign = MDBlock.signArray[i];
            ShapedRecipeBuilder.shapedRecipe(sign, 3).key('P', Ingredient.fromItems(allPlanks)).key('S', Items.STICK)
                    .patternLine("PPP").patternLine("PPP").patternLine(" S ")
                    .addCriterion("has_planks", hasItem(allPlanks[0])).build(out, id(name(sign)));
            dyeable(i, sign, "oak_sign");

            furnishings(i);

            Block shelf = MDBlock.bookshelfArray[i];
            ShapedRecipeBuilder.shapedRecipe(shelf).key('P', Ingredient.fromItems(allPlanks)).key('B', Items.BOOK)
                    .patternLine("PPP").patternLine("BBB").patternLine("PPP")
                    .addCriterion("has_planks", hasItem(allPlanks[0])).build(out, id(name(shelf)));
            dyeable(i, shelf, "bookshelf");

            // The vanilla piston recipe in dyed planks and dyed cobblestone of one color, and slime makes it sticky.
            Block piston = MDBlock.pistonArray[i];
            Block stickyPiston = MDBlock.stickyPistonArray[i];
            ShapedRecipeBuilder.shapedRecipe(piston).key('P', Ingredient.fromItems(allPlanks)).key('C', MDBlock.cobbleArray[i])
                    .key('I', Items.IRON_INGOT).key('R', Items.REDSTONE)
                    .patternLine("PPP").patternLine("CIC").patternLine("CRC")
                    .addCriterion("has_planks", hasItem(allPlanks[0])).build(out, id(name(piston)));
            ShapedRecipeBuilder.shapedRecipe(stickyPiston).key('S', Items.SLIME_BALL).key('P', piston)
                    .patternLine("S").patternLine("P")
                    .addCriterion("has_piston", hasItem(piston)).build(out, id(name(stickyPiston)));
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
            ShapedRecipeBuilder.shapedRecipe(MDBlock.quartzPillarArray[i], 2).key('Q', MDBlock.quartzArray[i]).patternLine("Q").patternLine("Q")
                    .addCriterion("has_block", hasItem(MDBlock.quartzArray[i])).build(out, id(name(MDBlock.quartzPillarArray[i])));
            ShapedRecipeBuilder.shapedRecipe(MDBlock.packedIceArray[i]).key('I', MDBlock.iceArray[i])
                    .patternLine("III").patternLine("III").patternLine("III")
                    .addCriterion("has_block", hasItem(MDBlock.iceArray[i])).build(out, id(name(MDBlock.packedIceArray[i])));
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
            ShapelessRecipeBuilder.shapelessRecipe(mc(washedInto.get(entry.getKey())))
                    .addIngredient(Ingredient.fromItems(dyed.toArray(new Block[0]))).addIngredient(Items.WATER_BUCKET)
                    .addCriterion("has_block", hasItem(dyed.get(0))).build(out, id("washing/" + entry.getKey()));
        }
        washing.clear();
    }

    /** The vanilla slab, stairs and wall recipes from the dyed full block, and the stonecutter for stone kinds. */
    private void shapes(int i, DyedShapes shapes)
    {
        Block full = shapes.full[i];
        Block slab = shapes.slabs[i];
        ShapedRecipeBuilder.shapedRecipe(slab, 6).key('#', full).patternLine("###")
                .addCriterion("has_block", hasItem(full)).build(out, id(name(slab)));
        boolean stone = full.getDefaultState().getMaterial() == Material.ROCK;
        if (stone)
        {
            stonecutting(full, slab, 2);
        }
        if (shapes.stairs.length > 0)
        {
            Block stairs = shapes.stairs[i];
            ShapedRecipeBuilder.shapedRecipe(stairs, 4).key('#', full).patternLine("#  ").patternLine("## ").patternLine("###")
                    .addCriterion("has_block", hasItem(full)).build(out, id(name(stairs)));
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
                    .addRecipe(ShapedRecipeBuilder.shapedRecipe(wall, 6).key('#', full).patternLine("###").patternLine("###")
                            .addCriterion("has_block", hasItem(full))::build)
                    .build(out, id(name(wall)));
            if (stone)
            {
                ConditionalRecipe.builder().addCondition(WallsEnabledCondition.INSTANCE)
                        .addRecipe(c -> SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(full), wall, 1)
                                .addCriterion("has_block", hasItem(full)).build(c, id("stonecutting/" + name(wall))))
                        .build(out, id("stonecutting/" + name(wall)));
            }
        }
        if (shapes.type.equals("quartz"))
        {
            // Two quartz slabs make chiseled quartz, like vanilla.
            Block chiseled = MDBlock.quartzChiseledArray[i];
            ShapedRecipeBuilder.shapedRecipe(chiseled).key('#', slab).patternLine("#").patternLine("#")
                    .addCriterion("has_slab", hasItem(slab)).build(out, id(name(chiseled)));
        }
    }

    /**
     * Eight dyed granite around a flint make eight speckled granite of that color, and speckled granite smelts (or is
     * cut) into smooth speckled granite. They wash back into vanilla granite and polished granite.
     */
    private void speckledGranite(Block granite, Block speckled, Block smooth)
    {
        ShapedRecipeBuilder.shapedRecipe(speckled, 8).key('G', granite).key('F', Items.FLINT)
                .patternLine("GGG").patternLine("GFG").patternLine("GGG")
                .addCriterion("has_block", hasItem(granite)).build(out, id(name(speckled)));
        smelt(speckled, smooth, 0.1F);
        stonecutting(speckled, smooth, 1);
        washable(speckled, "granite");
        washable(smooth, "polished_granite");
    }

    private void stonecutting(Block input, Block result, int count)
    {
        SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(input), result, count)
                .addCriterion("has_block", hasItem(input)).build(out, id("stonecutting/" + name(result)));
    }

    /** A dyed block and a vine make its mossy kind, like vanilla. */
    private void mossy(Block block, Block result)
    {
        ShapelessRecipeBuilder.shapelessRecipe(result).addIngredient(block).addIngredient(Items.VINE)
                .addCriterion("has_block", hasItem(block)).build(out, id(name(result)));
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
        ShapelessRecipeBuilder.shapelessRecipe(sapling).addIngredient(mc(wood + "_sapling")).addIngredient(MDItem.dye[i])
                .addCriterion("has_dye", hasItem(MDItem.dye[i])).build(out, id("dyeing/" + name(sapling)));
        washable(sapling, wood + "_sapling");

        ShapelessRecipeBuilder.shapelessRecipe(planks, 4).addIngredient(log)
                .addCriterion("has_log", hasItem(log)).build(out, id(name(planks)));
        ShapedRecipeBuilder.shapedRecipe(fence, 3).key('W', planks).key('#', Items.STICK).patternLine("W#W").patternLine("W#W")
                .addCriterion("has_planks", hasItem(planks)).build(out, id(name(fence)));
    }

    /** Eight vanilla blocks around a dye make eight dyed blocks, and water washes the color out again. */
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
        ShapelessRecipeBuilder.shapelessRecipe(solid).addIngredient(lamp)
                .addCriterion("has_lamp", hasItem(lamp)).build(out, id(name(solid)));
        ShapelessRecipeBuilder.shapelessRecipe(lamp).addIngredient(solid)
                .addCriterion("has_lamp", hasItem(solid)).build(out, id(name(lamp) + "_from_solid"));
        lamps(lamp, MDBlock.invertedLampArray[i]);
        lamps(solid, MDBlock.invertedSolidLampArray[i]);
    }

    /** A lamp and a redstone torch make the inverted lamp, which goes back to a normal one on its own. */
    private void lamps(Block lamp, Block inverted)
    {
        ShapelessRecipeBuilder.shapelessRecipe(inverted).addIngredient(lamp).addIngredient(Items.REDSTONE_TORCH)
                .addCriterion("has_lamp", hasItem(lamp)).build(out, id(name(inverted)));
        ShapelessRecipeBuilder.shapelessRecipe(lamp).addIngredient(inverted)
                .addCriterion("has_lamp", hasItem(inverted)).build(out, id(name(lamp) + "_from_inverted"));
        washable(inverted, "redstone_lamp");
    }

    private void panes(Block glass, Block pane)
    {
        ShapedRecipeBuilder.shapedRecipe(pane, 16).key('G', glass).patternLine("GGG").patternLine("GGG")
                .addCriterion("has_glass", hasItem(glass)).build(out, id(name(pane)));
    }

    /** Carpets, beds, banners and shulker boxes, made like vanilla's from dyed wool, or dyed from vanilla's. */
    private void furnishings(int i)
    {
        Block wool = MDBlock.woolArray[i];
        Block carpet = MDBlock.carpetArray[i];
        ShapedRecipeBuilder.shapedRecipe(carpet, 3).key('W', wool).patternLine("WW")
                .addCriterion("has_wool", hasItem(wool)).build(out, id(name(carpet)));
        dyeable(i, carpet, "white_carpet");

        Block bed = MDBlock.bedArray[i];
        // Beds remember their planks (see BedRecipe), also when they are dyed.
        bed(ShapedRecipeBuilder.shapedRecipe(bed).key('W', wool).key('P', ItemTags.PLANKS).patternLine("WWW").patternLine("PPP")
                .addCriterion("has_wool", hasItem(wool)), id(name(bed)));
        keepNbt(ShapelessRecipeBuilder.shapelessRecipe(bed).addIngredient(Ingredient.fromItems(Items.WHITE_BED, MDBlock.vanillaColorBed(DyeColor.WHITE)))
                .addIngredient(MDItem.dye[i]).addCriterion("has_dye", hasItem(MDItem.dye[i])), id("dyeing/" + name(bed)));
        washable(bed, "white_bed");
        if (i == 0)
        {
            // Vanilla's bed recipes, which give the More Dyes bed in the same color for planks other than oak.
            for (DyeColor color : DyeColor.values())
            {
                Item vanilla = mc(color.getTranslationKey() + "_bed");
                Item vanillaWool = mc(color.getTranslationKey() + "_wool");
                bed(ShapedRecipeBuilder.shapedRecipe(vanilla).key('W', vanillaWool).key('P', ItemTags.PLANKS).patternLine("WWW").patternLine("PPP")
                        .setGroup("bed").addCriterion("has_wool", hasItem(vanillaWool)), new ResourceLocation(color.getTranslationKey() + "_bed"));
            }
        }

        // Banners and shulker boxes keep their patterns and contents when they are dyed.
        Block banner = MDBlock.bannerArray[i];
        ShapedRecipeBuilder.shapedRecipe(banner).key('W', wool).key('S', Items.STICK).patternLine("WWW").patternLine("WWW").patternLine(" S ")
                .addCriterion("has_wool", hasItem(wool)).build(out, id(name(banner)));
        keepNbt(ShapelessRecipeBuilder.shapelessRecipe(banner).addIngredient(Items.WHITE_BANNER).addIngredient(MDItem.dye[i])
                .addCriterion("has_dye", hasItem(MDItem.dye[i])), id("dyeing/" + name(banner)));
        washable(banner, "white_banner");

        Block box = MDBlock.shulkerBoxArray[i];
        keepNbt(ShapelessRecipeBuilder.shapelessRecipe(box).addIngredient(ModItemTagsProvider.SHULKER_BOXES).addIngredient(MDItem.dye[i])
                .addCriterion("has_dye", hasItem(MDItem.dye[i])), id("dyeing/" + name(box)));
        if (i == 0)
        {
            keepNbt(ShapelessRecipeBuilder.shapelessRecipe(Items.SHULKER_BOX).addIngredient(Ingredient.fromItems(MDBlock.shulkerBoxArray))
                    .addIngredient(Items.WATER_BUCKET).addCriterion("has_block", hasItem(box)), id("washing/shulkerbox"));
        }
    }

    /** Saves a shapeless recipe as moredyes:crafting_shapeless_keep_nbt, so its result keeps its first ingredient's NBT. */
    private void keepNbt(ShapelessRecipeBuilder builder, ResourceLocation id)
    {
        builder.build(recipe -> out.accept(as(recipe, KeepNbtShapelessRecipe.SERIALIZER)), id);
    }

    /** Saves a bed recipe as moredyes:crafting_bed, so the bed remembers its planks. */
    private void bed(ShapedRecipeBuilder builder, ResourceLocation id)
    {
        builder.build(recipe -> out.accept(as(recipe, BedRecipe.SERIALIZER)), id);
    }

    /** The recipe, saved with another recipe type that reads the same JSON. */
    private static IFinishedRecipe as(IFinishedRecipe recipe, IRecipeSerializer<?> type)
    {
        return new IFinishedRecipe()
        {
            @Override
            public void serialize(JsonObject json)
            {
                recipe.serialize(json);
            }

            @Override
            public ResourceLocation getID()
            {
                return recipe.getID();
            }

            @Override
            public IRecipeSerializer<?> getSerializer()
            {
                return type;
            }

            @Override
            public JsonObject getAdvancementJson()
            {
                return recipe.getAdvancementJson();
            }

            @Override
            public ResourceLocation getAdvancementID()
            {
                return recipe.getAdvancementID();
            }
        };
    }

    /** Dyed boats: five dyed planks like a vanilla boat, or any boat (dyed or not) with a dye. */
    private void boats(int i)
    {
        DyedBoatItem boat = DyedBoats.boats[i];
        Block planks = MDBlock.oakPlankArray[i];
        ShapedRecipeBuilder.shapedRecipe(boat).key('P', planks).patternLine("P P").patternLine("PPP")
                .setGroup("boat").addCriterion("in_water", enteredBlock(Blocks.WATER)).build(out, id(boat.getRegistryName().getPath()));
        ShapelessRecipeBuilder.shapelessRecipe(boat).addIngredient(ItemTags.BOATS).addIngredient(MDItem.dye[i])
                .addCriterion("has_dye", hasItem(MDItem.dye[i])).build(out, id("dyeing/" + boat.getRegistryName().getPath()));
    }

    private void dyeable(int i, Block dyed, String vanilla)
    {
        ShapedRecipeBuilder.shapedRecipe(dyed, 8).key('S', mc(vanilla)).key('D', MDItem.dye[i])
                .patternLine("SSS").patternLine("SDS").patternLine("SSS")
                .addCriterion("has_dye", hasItem(MDItem.dye[i])).build(out, id("dyeing/" + name(dyed)));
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
        CookingRecipeBuilder.smeltingRecipe(Ingredient.fromItems(input), result, xp, 200)
                .addCriterion("has_block", hasItem(input)).build(out, id(name(result) + "_from_smelting"));
    }

    /** Four blocks in a square make four of the next block, like stone to stone bricks. */
    private void square(Block input, Block result)
    {
        ShapedRecipeBuilder.shapedRecipe(result, 4).key('S', input).patternLine("SS").patternLine("SS")
                .addCriterion("has_block", hasItem(input)).build(out, id(name(result)));
    }

    private void unpack(Block block, IItemProvider item)
    {
        ShapelessRecipeBuilder.shapelessRecipe(item, 9).addIngredient(block)
                .addCriterion("has_block", hasItem(block)).build(out, id("unpacking/" + name(block)));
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
        return block.getRegistryName().getPath();
    }
}
