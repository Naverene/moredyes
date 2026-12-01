package net.neverandy.moredyes.data.client;

import net.minecraft.data.DataGenerator;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.neverandy.moredyes.block.BlockChest;
import net.neverandy.moredyes.block.BlockPiston;
import net.neverandy.moredyes.block.BlockPistonHead;
import net.neverandy.moredyes.block.BlockSapling;
import net.neverandy.moredyes.block.DyedShapes;
import net.neverandy.moredyes.block.FlowerBlock;
import net.neverandy.moredyes.block.MDBlock;
import net.neverandy.moredyes.entity.DyedBoats;
import net.neverandy.moredyes.item.DyedBoatItem;
import net.neverandy.moredyes.item.MDItem;
import net.neverandy.moredyes.item.MDItemDye;
import net.neverandy.moredyes.reference.Reference;

public class ModItemModelProvider extends ItemModelProvider
{
    public ModItemModelProvider(DataGenerator output, ExistingFileHelper existingFileHelper)
    {
        super(output, Reference.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels()
    {
        for (RegistryObject<Block> entry : MDBlock.BLOCKS.getEntries())
        {
            Block block = entry.get();
            if (block instanceof BlockPistonHead || block instanceof FlowerPotBlock || block instanceof WallSignBlock || block instanceof WallBannerBlock || block instanceof SlabBlock || block instanceof StairBlock || block instanceof WallBlock)
            {
                // Piston heads, potted plants, wall signs and wall banners have no item; slabs, stairs and walls are below.
                continue;
            }
            String name = entry.getId().getPath();
            // Registry names look like "<type>_<color>", e.g. "oakfence_334c59" or "saplingoak_334c59".
            String type = name.substring(0, name.lastIndexOf('_'));

            if (block instanceof FenceBlock)
            {
                getBuilder(name).parent(new ModelFile.UncheckedModelFile(modLoc("block/" + type + "_inventory")));
            }
            else if (block instanceof BlockSapling)
            {
                // "saplingdarkoak" -> "dark_oak"
                String wood = type.substring("sapling".length()).replace("darkoak", "dark_oak");
                layered(name, wood + "_sapling_leaves", wood + "_sapling_trunk");
            }
            else if (block instanceof BlockChest)
            {
                // The vanilla chest item model draws the item with its item renderer (client/ChestItemRenderer).
                withExistingParent(name, mcLoc("item/chest"));
            }
            else if (block instanceof BedBlock || block instanceof BannerBlock || block instanceof ShulkerBoxBlock)
            {
                // Vanilla's templates draw the item with its item renderer (client/DyedItemRenderer).
                String template = block instanceof BedBlock ? "bed" : block instanceof BannerBlock ? "banner" : "shulker_box";
                withExistingParent(name, mcLoc("item/template_" + template));
            }
            else if (block instanceof StandingSignBlock)
            {
                withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/tinted/sign"));
            }
            else if (block instanceof ChainBlock)
            {
                withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/tinted/chain_item"));
            }
            else if (block instanceof IronBarsBlock)
            {
                // Like vanilla, a pane item is its glass texture drawn flat.
                String glass = name.startsWith("glassfoggy") ? "glass_foggy" : "glass";
                withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/tinted/" + glass));
            }
            else if (block instanceof BlockPiston)
            {
                String model = ((BlockPiston) block).isSticky() ? "sticky_piston" : "piston";
                withExistingParent(name, modLoc("block/tinted/" + model));
            }
            else if (block instanceof FlowerBlock)
            {
                // "tulip", "allium", "lilyofthevalley"...
                layered(name, type + "_petals", type + "_stem");
            }
            else if (block instanceof TallFlowerBlock)
            {
                // Like vanilla, the item is the top half.
                layered(name, type + "_top_petals", type + "_top_stem");
            }
            else
            {
                getBuilder(name).parent(new ModelFile.UncheckedModelFile(modLoc("block/" + type)));
            }
        }

        for (DyedShapes shapes : DyedShapes.ALL)
        {
            String base = "block/shape/" + shapes.type;
            for (int i = 0; i < shapes.slabs.length; i++)
            {
                withExistingParent(name(shapes.slabs[i]), modLoc(base + "_slab"));
                if (shapes.stairs.length > 0)
                {
                    withExistingParent(name(shapes.stairs[i]), modLoc(base + "_stairs"));
                }
            }
            for (WallBlock wall : shapes.walls)
            {
                withExistingParent(name(wall), modLoc(base + "_wall_inventory"));
            }
        }

        // Dyes are one grey dye texture; the item color handler tints layer 0.
        for (MDItemDye dye : MDItem.dye)
        {
            singleTexture(name(dye), mcLoc("item/generated"), "layer0", modLoc("block/tinted/dye"));
        }
        // Dyed boats: the grey boat takes the dye color; a chest boat's chest is a second layer in its own colors.
        for (DyedBoatItem boat : DyedBoats.boats)
        {
            singleTexture(name(boat), mcLoc("item/generated"), "layer0", modLoc("item/dyed_boat"));
        }
        for (DyedBoatItem boat : DyedBoats.chestBoats)
        {
            withExistingParent(name(boat), mcLoc("item/generated"))
                    .texture("layer0", modLoc("item/dyed_chest_boat")).texture("layer1", modLoc("item/dyed_chest_boat_chest"));
        }
    }

    private static String name(net.minecraft.world.level.ItemLike item)
    {
        return ForgeRegistries.ITEMS.getKey(item.asItem()).getPath();
    }

    /** A flat item whose first layer takes the dye color and second layer keeps its natural color. */
    private void layered(String name, String tinted, String natural)
    {
        withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", modLoc("block/tinted/" + tinted))
                .texture("layer1", modLoc("block/tinted/" + natural));
    }
}
