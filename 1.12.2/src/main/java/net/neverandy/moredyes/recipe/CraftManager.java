package net.neverandy.moredyes.recipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.RecipesBanners;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;
import net.neverandy.moredyes.block.IColoredBlock;
import net.neverandy.moredyes.block.ITileColoredBlock;
import net.neverandy.moredyes.block.MDBlock;
import net.neverandy.moredyes.compat.GregTechCompat;
import net.neverandy.moredyes.handler.ConfigHandler;
import net.neverandy.moredyes.item.MDItem;
import net.neverandy.moredyes.reference.ColorStrings;
import net.neverandy.moredyes.reference.Reference;
import net.neverandy.moredyes.utility.LogHelper;

/**
 * The recipes of the mod:
 * <ul>
 * <li>dyes are mixed from two vanilla dyes, and a tulip makes one dye of its color;</li>
 * <li>eight vanilla blocks around a dye make eight dyed blocks;</li>
 * <li>a dyed block with a water bucket gives the vanilla block back;</li>
 * <li>dyed blocks turn into each other the way their vanilla blocks do (logs to planks, cobble to stone...).</li>
 * </ul>
 */
@EventBusSubscriber(modid=Reference.MOD_ID)
public class CraftManager
{
	/**
	 * The vanilla dyes in the order the color groups follow. A group holds the mixes of its own dye with each dye
	 * after it, so the shade of a mix is the position of the second dye among those.
	 */
	private static final String[] DYES={"dyeWhite","dyeOrange","dyeMagenta","dyeLightBlue","dyeYellow","dyeLime","dyePink","dyeGray",
			"dyeLightGray","dyeCyan","dyePurple","dyeBlue","dyeBrown","dyeGreen","dyeRed","dyeBlack"};
	private static final int WHITE=0,YELLOW=4,PINK=6,GRAY=7,PURPLE=10,BLUE=11,GREEN=13,RED=14,BLACK=15;

	private static IForgeRegistry<IRecipe> registry;

	/** One crafting table dye mix: {@code count} of each of two vanilla dyes (by ore name) make {@code result}. */
	public static class DyeMix
	{
		public final String first,second;
		public final int count;
		public final ItemStack result;

		DyeMix(String first,String second,int count,ItemStack result)
		{
			this.first=first;
			this.second=second;
			this.count=count;
			this.result=result;
		}
	}
	/** Every dye mix, for the GregTech mixer recipes. */
	public static final List<DyeMix> DYE_MIXES=new ArrayList<DyeMix>();

	// Runs after the other recipes are registered, so the vanilla recipes replaced below exist.
	@SubscribeEvent(priority=EventPriority.LOW)
	public static void onRecipeRegister(RegistryEvent.Register<IRecipe> event)
	{
		registry=event.getRegistry();
		registerDyeMixes();
		List<IRecipe> chests=new ArrayList<IRecipe>();
		List<IRecipe> workbenches=new ArrayList<IRecipe>();
		List<IRecipe> bookshelves=new ArrayList<IRecipe>();
		List<IRecipe> signs=new ArrayList<IRecipe>();
		for(int i=0;i<ColorStrings.ALL.length;i++)
		{
			registerColor(i,chests,workbenches,bookshelves);
			registerMissingBlocks(i,chests,workbenches,bookshelves,signs);
		}
		registerWashing();
		registerVanillaBeds();
		guard("chest",chests);
		guard("crafting_table",workbenches);
		guard("bookshelf",bookshelves);
		guard("sign",signs);
		registry=null;
		if(ConfigHandler.gregtechRecipes&&Loader.isModLoaded(GregTechCompat.GREGTECH))
		{
			try
			{
				GregTechCompat.registerRecipes();
			}
			catch(LinkageError e)
			{
				// Another GregTech than the one this was written against.
				LogHelper.warn("This version of GregTech is not supported, so no machine recipes were added for the dyed blocks: "+e);
			}
		}
	}

	private static void registerDyeMixes()
	{
		DYE_MIXES.clear();
		for(int group=0;group<ColorStrings.GROUPS.length;group++)
		{
			int shade=0;
			for(int other=group+1;other<DYES.length;other++)
			{
				// White with gray or black are the vanilla light gray and gray, so those two have no shade.
				if(group==WHITE&&(other==GRAY||other==BLACK))
				{
					continue;
				}
				ItemStack result=new ItemStack(MDItem.dye[group],2,shade);
				String name="dye/"+ColorStrings.GROUPS[group][shade];
				if(isVanillaMix(group,other))
				{
					// One of each already makes a vanilla dye, so these take two of each and give four.
					result.setCount(4);
					shapeless(name,"dye",result,DYES[group],DYES[group],DYES[other],DYES[other]);
					DYE_MIXES.add(new DyeMix(DYES[group],DYES[other],2,result));
				}
				else
				{
					shapeless(name,"dye",result,DYES[group],DYES[other]);
					DYE_MIXES.add(new DyeMix(DYES[group],DYES[other],1,result));
				}
				shade++;
			}
		}
	}
	/** True for the pairs of dyes that vanilla already mixes into one of its own dyes. */
	private static boolean isVanillaMix(int first,int second)
	{
		return first==WHITE&&(second==RED||second==GREEN||second==BLUE)
				||first==YELLOW&&second==RED
				||first==PINK&&second==PURPLE
				||first==BLUE&&(second==GREEN||second==RED);
	}

	private static void registerColor(int index,List<IRecipe> chests,List<IRecipe> workbenches,List<IRecipe> bookshelves)
	{
		int g=ColorStrings.groupOf(index);
		int s=ColorStrings.shadeOf(index);
		String color=ColorStrings.ALL[index];
		ItemStack dye=new ItemStack(MDItem.dye[g],1,s);
		ItemStack plank=new ItemStack(MDBlock.plank[g],1,s);

		shapeless("dye_from_tulip/"+color,"dye_from_tulip",dye.copy(),new ItemStack(MDBlock.tulip[g],1,s));

		// Eight blocks around a dye. The ore names also take dyed blocks, so a block can be dyed again.
		dyeing(MDBlock.wool,g,s,"wool");
		dyeing(MDBlock.stone,g,s,"stone");
		dyeing(MDBlock.cobble,g,s,"cobblestone");
		dyeing(MDBlock.stonebrick,g,s,"bricksStone");
		dyeing(MDBlock.stonebrickCracked,g,s,"bricksStoneCracked");
		dyeing(MDBlock.stonebrickCarved,g,s,"bricksStoneCarved");
		dyeing(MDBlock.diorite,g,s,"stoneDiorite");
		dyeing(MDBlock.obsidian,g,s,"obsidian");
		dyeing(MDBlock.soulsand,g,s,"soulsand");
		dyeing(MDBlock.quartz,g,s,"blockQuartz");
		dyeing(MDBlock.clay,g,s,"stainedClay");
		dyeing(MDBlock.hardenedClay,g,s,"hardenedClay");
		dyeing(MDBlock.coal,g,s,"blockCoal");
		dyeing(MDBlock.glowstone,g,s,"glowstone");
		// Redstone lamps: eight vanilla lamps around a dye. A dyed lamp turns into a solid lamp and back on its own, and a
		// lamp of either style and a redstone torch make the inverted lamp, which turns back into a normal one on its own.
		dyeing(MDBlock.lamp,g,s,new ItemStack(Blocks.REDSTONE_LAMP));
		shapeless("solid_lamp/"+color,"solid_lamp",new ItemStack(MDBlock.solidLamp[g],1,s),new ItemStack(MDBlock.lamp[g],1,s));
		shapeless("lamp_from_solid/"+color,"lamp_from_solid",new ItemStack(MDBlock.lamp[g],1,s),new ItemStack(MDBlock.solidLamp[g],1,s));
		invertedLamp(MDBlock.lamp[g],MDBlock.invertedLamp[g],s,color);
		invertedLamp(MDBlock.solidLamp[g],MDBlock.invertedSolidLamp[g],s,color);
		dyeing(MDBlock.lapis,g,s,"blockLapis");
		dyeing(MDBlock.redstone,g,s,"blockRedstone");
		dyeing(MDBlock.brick,g,s,"blockBrick");
		dyeing(MDBlock.sand,g,s,"sand");
		dyeing(MDBlock.sandstone,g,s,"sandstone");
		dyeing(MDBlock.glass,g,s,"blockGlassColorless");
		dyeing(MDBlock.glassPane,g,s,"paneGlassColorless");
		dyeing(MDBlock.bookshelf,g,s,"bookshelf");
		dyeing(MDBlock.plank,g,s,wood(MDBlock.plank,0));
		if(MDBlock.rockwool!=null)
		{
			dyeing(MDBlock.rockwool,g,s,"blockRockwool");
		}

		// One at a time
		shapeless("dyeing/sapling_"+color,"sapling",new ItemStack(MDBlock.sapling[g],1,s),dye,"treeSapling");
		shapeless("dyeing/chest_"+color,"chest",new ItemStack(MDBlock.chest[index]),dye,"chestWood");
		shapeless("dyeing/workbench_"+color,"workbench",new ItemStack(MDBlock.workbench[g],1,s),dye,"workbench");

		// Like the vanilla blocks
		shapeless("plank/"+color,"plank",new ItemStack(MDBlock.plank[g],4,s),new ItemStack(MDBlock.log[index]));
		shaped("stonebrick/"+color,"stonebrick",new ItemStack(MDBlock.stonebrick[g],4,s),"SS","SS",'S',new ItemStack(MDBlock.stone[g],1,s));
		shaped("sandstone/"+color,"sandstone",new ItemStack(MDBlock.sandstone[g],1,s),"SS","SS",'S',new ItemStack(MDBlock.sand[g],1,s));
		shaped("glass_pane/"+color,"glass_pane",new ItemStack(MDBlock.glassPane[g],16,s),"GGG","GGG",'G',new ItemStack(MDBlock.glass[g],1,s));
		shaped("glass_foggy_pane/"+color,"glass_foggy_pane",new ItemStack(MDBlock.glassFoggyPane[g],16,s),"GGG","GGG",'G',new ItemStack(MDBlock.glassFoggy[g],1,s));
		shapeless("redstone/"+color,"redstone",new ItemStack(Items.REDSTONE,9),new ItemStack(MDBlock.redstone[g],1,s));
		shapeless("lapis/"+color,"lapis",new ItemStack(Items.DYE,9,4),new ItemStack(MDBlock.lapis[g],1,s));
		shapeless("coal/"+color,"coal",new ItemStack(Items.COAL,9),new ItemStack(MDBlock.coal[g],1,s));

		// The vanilla recipes in dyed planks of one shade give the dyed block
		chests.add(shaped("chest/"+color,"chest",new ItemStack(MDBlock.chest[index]),"PPP","P P","PPP",'P',plank));
		workbenches.add(shaped("workbench/"+color,"workbench",new ItemStack(MDBlock.workbench[g],1,s),"PP","PP",'P',plank));
		bookshelves.add(shaped("bookshelf/"+color,"bookshelf",new ItemStack(MDBlock.bookshelf[g],1,s),"PPP","BBB","PPP",'P',plank,'B',Items.BOOK));

		smelting(new ItemStack(MDBlock.log[index]),new ItemStack(Items.COAL,1,1),0.15F);
		smelting(new ItemStack(MDBlock.cobble[g],1,s),new ItemStack(MDBlock.stone[g],1,s),0.1F);
		smelting(new ItemStack(MDBlock.stonebrick[g],1,s),new ItemStack(MDBlock.stonebrickCracked[g],1,s),0.1F);
		smelting(new ItemStack(MDBlock.sand[g],1,s),new ItemStack(MDBlock.glass[g],1,s),0.1F);
		smelting(new ItemStack(MDBlock.glass[g],1,s),new ItemStack(MDBlock.glassFoggy[g],1,s),0.1F);
		smelting(new ItemStack(MDBlock.clay[g],1,s),new ItemStack(MDBlock.hardenedClay[g],1,s),0.1F);

		registerNewerBlocks(index,g,s,dye);
	}
	/**
	 * The blocks from newer Minecraft versions, as in 1.7.10. Those with a vanilla 1.12 block are dyed like the other
	 * blocks: eight around a dye. Where a block has a vanilla recipe made from blocks this mod dyes, the same recipe
	 * works with dyed blocks of one shade (four dyed granite make four dyed polished granite). The rest have recipes of
	 * their own, noted below.
	 */
	private static void registerNewerBlocks(int index,int g,int s,ItemStack dye)
	{
		String color=ColorStrings.ALL[index];
		dyeing(MDBlock.granite,g,s,"stoneGranite");
		dyeing(MDBlock.andesite,g,s,"stoneAndesite");
		dyeing(MDBlock.polishedGranite,g,s,"stoneGranitePolished");
		dyeing(MDBlock.polishedDiorite,g,s,"stoneDioritePolished");
		dyeing(MDBlock.polishedAndesite,g,s,"stoneAndesitePolished");
		dyeing(MDBlock.concrete,g,s,new ItemStack(Blocks.CONCRETE,1,OreDictionary.WILDCARD_VALUE));
		dyeing(MDBlock.concretePowder,g,s,new ItemStack(Blocks.CONCRETE_POWDER,1,OreDictionary.WILDCARD_VALUE));
		dyeing(MDBlock.mossyCobble,g,s,new ItemStack(Blocks.MOSSY_COBBLESTONE));
		dyeing(MDBlock.mossyStonebrick,g,s,new ItemStack(Blocks.STONEBRICK,1,1));
		dyeing(MDBlock.netherBrick,g,s,new ItemStack(Blocks.NETHER_BRICK));
		dyeing(MDBlock.cutSandstone,g,s,new ItemStack(Blocks.SANDSTONE,1,2));
		dyeing(MDBlock.endStoneBrick,g,s,new ItemStack(Blocks.END_BRICKS));
		dyeing(MDBlock.boneBlock,g,s,new ItemStack(Blocks.BONE_BLOCK));

		square("polished_granite/"+color,MDBlock.polishedGranite,MDBlock.granite,g,s);
		// Speckled granite (not in vanilla): eight dyed granite around a flint. It smelts into smooth speckled granite.
		shaped("speckled_granite/"+color,"speckled_granite",new ItemStack(MDBlock.speckledGranite[g],8,s),"GGG","GFG","GGG",
				'G',new ItemStack(MDBlock.granite[g],1,s),'F',Items.FLINT);
		smelting(new ItemStack(MDBlock.speckledGranite[g],1,s),new ItemStack(MDBlock.smoothSpeckledGranite[g],1,s),0.1F);
		square("polished_diorite/"+color,MDBlock.polishedDiorite,MDBlock.diorite,g,s);
		square("polished_andesite/"+color,MDBlock.polishedAndesite,MDBlock.andesite,g,s);
		square("polished_basalt/"+color,MDBlock.polishedBasalt,MDBlock.basalt,g,s);
		square("cut_sandstone/"+color,MDBlock.cutSandstone,MDBlock.sandstone,g,s);

		// Concrete powder: four sand, four gravel and a dye, like vanilla
		shapeless("concrete_powder/"+color,"concrete_powder",new ItemStack(MDBlock.concretePowder[g],8,s),dye,
				"sand","sand","sand","sand",Blocks.GRAVEL,Blocks.GRAVEL,Blocks.GRAVEL,Blocks.GRAVEL);
		// Soul soil (not in 1.12): dyed soul sand and dirt
		shapeless("soul_soil/"+color,"soul_soil",new ItemStack(MDBlock.soulSoil[g],2,s),new ItemStack(MDBlock.soulsand[g],1,s),
				new ItemStack(Blocks.DIRT,1,0));
		// Chiseled nether bricks (not in 1.12): two dyed nether bricks on top of each other
		shaped("chiseled_nether_brick/"+color,"chiseled_nether_brick",new ItemStack(MDBlock.chiseledNetherBrick[g],1,s),"N","N",
				'N',new ItemStack(MDBlock.netherBrick[g],1,s));
		// A dyed bone block gives its bone meal back, like vanilla
		shapeless("bone_meal/"+color,"bone_meal",new ItemStack(Items.DYE,9,15),new ItemStack(MDBlock.boneBlock[g],1,s));
		// Crying obsidian (not in 1.12): eight dyed obsidian around a ghast tear
		shaped("crying_obsidian/"+color,"crying_obsidian",new ItemStack(MDBlock.cryingObsidian[g],8,s),"OOO","OTO","OOO",
				'O',new ItemStack(MDBlock.obsidian[g],1,s),'T',Items.GHAST_TEAR);
		// Netherite (not in 1.12): obsidian, gold and a dye
		shaped("netherite_block/"+color,"netherite_block",new ItemStack(MDBlock.netheriteBlock[g],4,s),"OGO","GDG","OGO",
				'O',"obsidian",'G',"ingotGold",'D',dye);
		// Chain (not in 1.12): two iron ingots and a dye
		shaped("chain/"+color,"chain",new ItemStack(MDBlock.chain[g],4,s),"I","D","I",'I',"ingotIron",'D',dye);
		shapeless("dye_from_cornflower/"+color,"dye_from_cornflower",dye.copy(),new ItemStack(MDBlock.cornflower[g],1,s));

		// Iron trapdoor and pistons: the vanilla one and a dye, and a dyed piston with a slimeball on top
		ItemStack piston=new ItemStack(MDBlock.piston,1,index);
		ItemStack stickyPiston=new ItemStack(MDBlock.stickyPiston,1,index);
		shapeless("dyeing/iron_trapdoor_"+color,"iron_trapdoor",new ItemStack(MDBlock.ironTrapdoor,1,index),Blocks.IRON_TRAPDOOR,dye);
		shapeless("dyeing/piston_"+color,"piston",piston,Blocks.PISTON,dye);
		shapeless("dyeing/sticky_piston_"+color,"sticky_piston",stickyPiston,Blocks.STICKY_PISTON,dye);
		shaped("sticky_piston/"+color,"sticky_piston",stickyPiston.copy(),"S","P",'S',"slimeball",'P',piston);

		smelting(new ItemStack(MDBlock.stone[g],1,s),new ItemStack(MDBlock.smoothStone[g],1,s),0.1F);
		smelting(new ItemStack(MDBlock.sandstone[g],1,s),new ItemStack(MDBlock.smoothSandstone[g],1,s),0.1F);
		smelting(new ItemStack(MDBlock.quartz[g],1,s),new ItemStack(MDBlock.smoothQuartz[g],1,s),0.1F);
		smelting(new ItemStack(MDBlock.netherBrick[g],1,s),new ItemStack(MDBlock.crackedNetherBrick[g],1,s),0.1F);
		smelting(new ItemStack(MDBlock.hardenedClay[g],1,s),new ItemStack(MDBlock.glazedTerracotta[g],1,s),0.1F);
		// Basalt forms from lava over soul soil in 1.16; here it is smelted from dyed soul soil, as in 1.7.10.
		smelting(new ItemStack(MDBlock.soulSoil[g],1,s),new ItemStack(MDBlock.basalt[g],1,s),0.1F);

		// Stairs, slabs, walls and fences from dyed blocks of one shade, with the vanilla shapes and amounts
		for(MDBlock.Shape shape:MDBlock.SHAPES)
		{
			ItemStack base=new ItemStack(shape.base[g],1,s);
			String name=((ITileColoredBlock)shape.block).getTypeName();
			switch(shape.kind)
			{
			case STAIRS:
				shaped(name+"/"+color,name,new ItemStack(shape.block,4,index),"S  ","SS ","SSS",'S',base);
				break;
			case SLAB:
				shaped(name+"/"+color,name,new ItemStack(shape.block,6,index),"SSS",'S',base);
				break;
			case WALL:
				shaped(name+"/"+color,name,new ItemStack(shape.block,6,index),"SSS","SSS",'S',base);
				break;
			case FENCE:
				shaped(name+"/"+color,name,new ItemStack(shape.block,3,index),"PSP","PSP",'P',base,'S',"stickWood");
				break;
			}
		}
	}
	/**
	 * The rest of the blocks the newer versions have (as in 1.16.5). Those with a vanilla 1.12 block are dyed like the
	 * others, eight around a dye; the planks of each wood only take planks of that wood, so that each keeps its own
	 * dyed planks. Those 1.12 lacks have recipes of their own, noted below, and lily of the valley grows in the world
	 * like the cornflower.
	 */
	private static void registerMissingBlocks(int index,List<IRecipe> chests,List<IRecipe> workbenches,List<IRecipe> bookshelves,List<IRecipe> signs)
	{
		int g=ColorStrings.groupOf(index);
		int s=ColorStrings.shadeOf(index);
		String color=ColorStrings.ALL[index];
		ItemStack dye=new ItemStack(MDItem.dye[g],1,s);
		dyeing(MDBlock.endStone,g,s,new ItemStack(Blocks.END_STONE));
		dyeing(MDBlock.chiseledSandstone,g,s,new ItemStack(Blocks.SANDSTONE,1,1));
		dyeing(MDBlock.chiseledQuartz,g,s,new ItemStack(Blocks.QUARTZ_BLOCK,1,1));
		dyeing(MDBlock.quartzPillar,g,s,new ItemStack(Blocks.QUARTZ_BLOCK,1,2));
		dyeing(MDBlock.gravel,g,s,new ItemStack(Blocks.GRAVEL));
		dyeing(MDBlock.ice,g,s,new ItemStack(Blocks.ICE));
		dyeing(MDBlock.packedIce,g,s,new ItemStack(Blocks.PACKED_ICE));
		dyeing(MDBlock.snow,g,s,new ItemStack(Blocks.SNOW));
		dyeing(MDBlock.sprucePlank,g,s,wood(MDBlock.sprucePlank,1));
		dyeing(MDBlock.birchPlank,g,s,wood(MDBlock.birchPlank,2));
		dyeing(MDBlock.junglePlank,g,s,wood(MDBlock.junglePlank,3));
		dyeing(MDBlock.acaciaPlank,g,s,wood(MDBlock.acaciaPlank,4));
		dyeing(MDBlock.darkOakPlank,g,s,wood(MDBlock.darkOakPlank,5));
		dyeing(MDBlock.poppy,g,s,new ItemStack(Blocks.RED_FLOWER,1,0));
		dyeing(MDBlock.blueOrchid,g,s,new ItemStack(Blocks.RED_FLOWER,1,1));
		dyeing(MDBlock.allium,g,s,new ItemStack(Blocks.RED_FLOWER,1,2));
		dyeing(MDBlock.azureBluet,g,s,new ItemStack(Blocks.RED_FLOWER,1,3));
		dyeing(MDBlock.oxeyeDaisy,g,s,new ItemStack(Blocks.RED_FLOWER,1,8));
		dyeing(MDBlock.dandelion,g,s,new ItemStack(Blocks.YELLOW_FLOWER));

		// Like the vanilla blocks: two quartz blocks on top of each other make two pillars, and two slabs a chiseled block
		shaped("quartz_pillar/"+color,"quartz_pillar",new ItemStack(MDBlock.quartzPillar[g],2,s),"Q","Q",'Q',new ItemStack(MDBlock.quartz[g],1,s));
		shaped("chiseled_quartz/"+color,"chiseled_quartz",new ItemStack(MDBlock.chiseledQuartz[g],1,s),"S","S",'S',slab("quartz",index));
		shaped("chiseled_sandstone/"+color,"chiseled_sandstone",new ItemStack(MDBlock.chiseledSandstone[g],1,s),"S","S",'S',slab("sandstone",index));
		// Quartz bricks (not in 1.12): four dyed quartz blocks in a square, like 1.16
		square("quartz_bricks/"+color,MDBlock.quartzBricks,MDBlock.quartz,g,s);

		// A small flower makes one dye, a tall one two
		for(Block[] flower:new Block[][]{MDBlock.allium,MDBlock.azureBluet,MDBlock.blueOrchid,MDBlock.dandelion,MDBlock.lilyOfTheValley,
				MDBlock.oxeyeDaisy,MDBlock.poppy})
		{
			String type=((IColoredBlock)flower[g]).getTypeName();
			shapeless("dye_from_"+type+"/"+color,"dye_from_"+type,dye.copy(),new ItemStack(flower[g],1,s));
		}
		tallFlower(MDBlock.lilac,new ItemStack(Blocks.DOUBLE_PLANT,1,1),index,dye);
		tallFlower(MDBlock.roseBush,new ItemStack(Blocks.DOUBLE_PLANT,1,4),index,dye);
		tallFlower(MDBlock.peony,new ItemStack(Blocks.DOUBLE_PLANT,1,5),index,dye);

		// Dyed planks of the other woods also make a dyed chest, crafting table and bookshelf, as oak ones do
		for(Block[] planks:new Block[][]{MDBlock.sprucePlank,MDBlock.birchPlank,MDBlock.junglePlank,MDBlock.acaciaPlank,MDBlock.darkOakPlank})
		{
			ItemStack plank=new ItemStack(planks[g],1,s);
			String type=((IColoredBlock)planks[g]).getTypeName();
			chests.add(shaped("chest/"+type+"_"+color,"chest",new ItemStack(MDBlock.chest[index]),"PPP","P P","PPP",'P',plank));
			workbenches.add(shaped("workbench/"+type+"_"+color,"workbench",new ItemStack(MDBlock.workbench[g],1,s),"PP","PP",'P',plank));
			bookshelves.add(shaped("bookshelf/"+type+"_"+color,"bookshelf",new ItemStack(MDBlock.bookshelf[g],1,s),"PPP","BBB","PPP",'P',plank,'B',Items.BOOK));
		}

		registerFurnishings(index,g,s,dye);

		// Boats: five dyed oak planks of one shade, like vanilla, or any boat and a dye
		if(MDItem.boat!=null)
		{
			ItemStack boat=new ItemStack(MDItem.boat,1,index);
			shaped("boat/"+color,"boat",boat,"P P","PPP",'P',new ItemStack(MDBlock.plank[g],1,s));
			shapeless("dyeing/boat_"+color,"boat",boat.copy(),boats(),dye);
		}

		// Signs: six dyed oak planks of one shade and a stick, like vanilla, or eight vanilla signs around a dye
		ItemStack sign=new ItemStack(MDItem.sign,3,index);
		signs.add(shaped("sign/"+color,"sign",sign,"PPP","PPP"," S ",'P',new ItemStack(MDBlock.plank[g],1,s),'S',"stickWood"));
		shaped("dyeing/sign_"+color,"sign",new ItemStack(MDItem.sign,8,index),"SSS","SDS","SSS",'S',Items.SIGN,'D',dye);
	}
	/**
	 * Carpets, beds, banners and shulker boxes, from dyed wool like the vanilla ones, or dyed from vanilla ones. Banners
	 * and shulker boxes keep their patterns and contents.
	 */
	private static void registerFurnishings(int index,int g,int s,ItemStack dye)
	{
		String color=ColorStrings.ALL[index];
		ItemStack wool=new ItemStack(MDBlock.wool[g],1,s);
		shaped("carpet/"+color,"carpet",new ItemStack(MDBlock.carpet[g],3,s),"WW",'W',wool);
		dyeing(MDBlock.carpet,g,s,anyOf(new ItemStack(Blocks.CARPET,1,OreDictionary.WILDCARD_VALUE),MDBlock.carpet));
		// Beds remember their planks (see BedRecipe); a dyed bed can be dyed again, keeping them.
		bed(new ShapedOreRecipe(new ResourceLocation(Reference.MOD_ID,"bed"),new ItemStack(MDItem.bed,1,index),"WWW","PPP",
				'W',wool,'P',"plankWood"),"bed/"+color);
		bed(new ShapelessOreRecipe(new ResourceLocation(Reference.MOD_ID,"bed"),new ItemStack(MDItem.bed,1,index),
				Ingredient.fromStacks(new ItemStack(Items.BED,1,0),new ItemStack(MDItem.bed,1,OreDictionary.WILDCARD_VALUE)),dye),"dyeing/bed_"+color);
		shaped("banner/"+color,"banner",new ItemStack(MDItem.banner,1,index),"WWW","WWW"," S ",'W',wool,'S',"stickWood");
		keepNbt("dyeing/banner_"+color,"banner",new ItemStack(MDItem.banner,1,index),new ItemStack(Items.BANNER,1,15),dye);
		keepNbt("dyeing/shulker_box_"+color,"shulker_box",new ItemStack(MDBlock.shulkerBox,1,index),shulkerBoxes(),dye);
	}
	/** Every boat, vanilla and dyed. */
	private static Ingredient boats()
	{
		return Ingredient.fromStacks(new ItemStack(Items.BOAT),new ItemStack(Items.SPRUCE_BOAT),new ItemStack(Items.BIRCH_BOAT),
				new ItemStack(Items.JUNGLE_BOAT),new ItemStack(Items.ACACIA_BOAT),new ItemStack(Items.DARK_OAK_BOAT),
				new ItemStack(MDItem.boat,1,OreDictionary.WILDCARD_VALUE));
	}
	/** Every shulker box, vanilla and dyed. */
	private static Ingredient shulkerBoxes()
	{
		List<ItemStack> boxes=new ArrayList<ItemStack>();
		for(EnumDyeColor color:EnumDyeColor.values())
		{
			boxes.add(new ItemStack(BlockShulkerBox.getBlockByColor(color)));
		}
		boxes.add(new ItemStack(MDBlock.shulkerBox,1,OreDictionary.WILDCARD_VALUE));
		return Ingredient.fromStacks(boxes.toArray(new ItemStack[0]));
	}
	/** A vanilla block and every shade of its dyed kind, so dyed blocks can be dyed again. */
	private static Ingredient anyOf(ItemStack vanilla,Block[] dyed)
	{
		ItemStack[] stacks=new ItemStack[dyed.length+1];
		stacks[0]=vanilla;
		for(int i=0;i<dyed.length;i++)
		{
			stacks[i+1]=new ItemStack(dyed[i],1,OreDictionary.WILDCARD_VALUE);
		}
		return Ingredient.fromStacks(stacks);
	}
	/** The vanilla planks of a wood and every dyed shade of them, so dyed planks can be dyed again. */
	private static Ingredient wood(Block[] dyed,int vanillaMeta)
	{
		ItemStack[] stacks=new ItemStack[dyed.length+1];
		stacks[0]=new ItemStack(Blocks.PLANKS,1,vanillaMeta);
		for(int i=0;i<dyed.length;i++)
		{
			stacks[i+1]=new ItemStack(dyed[i],1,OreDictionary.WILDCARD_VALUE);
		}
		return Ingredient.fromStacks(stacks);
	}
	/** The dyed slab of a kind ("quartz" for quartz_slab) in a color. */
	private static ItemStack slab(String kind,int index)
	{
		for(MDBlock.Shape shape:MDBlock.SHAPES)
		{
			if(shape.kind==MDBlock.Shape.Kind.SLAB&&((ITileColoredBlock)shape.block).getTypeName().equals(kind+"_slab"))
			{
				return new ItemStack(shape.block,1,index);
			}
		}
		throw new IllegalArgumentException("No dyed slab of "+kind);
	}
	/** Eight vanilla tall flowers around a dye make eight dyed ones, and a dyed one makes two dyes. */
	private static void tallFlower(Block flower,ItemStack vanilla,int index,ItemStack dye)
	{
		String type=((ITileColoredBlock)flower).getTypeName();
		String color=ColorStrings.ALL[index];
		shaped("dyeing/"+type+"_"+color,type,new ItemStack(flower,8,index),"SSS","SDS","SSS",'S',vanilla,'D',dye);
		ItemStack dyes=dye.copy();
		dyes.setCount(2);
		shapeless("dye_from_"+type+"/"+color,"dye_from_"+type,dyes,new ItemStack(flower,1,index));
	}
	/** Four dyed blocks of one shade in a square make four of another dyed block, like vanilla polished stone. */
	private static void square(String name,Block[] output,Block[] input,int group,int shade)
	{
		shaped(name,name.substring(0,name.indexOf('/')),new ItemStack(output[group],4,shade),"SS","SS",'S',new ItemStack(input[group],1,shade));
	}
	/** Eight of the given blocks (an ore name or a stack) around a dye make eight dyed blocks of its shade. */
	private static void invertedLamp(Block lamp,Block inverted,int shade,String color)
	{
		String type=((IColoredBlock)inverted).getTypeName();
		shapeless(type+"/"+color,type,new ItemStack(inverted,1,shade),new ItemStack(lamp,1,shade),new ItemStack(Blocks.REDSTONE_TORCH));
		String back=((IColoredBlock)lamp).getTypeName()+"_from_inverted";
		shapeless(back+"/"+color,back,new ItemStack(lamp,1,shade),new ItemStack(inverted,1,shade));
	}
	private static void dyeing(Block[] dyed,int group,int shade,Object ore)
	{
		String type=((IColoredBlock)dyed[group]).getTypeName();
		shaped("dyeing/"+type+"_"+ColorStrings.GROUPS[group][shade],type,new ItemStack(dyed[group],8,shade),
				"SSS","SDS","SSS",'S',ore,'D',new ItemStack(MDItem.dye[group],1,shade));
	}
	/** A dyed block (any shade) and a water bucket give the vanilla block back; the bucket is returned empty. */
	private static void registerWashing()
	{
		for(Map.Entry<Block,ItemStack> entry:MDBlock.WASHED.entrySet())
		{
			Block dyed=entry.getKey();
			String name="washing/"+dyed.getRegistryName().getResourcePath();
			ItemStack anyShade=new ItemStack(dyed,1,OreDictionary.WILDCARD_VALUE);
			if(dyed instanceof BlockShulkerBox||MDBlock.WASH_KEEPS_NBT.contains(dyed))
			{
				// The box keeps its contents.
				keepNbt(name,"washing",entry.getValue().copy(),anyShade,Items.WATER_BUCKET);
			}
			else
			{
				shapeless(name,"washing",entry.getValue().copy(),anyShade,Items.WATER_BUCKET);
			}
		}
		shapeless("washing/sign","washing",new ItemStack(Items.SIGN),new ItemStack(MDItem.sign,1,OreDictionary.WILDCARD_VALUE),Items.WATER_BUCKET);
		// A bed of planks other than oak washes into a white bed that keeps them.
		bed(new ShapelessOreRecipe(new ResourceLocation(Reference.MOD_ID,"washing"),new ItemStack(Items.BED,1,0),
				new ItemStack(MDItem.bed,1,OreDictionary.WILDCARD_VALUE),Items.WATER_BUCKET),"washing/bed");
		keepNbt("washing/banner","washing",new ItemStack(Items.BANNER,1,15),new ItemStack(MDItem.banner,1,OreDictionary.WILDCARD_VALUE),Items.WATER_BUCKET);
		// The vanilla banner recipes (adding a pattern, copying one) for dyed banners.
		registry.register(new DyedBannerRecipe(new RecipesBanners.RecipeAddPattern()).setRegistryName(Reference.MOD_ID,"banner_add_pattern"));
		registry.register(new DyedBannerRecipe(new RecipesBanners.RecipeDuplicatePattern()).setRegistryName(Reference.MOD_ID,"banner_duplicate"));
	}
	private static void bed(IRecipe recipe,String name)
	{
		registry.register(new BedRecipe(recipe).setRegistryName(Reference.MOD_ID,name));
	}
	/** Swaps the vanilla bed recipes for ones that remember the planks (see BedRecipe). */
	private static void registerVanillaBeds()
	{
		for(EnumDyeColor color:EnumDyeColor.values())
		{
			String name=(color==EnumDyeColor.SILVER?"light_gray":color.getName())+"_bed";
			IRecipe original=registry.getValue(new ResourceLocation("minecraft",name));
			if(original!=null&&!(original instanceof BedRecipe))
			{
				registry.register(new BedRecipe(original).setRegistryName("minecraft",name));
			}
		}
	}
	/** Makes a vanilla recipe step aside for the mod's recipes that use the same shape. */
	private static void guard(String vanillaName,List<IRecipe> preferred)
	{
		IRecipe original=registry.getValue(new ResourceLocation("minecraft",vanillaName));
		if(original!=null&&original.getClass()==ShapedRecipes.class)
		{
			registry.register(new GuardedShapedRecipe((ShapedRecipes)original,preferred));
		}
		else
		{
			LogHelper.warn("The vanilla recipe "+vanillaName+" was changed by another mod; dyed planks of one shade may give its result");
		}
	}

	private static IRecipe shaped(String name,String group,ItemStack result,Object... recipe)
	{
		IRecipe r=new ShapedOreRecipe(new ResourceLocation(Reference.MOD_ID,group),result,recipe).setRegistryName(Reference.MOD_ID,name);
		registry.register(r);
		return r;
	}
	private static void keepNbt(String name,String group,ItemStack result,Object... recipe)
	{
		registry.register(new KeepNbtShapelessRecipe(new ResourceLocation(Reference.MOD_ID,group),result,recipe).setRegistryName(Reference.MOD_ID,name));
	}
	private static IRecipe shapeless(String name,String group,ItemStack result,Object... recipe)
	{
		IRecipe r=new ShapelessOreRecipe(new ResourceLocation(Reference.MOD_ID,group),result,recipe).setRegistryName(Reference.MOD_ID,name);
		registry.register(r);
		return r;
	}
	private static void smelting(ItemStack input,ItemStack output,float xp)
	{
		GameRegistry.addSmelting(input,output,xp);
	}
}
