package info.kg6jay.moredyes.recipe;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import cpw.mods.fml.common.registry.GameRegistry;
import info.kg6jay.moredyes.block.IBlockColored;
import info.kg6jay.moredyes.block.MDBlock;
import info.kg6jay.moredyes.block.MDBlockColored;
import info.kg6jay.moredyes.item.MDItem;
import info.kg6jay.moredyes.utility.ColorIndex;

public class CraftManager {

    public static void addCraftingRecipes() {
        ItemStack dyeWhite = new ItemStack(Items.dye, 1, 15);
        ItemStack dyeOrange = new ItemStack(Items.dye, 1, 14);
        ItemStack dyeMagenta = new ItemStack(Items.dye, 1, 13);
        ItemStack dyeLightBlue = new ItemStack(Items.dye, 1, 12);
        ItemStack dyeYellow = new ItemStack(Items.dye, 1, 11);
        ItemStack dyeLime = new ItemStack(Items.dye, 1, 10);
        ItemStack dyePink = new ItemStack(Items.dye, 1, 9);
        ItemStack dyeGray = new ItemStack(Items.dye, 1, 8);
        ItemStack dyeLightGray = new ItemStack(Items.dye, 1, 7);
        ItemStack dyeCyan = new ItemStack(Items.dye, 1, 6);
        ItemStack dyePurple = new ItemStack(Items.dye, 1, 5);
        ItemStack dyeLapis = new ItemStack(Items.dye, 1, 4);
        ItemStack dyeBrown = new ItemStack(Items.dye, 1, 3);
        ItemStack dyeGreen = new ItemStack(Items.dye, 1, 2);
        ItemStack dyeRed = new ItemStack(Items.dye, 1, 1);
        ItemStack dyeBlack = new ItemStack(Items.dye, 1, 0);
        // A pair that already makes a vanilla dye (bone meal and lapis make light blue) takes two of each, so the
        // vanilla recipe keeps working.
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 0), dyeWhite, dyeOrange);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 1), dyeWhite, dyeMagenta);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 2), dyeWhite, dyeLightBlue);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 3), dyeWhite, dyeYellow);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 4), dyeWhite, dyeLime);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 5), dyeWhite, dyePink);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 6), dyeWhite, dyeLightGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 7), dyeWhite, dyeCyan);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 8), dyeWhite, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 4, 9), dyeWhite, dyeWhite, dyeLapis, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 2, 10), dyeWhite, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 4, 11), dyeWhite, dyeWhite, dyeGreen, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[0], 4, 12), dyeWhite, dyeWhite, dyeRed, dyeRed);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 0), dyeOrange, dyeMagenta);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 1), dyeOrange, dyeLightBlue);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 2), dyeOrange, dyeYellow);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 3), dyeOrange, dyeLime);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 4), dyeOrange, dyePink);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 5), dyeOrange, dyeGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 6), dyeOrange, dyeLightGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 7), dyeOrange, dyeCyan);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 8), dyeOrange, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 9), dyeOrange, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 10), dyeOrange, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 11), dyeOrange, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 12), dyeOrange, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[1], 2, 13), dyeOrange, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 0), dyeMagenta, dyeLightBlue);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 1), dyeMagenta, dyeYellow);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 2), dyeMagenta, dyeLime);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 3), dyeMagenta, dyePink);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 4), dyeMagenta, dyeGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 5), dyeMagenta, dyeLightGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 6), dyeMagenta, dyeCyan);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 7), dyeMagenta, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 8), dyeMagenta, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 9), dyeMagenta, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 10), dyeMagenta, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 11), dyeMagenta, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[2], 2, 12), dyeMagenta, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 0), dyeLightBlue, dyeYellow);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 1), dyeLightBlue, dyeLime);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 2), dyeLightBlue, dyePink);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 3), dyeLightBlue, dyeGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 4), dyeLightBlue, dyeLightGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 5), dyeLightBlue, dyeCyan);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 6), dyeLightBlue, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 7), dyeLightBlue, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 8), dyeLightBlue, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 9), dyeLightBlue, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 10), dyeLightBlue, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[3], 2, 11), dyeLightBlue, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 0), dyeYellow, dyeLime);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 1), dyeYellow, dyePink);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 2), dyeYellow, dyeGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 3), dyeYellow, dyeLightGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 4), dyeYellow, dyeCyan);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 5), dyeYellow, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 6), dyeYellow, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 7), dyeYellow, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 8), dyeYellow, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 4, 9), dyeYellow, dyeYellow, dyeRed, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[4], 2, 10), dyeYellow, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 0), dyeLime, dyePink);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 1), dyeLime, dyeGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 2), dyeLime, dyeLightGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 3), dyeLime, dyeCyan);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 4), dyeLime, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 5), dyeLime, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 6), dyeLime, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 7), dyeLime, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 8), dyeLime, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[5], 2, 9), dyeLime, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[6], 2, 0), dyePink, dyeGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[6], 2, 1), dyePink, dyeLightGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[6], 2, 2), dyePink, dyeCyan);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[6], 4, 3), dyePink, dyePink, dyePurple, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[6], 2, 4), dyePink, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[6], 2, 5), dyePink, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[6], 2, 6), dyePink, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[6], 2, 7), dyePink, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[6], 2, 8), dyePink, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[7], 2, 0), dyeGray, dyeLightGray);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[7], 2, 1), dyeGray, dyeCyan);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[7], 2, 2), dyeGray, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[7], 2, 3), dyeGray, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[7], 2, 4), dyeGray, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[7], 2, 5), dyeGray, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[7], 2, 6), dyeGray, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[7], 2, 7), dyeGray, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[8], 2, 0), dyeLightGray, dyeCyan);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[8], 2, 1), dyeLightGray, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[8], 2, 2), dyeLightGray, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[8], 2, 3), dyeLightGray, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[8], 2, 4), dyeLightGray, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[8], 2, 5), dyeLightGray, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[8], 2, 6), dyeLightGray, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[9], 2, 0), dyeCyan, dyePurple);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[9], 2, 1), dyeCyan, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[9], 2, 2), dyeCyan, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[9], 2, 3), dyeCyan, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[9], 2, 4), dyeCyan, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[9], 2, 5), dyeCyan, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[10], 2, 0), dyePurple, dyeLapis);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[10], 2, 1), dyePurple, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[10], 2, 2), dyePurple, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[10], 2, 3), dyePurple, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[10], 2, 4), dyePurple, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[11], 2, 0), dyeLapis, dyeBrown);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[11], 4, 1), dyeLapis, dyeLapis, dyeGreen, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[11], 4, 2), dyeLapis, dyeLapis, dyeRed, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[11], 2, 3), dyeLapis, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[12], 2, 0), dyeBrown, dyeGreen);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[12], 2, 1), dyeBrown, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[12], 2, 2), dyeBrown, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[13], 2, 0), dyeGreen, dyeRed);
        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[13], 2, 1), dyeGreen, dyeBlack);

        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.dye[14], 2, 0), dyeRed, dyeBlack);

        // TODO: Add recipes for all the rest of the dyes.

        for (int a = 0; a < MDBlock.wool.length; a++) {
            for (int i = 0; i <= ((MDBlockColored) MDBlock.wool[a]).getMaxMeta(); i++) {
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapelessOreRecipe(
                            new ItemStack(MDBlock.wool[a], 1, i),
                            new ItemStack(MDItem.dye[a], 1, i),
                            "blockWool"));
                GameRegistry
                    .addShapelessRecipe(new ItemStack(MDItem.dye[a], 1, i), new ItemStack(MDBlock.tulip[a], 1, i));

                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.stoneBrick[a], 4, i),
                    "SS",
                    "SS",
                    'S',
                    new ItemStack(MDBlock.stone[a], 1, i));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.stoneBrick[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            new ItemStack(Blocks.stonebrick, 1, 0),
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.stone[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            "stone",
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.cobble[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            "cobblestone",
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.redstone[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            "blockRedstone",
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.lapis[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            Blocks.lapis_block,
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.glowstone[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            Blocks.glowstone,
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.clay[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            "stainedClay",
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.clay[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            Blocks.stained_hardened_clay,
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.obsidian[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            Blocks.obsidian,
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.soulsand[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            Blocks.soul_sand,
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.quartz[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            "blockQuartz",
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.coal[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            "blockCoal",
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                CraftingManager.getInstance()
                    .getRecipeList()
                    .add(
                        new ShapedOreRecipe(
                            new ItemStack(MDBlock.plank[a], 8, i),
                            "SSS",
                            "SDS",
                            "SSS",
                            'S',
                            "plankWood",
                            'D',
                            new ItemStack(MDItem.dye[a], 1, i)));
                GameRegistry.addShapelessRecipe(
                    new ItemStack(MDBlock.sapling[a], 1, i),
                    new ItemStack(MDItem.dye[a], 1, i),
                    new ItemStack(Blocks.sapling, 1, 0));
                GameRegistry
                    .addShapelessRecipe(new ItemStack(MDBlock.plank[a], 4, i), new ItemStack(MDBlock.log[a], 1, i));
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.glassClear[a], 8, i),
                    "GGG",
                    "GDG",
                    "GGG",
                    'G',
                    new ItemStack(Blocks.glass),
                    'D',
                    new ItemStack(MDItem.dye[a], 1, i));
                GameRegistry
                    .addShapelessRecipe(new ItemStack(Items.redstone, 9), new ItemStack(MDBlock.redstone[a], 1, i));
                GameRegistry.addShapelessRecipe(new ItemStack(Items.dye, 9, 4), new ItemStack(MDBlock.lapis[a], 1, i));
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.stoneBrickCarved[a], 8, i),
                    "SSS",
                    "SDS",
                    "SSS",
                    'S',
                    new ItemStack(Blocks.stonebrick, 1, 3),
                    'D',
                    new ItemStack(MDItem.dye[a], 1, i));
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.sand[a], 8, i),
                    "SSS",
                    "SDS",
                    "SSS",
                    'S',
                    new ItemStack(Blocks.sand),
                    'D',
                    new ItemStack(MDItem.dye[a], 1, i));
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.brick[a], 8, i),
                    "SSS",
                    "SDS",
                    "SSS",
                    'S',
                    new ItemStack(Blocks.brick_block),
                    'D',
                    new ItemStack(MDItem.dye[a], 1, i));
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.hardenedClay[a], 8, i),
                    "SSS",
                    "SDS",
                    "SSS",
                    'S',
                    new ItemStack(Blocks.hardened_clay),
                    'D',
                    new ItemStack(MDItem.dye[a], 1, i));

            }
        }
        // --- Chests, crafting tables and the blocks that had no recipe ---
        for (int a = 0; a < MDBlock.chest.length; a++) {
            for (int i = 0; i <= ((IBlockColored) MDBlock.chest[a]).getMaxMeta(); i++) {
                ItemStack plank = new ItemStack(MDBlock.plank[a], 1, i);
                ItemStack dye = new ItemStack(MDItem.dye[a], 1, i);

                // Dyed planks are registered as "plankWood", so the vanilla chest and crafting table recipes also
                // match them. Put these recipes first so a single shade of planks gives the dyed version.
                addPriorityRecipe(
                    new ShapedOreRecipe(new ItemStack(MDBlock.chest[a], 1, i), "PPP", "P P", "PPP", 'P', plank));
                addPriorityRecipe(
                    new ShapedOreRecipe(new ItemStack(MDBlock.workbench[a], 1, i), "PP", "PP", 'P', plank));

                // Dyeing the vanilla blocks
                GameRegistry
                    .addShapelessRecipe(new ItemStack(MDBlock.chest[a], 1, i), new ItemStack(Blocks.chest), dye);
                GameRegistry.addShapelessRecipe(
                    new ItemStack(MDBlock.workbench[a], 1, i),
                    new ItemStack(Blocks.crafting_table),
                    dye);

                // Blocks that had no recipe yet: eight vanilla blocks around a dye
                addSurroundRecipe(MDBlock.stoneBrickCracked[a], i, new ItemStack(Blocks.stonebrick, 1, 2), dye);
                addSurroundRecipe(MDBlock.sandstone[a], i, new ItemStack(Blocks.sandstone), dye);
                addSurroundRecipe(MDBlock.bookshelf[a], i, new ItemStack(Blocks.bookshelf), dye);
                addSurroundRecipe(MDBlock.glassClearPane[a], i, new ItemStack(Blocks.glass_pane), dye);
                // Any mod's diorite can be dyed
                GameRegistry.addRecipe(
                    new ShapedOreRecipe(
                        new ItemStack(MDBlock.diorite[a], 8, i),
                        "SSS",
                        "SDS",
                        "SSS",
                        'S',
                        "stoneDiorite",
                        'D',
                        dye));

                // Glass panes from dyed glass, like vanilla (six glass make sixteen panes)
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.glassClearPane[a], 16, i),
                    "GGG",
                    "GGG",
                    'G',
                    new ItemStack(MDBlock.glassClear[a], 1, i));
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.glassFoggyPane[a], 16, i),
                    "GGG",
                    "GGG",
                    'G',
                    new ItemStack(MDBlock.glassFoggy[a], 1, i));
            }
        }
        CraftingManager.getInstance()
            .getRecipeList()
            .add(new ShapelessOreRecipe(new ItemStack(Items.coal, 9, 0), "blockCoal"));

        addNewerBlockRecipes();
        addMissingBlockRecipes();
        addFurnishingRecipes();
        addShapeRecipes();
    }

    /**
     * The blocks from newer Minecraft versions. Where a block has a vanilla recipe made from blocks this mod dyes, the
     * same recipe works with dyed blocks of one shade (four dyed granite make four dyed polished granite). Blocks
     * that have a vanilla or plain version are dyed like the other blocks: eight around a dye. The rest have recipes
     * of their own, noted below.
     */
    private static void addNewerBlockRecipes() {
        for (int a = 0; a < MDBlock.colors.length; a++) {
            for (int i = 0; i <= ((IBlockColored) MDBlock.granite[a]).getMaxMeta(); i++) {
                ItemStack dye = new ItemStack(MDItem.dye[a], 1, i);

                addOreSurroundRecipe(MDBlock.granite[a], i, "stoneGranite", dye);
                addOreSurroundRecipe(MDBlock.andesite[a], i, "stoneAndesite", dye);
                addSurroundRecipe(MDBlock.mossyCobble[a], i, new ItemStack(Blocks.mossy_cobblestone), dye);
                addSurroundRecipe(MDBlock.mossyStoneBrick[a], i, new ItemStack(Blocks.stonebrick, 1, 1), dye);
                addSurroundRecipe(MDBlock.netherBrick[a], i, new ItemStack(Blocks.nether_brick), dye);
                addSurroundRecipe(MDBlock.cutSandstone[a], i, new ItemStack(Blocks.sandstone, 1, 2), dye);
                addSurroundRecipe(MDBlock.endStoneBrick[a], i, new ItemStack(Blocks.end_stone), dye);

                addSquareRecipe(MDBlock.polishedGranite[a], MDBlock.granite[a], i);
                // Speckled granite: eight dyed granite around a flint. It smelts into smooth speckled granite.
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.speckledGranite[a], 8, i),
                    "GGG",
                    "GFG",
                    "GGG",
                    'G',
                    new ItemStack(MDBlock.granite[a], 1, i),
                    'F',
                    Items.flint);
                addSmelting(MDBlock.speckledGranite[a], MDBlock.smoothSpeckledGranite[a], i);
                addSquareRecipe(MDBlock.polishedDiorite[a], MDBlock.diorite[a], i);
                addSquareRecipe(MDBlock.polishedAndesite[a], MDBlock.andesite[a], i);
                addSquareRecipe(MDBlock.polishedBasalt[a], MDBlock.basalt[a], i);
                addSquareRecipe(MDBlock.cutSandstone[a], MDBlock.sandstone[a], i);

                // Concrete powder: four sand, four gravel and a dye (Minecraft 1.12)
                GameRegistry.addShapelessRecipe(
                    new ItemStack(MDBlock.concretePowder[a], 8, i),
                    dye,
                    Blocks.sand,
                    Blocks.sand,
                    Blocks.sand,
                    Blocks.sand,
                    Blocks.gravel,
                    Blocks.gravel,
                    Blocks.gravel,
                    Blocks.gravel);
                // Soul soil: dyed soul sand and dirt
                GameRegistry.addShapelessRecipe(
                    new ItemStack(MDBlock.soulSoil[a], 2, i),
                    new ItemStack(MDBlock.soulsand[a], 1, i),
                    Blocks.dirt);
                // Chiseled nether bricks: two dyed nether bricks on top of each other
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.chiseledNetherBrick[a], 1, i),
                    "N",
                    "N",
                    'N',
                    new ItemStack(MDBlock.netherBrick[a], 1, i));
                // Bone block: eight bone meal around a dye, and back to bone meal
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.boneBlock[a], 1, i),
                    "BBB",
                    "BDB",
                    "BBB",
                    'B',
                    new ItemStack(Items.dye, 1, 15),
                    'D',
                    dye);
                GameRegistry
                    .addShapelessRecipe(new ItemStack(Items.dye, 8, 15), new ItemStack(MDBlock.boneBlock[a], 1, i));
                // Crying obsidian: eight dyed obsidian around a ghast tear
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.cryingObsidian[a], 8, i),
                    "OOO",
                    "OTO",
                    "OOO",
                    'O',
                    new ItemStack(MDBlock.obsidian[a], 1, i),
                    'T',
                    Items.ghast_tear);
                // Netherite does not exist in 1.7: obsidian, gold and a dye
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.netheriteBlock[a], 4, i),
                    "OGO",
                    "GDG",
                    "OGO",
                    'O',
                    Blocks.obsidian,
                    'G',
                    Items.gold_ingot,
                    'D',
                    dye);
                // Iron trapdoor: four iron ingots (Minecraft 1.8) and a dye
                GameRegistry.addShapelessRecipe(
                    new ItemStack(MDBlock.ironTrapdoor, 1, ColorIndex.of(a, i)),
                    Items.iron_ingot,
                    Items.iron_ingot,
                    Items.iron_ingot,
                    Items.iron_ingot,
                    dye);
                // Pistons: a vanilla piston or sticky piston and a dye, and a dyed piston with a slimeball on top
                ItemStack piston = new ItemStack(MDBlock.piston, 1, ColorIndex.of(a, i));
                ItemStack stickyPiston = new ItemStack(MDBlock.stickyPiston, 1, ColorIndex.of(a, i));
                GameRegistry.addShapelessRecipe(piston, Blocks.piston, dye);
                GameRegistry.addShapelessRecipe(stickyPiston, Blocks.sticky_piston, dye);
                GameRegistry.addShapedRecipe(stickyPiston, "S", "P", 'S', Items.slime_ball, 'P', piston);
                GameRegistry.addShapelessRecipe(dye.copy(), new ItemStack(MDBlock.cornflower[a], 1, i));
                // Chain: an iron ingot between two iron nuggets in 1.16; 1.7 has no nuggets, so iron ingots and a dye
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.chain[a], 4, i),
                    "I",
                    "D",
                    "I",
                    'I',
                    Items.iron_ingot,
                    'D',
                    dye);
                // Redstone lamps: eight vanilla lamps around a dye. A dyed lamp turns into a solid lamp and back on its
                // own, and a lamp of either style and a redstone torch make the inverted lamp, which turns back on its
                // own.
                ItemStack lamp = new ItemStack(MDBlock.lamp[a], 1, i);
                ItemStack solidLamp = new ItemStack(MDBlock.solidLamp[a], 1, i);
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.lamp[a], 8, i),
                    "SSS",
                    "SDS",
                    "SSS",
                    'S',
                    Blocks.redstone_lamp,
                    'D',
                    dye);
                GameRegistry.addShapelessRecipe(solidLamp, lamp);
                GameRegistry.addShapelessRecipe(lamp, solidLamp);
                ItemStack invertedLamp = new ItemStack(MDBlock.invertedLamp[a], 1, i);
                ItemStack invertedSolidLamp = new ItemStack(MDBlock.invertedSolidLamp[a], 1, i);
                GameRegistry.addShapelessRecipe(invertedLamp, lamp, Blocks.redstone_torch);
                GameRegistry.addShapelessRecipe(lamp, invertedLamp);
                GameRegistry.addShapelessRecipe(invertedSolidLamp, solidLamp, Blocks.redstone_torch);
                GameRegistry.addShapelessRecipe(solidLamp, invertedSolidLamp);
            }
        }
    }

    /**
     * The rest of the full blocks, flowers and planks that Minecraft 1.16 has in every color, and the dyed signs. Like
     * the other blocks they are dyed with eight vanilla blocks around a dye (the dyed flowers do not give dye back,
     * or eight flowers and a dye would make eight dyes), and the shaped ones also have their vanilla recipe with dyed
     * blocks of one shade. The recipes whose vanilla blocks also count as "plankWood" or "blockQuartz" come first, so
     * the recipe for dyed oak planks or dyed quartz does not take them.
     */
    private static void addMissingBlockRecipes() {
        Block quartzSlab = MDBlock.shapeOf(MDBlock.quartz, MDBlock.Shape.Kind.SLAB);
        Block sandstoneSlab = MDBlock.shapeOf(MDBlock.sandstone, MDBlock.Shape.Kind.SLAB);
        Block[][] woods = { MDBlock.plank, MDBlock.sprucePlank, MDBlock.birchPlank, MDBlock.junglePlank,
            MDBlock.acaciaPlank, MDBlock.darkOakPlank };
        for (int a = 0; a < MDBlock.colors.length; a++) {
            for (int i = 0; i <= ((IBlockColored) MDBlock.endStone[a]).getMaxMeta(); i++) {
                ItemStack dye = new ItemStack(MDItem.dye[a], 1, i);
                int color = ColorIndex.of(a, i);

                addSurroundRecipe(MDBlock.endStone[a], i, new ItemStack(Blocks.end_stone), dye);
                addSurroundRecipe(MDBlock.gravel[a], i, new ItemStack(Blocks.gravel), dye);
                addSurroundRecipe(MDBlock.ice[a], i, new ItemStack(Blocks.ice), dye);
                addSurroundRecipe(MDBlock.packedIce[a], i, new ItemStack(Blocks.packed_ice), dye);
                addSurroundRecipe(MDBlock.snow[a], i, new ItemStack(Blocks.snow), dye);
                addPriorityRecipe(
                    surround(MDBlock.chiseledQuartz[a], i, new ItemStack(Blocks.quartz_block, 1, 1), dye));
                addPriorityRecipe(surround(MDBlock.quartzPillar[a], i, new ItemStack(Blocks.quartz_block, 1, 2), dye));
                addSurroundRecipe(MDBlock.chiseledSandstone[a], i, new ItemStack(Blocks.sandstone, 1, 1), dye);
                for (int wood = 1; wood < woods.length; wood++) {
                    addPriorityRecipe(surround(woods[wood][a], i, new ItemStack(Blocks.planks, 1, wood), dye));
                }
                addSurroundRecipe(MDBlock.poppy[a], i, new ItemStack(Blocks.red_flower, 1, 0), dye);
                addSurroundRecipe(MDBlock.blueOrchid[a], i, new ItemStack(Blocks.red_flower, 1, 1), dye);
                addSurroundRecipe(MDBlock.allium[a], i, new ItemStack(Blocks.red_flower, 1, 2), dye);
                addSurroundRecipe(MDBlock.azureBluet[a], i, new ItemStack(Blocks.red_flower, 1, 3), dye);
                addSurroundRecipe(MDBlock.oxeyeDaisy[a], i, new ItemStack(Blocks.red_flower, 1, 8), dye);
                addSurroundRecipe(MDBlock.dandelion[a], i, new ItemStack(Blocks.yellow_flower), dye);
                // Lily of the valley is not in 1.7; it grows wild, like the cornflower, and makes dye like it
                GameRegistry.addShapelessRecipe(dye.copy(), new ItemStack(MDBlock.lilyOfTheValley[a], 1, i));
                // The tall flowers, the oak fence and the sign keep their color in a tile entity, so the item damage
                // is the color's number.
                addSurroundRecipe(MDBlock.lilac, color, new ItemStack(Blocks.double_plant, 1, 1), dye);
                addSurroundRecipe(MDBlock.roseBush, color, new ItemStack(Blocks.double_plant, 1, 4), dye);
                addSurroundRecipe(MDBlock.peony, color, new ItemStack(Blocks.double_plant, 1, 5), dye);
                addSurroundRecipe(MDBlock.oakFence, color, new ItemStack(Blocks.fence), dye);
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDItem.sign, 8, color),
                    "SSS",
                    "SDS",
                    "SSS",
                    'S',
                    Items.sign,
                    'D',
                    dye);

                // Quartz bricks (Minecraft 1.16): four quartz blocks in a square
                addSquareRecipe(MDBlock.quartzBricks[a], MDBlock.quartz[a], i);
                // Chiseled quartz and chiseled sandstone: two slabs on top of each other; quartz pillars: two blocks
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.chiseledQuartz[a], 1, i),
                    "S",
                    "S",
                    'S',
                    new ItemStack(quartzSlab, 1, color));
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.chiseledSandstone[a], 1, i),
                    "S",
                    "S",
                    'S',
                    new ItemStack(sandstoneSlab, 1, color));
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.quartzPillar[a], 2, i),
                    "Q",
                    "Q",
                    'Q',
                    new ItemStack(MDBlock.quartz[a], 1, i));
                // Packed ice has no recipe in 1.7; from Minecraft 1.14 it is nine ice
                GameRegistry.addShapedRecipe(
                    new ItemStack(MDBlock.packedIce[a], 1, i),
                    "III",
                    "III",
                    "III",
                    'I',
                    new ItemStack(MDBlock.ice[a], 1, i));

                // Dyed planks of any wood in one shade make the dyed crafting table, chest and sign (six planks and a
                // stick make three signs, as in vanilla).
                for (int wood = 1; wood < woods.length; wood++) {
                    ItemStack plank = new ItemStack(woods[wood][a], 1, i);
                    addPriorityRecipe(
                        new ShapedOreRecipe(new ItemStack(MDBlock.chest[a], 1, i), "PPP", "P P", "PPP", 'P', plank));
                    addPriorityRecipe(
                        new ShapedOreRecipe(new ItemStack(MDBlock.workbench[a], 1, i), "PP", "PP", 'P', plank));
                }
                // Five dyed planks of any wood in one shade make a dyed boat, and a boat (vanilla or dyed) and a dye
                // dye it.
                if (MDItem.boat != null) {
                    for (Block[] wood : woods) {
                        addPriorityRecipe(
                            new ShapedOreRecipe(
                                new ItemStack(MDItem.boat, 1, color),
                                "P P",
                                "PPP",
                                'P',
                                new ItemStack(wood[a], 1, i)));
                    }
                    for (ItemStack boat : new ItemStack[] { new ItemStack(Items.boat),
                        new ItemStack(MDItem.boat, 1, OreDictionary.WILDCARD_VALUE) }) {
                        GameRegistry.addShapelessRecipe(new ItemStack(MDItem.boat, 1, color), boat, dye);
                    }
                }
                for (Block[] wood : woods) {
                    addPriorityRecipe(
                        new ShapedOreRecipe(
                            new ItemStack(MDItem.sign, 3, color),
                            "PPP",
                            "PPP",
                            " S ",
                            'P',
                            new ItemStack(wood[a], 1, i),
                            'S',
                            "stickWood"));
                }
            }
        }
    }

    /**
     * Dyed carpets and beds. Two dyed wool make three carpets, and eight carpets of any color around a dye dye them;
     * three dyed wool of one shade over three planks make a bed, and a vanilla bed with a dye makes a dyed one.
     */
    private static void addFurnishingRecipes() {
        ItemStack anyCarpet = new ItemStack(Blocks.carpet, 1, OreDictionary.WILDCARD_VALUE);
        ItemStack[] anyBed = { new ItemStack(Items.bed), new ItemStack(MDItem.bed, 1, OreDictionary.WILDCARD_VALUE) };
        BedRecipe.wrapVanilla();
        for (int a = 0; a < MDBlock.colors.length; a++) {
            for (int i = 0; i <= ((IBlockColored) MDBlock.wool[a]).getMaxMeta(); i++) {
                ItemStack dye = new ItemStack(MDItem.dye[a], 1, i);
                ItemStack wool = new ItemStack(MDBlock.wool[a], 1, i);
                int color = ColorIndex.of(a, i);
                GameRegistry.addShapedRecipe(new ItemStack(MDBlock.carpet[a], 3, i), "WW", 'W', wool);
                addSurroundRecipe(MDBlock.carpet[a], i, anyCarpet, dye);
                // Beds remember their planks (see BedRecipe); a dyed bed can be dyed again, keeping them.
                GameRegistry.addRecipe(
                    new BedRecipe(
                        new ShapedOreRecipe(
                            new ItemStack(MDItem.bed, 1, color),
                            "WWW",
                            "PPP",
                            'W',
                            wool,
                            'P',
                            "plankWood")));
                for (ItemStack bed : anyBed) {
                    GameRegistry.addRecipe(
                        new BedRecipe(new ShapelessOreRecipe(new ItemStack(MDItem.bed, 1, color), bed, dye)));
                }
            }
        }
    }

    /** Stairs, slabs, walls and fences from dyed blocks of one shade, with the vanilla shapes and amounts. */
    private static void addShapeRecipes() {
        for (MDBlock.Shape shape : MDBlock.SHAPES) {
            for (int color = 0; color < ColorIndex.count(); color++) {
                ItemStack base = new ItemStack(shape.base[ColorIndex.set(color)], 1, ColorIndex.shade(color));
                switch (shape.kind) {
                    case STAIRS -> GameRegistry
                        .addShapedRecipe(new ItemStack(shape.block, 4, color), "S  ", "SS ", "SSS", 'S', base);
                    case SLAB -> GameRegistry.addShapedRecipe(new ItemStack(shape.block, 6, color), "SSS", 'S', base);
                    case WALL -> GameRegistry
                        .addShapedRecipe(new ItemStack(shape.block, 6, color), "SSS", "SSS", 'S', base);
                    // The fence recipe of Minecraft 1.8: planks with sticks between them
                    case FENCE -> GameRegistry.addRecipe(
                        new ShapedOreRecipe(
                            new ItemStack(shape.block, 3, color),
                            "P#P",
                            "P#P",
                            'P',
                            base,
                            '#',
                            "stickWood"));
                }
            }
        }
    }

    /**
     * Plain granite, diorite and andesite with their Minecraft 1.8 recipes. Each is only added when no other mod
     * provides that stone (it would clash with theirs), so this runs in postInit after MDBlock.detectStones.
     */
    public static void addStoneRecipes() {
        if (MDBlock.useOwnDiorite) {
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(MDBlock.dioritePlain, 2),
                    "CQ",
                    "QC",
                    'C',
                    "cobblestone",
                    'Q',
                    "gemQuartz"));
        }
        if (MDBlock.useOwnGranite) {
            GameRegistry.addRecipe(
                new ShapelessOreRecipe(
                    new ItemStack(MDBlock.granitePlain),
                    new ItemStack(MDBlock.dioritePlain),
                    "gemQuartz"));
        }
        if (MDBlock.useOwnAndesite) {
            GameRegistry.addRecipe(
                new ShapelessOreRecipe(
                    new ItemStack(MDBlock.andesitePlain, 2),
                    new ItemStack(MDBlock.dioritePlain),
                    "cobblestone"));
        }
    }

    private static void addSurroundRecipe(Block output, int meta, ItemStack surround, ItemStack dye) {
        GameRegistry.addShapedRecipe(new ItemStack(output, 8, meta), "SSS", "SDS", "SSS", 'S', surround, 'D', dye);
    }

    private static IRecipe surround(Block output, int meta, ItemStack surround, ItemStack dye) {
        return new ShapedOreRecipe(new ItemStack(output, 8, meta), "SSS", "SDS", "SSS", 'S', surround, 'D', dye);
    }

    private static void addOreSurroundRecipe(Block output, int meta, String surround, ItemStack dye) {
        GameRegistry.addRecipe(
            new ShapedOreRecipe(new ItemStack(output, 8, meta), "SSS", "SDS", "SSS", 'S', surround, 'D', dye));
    }

    /** Four of a dyed block in a square make four of another in the same shade. */
    private static void addSquareRecipe(Block output, Block input, int meta) {
        GameRegistry.addShapedRecipe(new ItemStack(output, 4, meta), "SS", "SS", 'S', new ItemStack(input, 1, meta));
    }

    @SuppressWarnings("unchecked")
    private static void addPriorityRecipe(IRecipe recipe) {
        CraftingManager.getInstance()
            .getRecipeList()
            .add(0, recipe);
    }

    private static void addSmelting(Block input, Block output, int meta) {
        FurnaceRecipes.smelting()
            .func_151394_a(new ItemStack(input, 1, meta), new ItemStack(output, 1, meta), 0.1F);
    }

    public static void addSmeltingRecipes() {
        for (int a = 0; a < MDBlock.cobble.length; a++) {
            for (int i = 0; i <= ((MDBlockColored) MDBlock.cobble[a]).getMaxMeta(); i++) {
                FurnaceRecipes.smelting()
                    .func_151394_a(new ItemStack(MDBlock.log[a], 1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
                FurnaceRecipes.smelting()
                    .func_151394_a(new ItemStack(MDBlock.cobble[a], 1, i), new ItemStack(MDBlock.stone[a], 1, i), 1.0f);
                FurnaceRecipes.smelting()
                    .func_151394_a(
                        new ItemStack(MDBlock.stoneBrick[a], 1, i),
                        new ItemStack(MDBlock.stoneBrickCracked[a], 1, i),
                        1.0f);
                FurnaceRecipes.smelting()
                    .func_151394_a(
                        new ItemStack(MDBlock.sand[a], 1, i),
                        new ItemStack(MDBlock.glassClear[a], 1, i),
                        1.0f);
                FurnaceRecipes.smelting()
                    .func_151394_a(
                        new ItemStack(MDBlock.glassClear[a], 1, i),
                        new ItemStack(MDBlock.glassFoggy[a], 1, i),
                        1.0f);
                FurnaceRecipes.smelting()
                    .func_151394_a(
                        new ItemStack(MDBlock.clay[a], 1, i),
                        new ItemStack(MDBlock.hardenedClay[a], 1, i),
                        1.0f);
                // Minecraft 1.12 to 1.16 smelting recipes
                addSmelting(MDBlock.stone[a], MDBlock.smoothStone[a], i);
                addSmelting(MDBlock.sandstone[a], MDBlock.smoothSandstone[a], i);
                addSmelting(MDBlock.quartz[a], MDBlock.smoothQuartz[a], i);
                addSmelting(MDBlock.netherBrick[a], MDBlock.crackedNetherBrick[a], i);
                addSmelting(MDBlock.hardenedClay[a], MDBlock.glazedTerracotta[a], i);
                // Basalt does not generate in 1.7; it forms from lava over soul soil in 1.16, so it is smelted from
                // dyed soul soil here.
                addSmelting(MDBlock.soulSoil[a], MDBlock.basalt[a], i);
            }
        }
    }
}
