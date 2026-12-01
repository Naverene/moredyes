package net.neverandy.moredyes;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

import net.minecraftforge.fml.DatagenModLoader;
import net.neverandy.moredyes.entity.WildSheepColors;
import net.neverandy.moredyes.toggle.Toggles;

import java.io.File;
import java.util.Collections;
import java.util.List;


@Mod.EventBusSubscriber
public class ConfigHandler
{
    public static ForgeConfigSpec SERVER_CONFIG;
    public static ForgeConfigSpec CLIENT_CONFIG;

    public static ForgeConfigSpec.BooleanValue worldGenTree;
    public static ForgeConfigSpec.BooleanValue worldGenFlower;
    public static ForgeConfigSpec.DoubleValue sheepSpawnChance;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> sheepSpawnColors;
    public static ForgeConfigSpec.DoubleValue rareSheepSpawnChance;
    public static ForgeConfigSpec.BooleanValue woodBedFrames;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> rareSheepSpawnColors;
    public static ForgeConfigSpec.BooleanValue wallBlocks;
    private static ForgeConfigSpec.BooleanValue stairBlocks;
    private static ForgeConfigSpec.BooleanValue slabBlocks;
    private static ForgeConfigSpec.BooleanValue fenceBlocks;
    private static ForgeConfigSpec.BooleanValue paneBlocks;
    private static ForgeConfigSpec.BooleanValue boats;
    private static ForgeConfigSpec.ConfigValue<List<? extends String>> disabledBlocks;
    private static ForgeConfigSpec.BooleanValue ironChests;
    private static ForgeConfigSpec.BooleanValue ironShulkerBoxes;
    private static ForgeConfigSpec.BooleanValue storageDrawers;

    static
    {
        ForgeConfigSpec.Builder SERVER_BUILDER = new ForgeConfigSpec.Builder();
        ForgeConfigSpec.Builder CLIENT_BUILDER = new ForgeConfigSpec.Builder();

        worldGen(SERVER_BUILDER, CLIENT_BUILDER);
        // Read when blocks are registered, so they are in the file loaded at startup (moredyes-client.toml) on both sides.
        // The settings for which blocks to add stay at the top of the file, where wall_blocks always was.
        stairBlocks = CLIENT_BUILDER.comment("Add dyed stairs.",
                "This and the settings below choose which blocks the mod adds; turning blocks off saves memory and loading time.",
                "They are read at startup, so restart the game after changing them. A server and its players must use the same",
                "settings, and blocks that are turned off disappear from worlds that have them.").define("stair_blocks", true);
        slabBlocks = CLIENT_BUILDER.comment("Add dyed slabs").define("slab_blocks", true);
        wallBlocks = CLIENT_BUILDER.comment("Add dyed walls (for the block types vanilla has walls for). They take about 1 GB of memory; turn this off to save it.")
                .define("wall_blocks", true);
        fenceBlocks = CLIENT_BUILDER.comment("Add dyed wooden fences").define("fence_blocks", true);
        paneBlocks = CLIENT_BUILDER.comment("Add dyed glass panes").define("pane_blocks", true);
        boats = CLIENT_BUILDER.comment("Add dyed boats").define("boats", true);
        disabledBlocks = CLIENT_BUILDER.comment("Block types to leave out, named as in their ids without the color: \"concretepowder\" leaves out",
                "moredyes:concretepowder_334c59 and every other color. Leaving out a block also leaves out its slabs, stairs and walls,",
                "and \"stoneslab\", \"stonestairs\" or \"stonewall\" leave out just one shape. For example [\"chest\", \"piston\", \"sign\"].",
                "The log lists every type if a name isn't one.")
                .defineList("disabled_blocks", Collections.emptyList(), name -> name instanceof String);
        CLIENT_BUILDER.comment("Blocks for other mods, added only when that mod is installed").push("compat");
        ironChests = CLIENT_BUILDER.comment("Add dyed Iron Chests").define("iron_chests", true);
        ironShulkerBoxes = CLIENT_BUILDER.comment("Add dyed Iron Shulker Boxes").define("iron_shulker_boxes", true);
        storageDrawers = CLIENT_BUILDER.comment("Add dyed Storage Drawers").define("storage_drawers", true);
        CLIENT_BUILDER.pop();

        SERVER_CONFIG = SERVER_BUILDER.build();
        CLIENT_CONFIG = CLIENT_BUILDER.build();
    }

    @SubscribeEvent
    public static void onLoad(final ModConfig.Loading configEvent)
    {

    }

    @SubscribeEvent
    public static void onReload(final ModConfig.Reloading configEvent)
    {

    }

    /** Copies the block settings to Toggles, once moredyes-client.toml is loaded. Data generation always makes everything. */
    public static void applyToggles()
    {
        if (DatagenModLoader.isRunningDataGen())
        {
            return;
        }
        Toggles.stairs = stairBlocks.get();
        Toggles.slabs = slabBlocks.get();
        Toggles.walls = wallBlocks.get();
        Toggles.fences = fenceBlocks.get();
        Toggles.panes = paneBlocks.get();
        Toggles.boats = boats.get();
        Toggles.setDisabledTypes(disabledBlocks.get());
        Toggles.ironChests = ironChests.get();
        Toggles.ironShulkerBoxes = ironShulkerBoxes.get();
        Toggles.storageDrawers = storageDrawers.get();
    }

    public static void loadConfigFile(ForgeConfigSpec config, String path){
        final CommentedFileConfig file = CommentedFileConfig.builder(new File(path))
                .sync().autosave().writingMode(WritingMode.REPLACE).build();
        file.load();
        config.setConfig(file);
    }

    private static void worldGen(ForgeConfigSpec.Builder server, ForgeConfigSpec.Builder client){
        worldGenFlower = client.comment("Allow MoreDyes flowers during world generation").define("generate_flowers", true);
        worldGenTree = client.comment("Allow MoreDyes trees during world generation").define("generate_trees", true);
        sheepSpawnChance = server.comment("Chance (0 to 1) that a sheep spawning in the wild gets one of the sheep_spawn_colors")
                .defineInRange("sheep_spawn_chance", WildSheepColors.NATURAL_CHANCE, 0.0D, 1.0D);
        sheepSpawnColors = server.comment("The MoreDyes colors wild sheep can spawn with, as hex like \"7f5933\". The default is the natural",
                "browns, beiges and greys. Leave it empty ([]) for any MoreDyes color.")
                .defineList("sheep_spawn_colors", WildSheepColors.NATURAL, name -> name instanceof String);
        rareSheepSpawnChance = server.comment("Chance (0 to 1) that a sheep spawning in the wild gets one of the rare_sheep_spawn_colors instead")
                .defineInRange("rare_sheep_spawn_chance", WildSheepColors.RARE_CHANCE, 0.0D, 1.0D);
        rareSheepSpawnColors = server.comment("The rare colors wild sheep can spawn with. The default is burgundy (592626).",
                "Leave it empty ([]) for any MoreDyes color.")
                .defineList("rare_sheep_spawn_colors", WildSheepColors.RARE, name -> name instanceof String);
        woodBedFrames = server.comment("Beds remember the planks they are crafted from and draw their frame in that wood.",
                "Set to false to craft every bed with the plain oak frame, as in vanilla. Beds crafted before keep their wood.")
                .define("wood_bed_frames", true);
    }

    /** Whether crafted beds remember their planks; on until the server config is loaded. */
    public static boolean woodBedFrames()
    {
        try
        {
            return woodBedFrames.get();
        }
        catch (RuntimeException e)
        {
            return true;
        }
    }
}
