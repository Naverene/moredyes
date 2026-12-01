package net.neverandy.moredyes.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.neverandy.moredyes.MoreDyes;
import net.neverandy.moredyes.block.TileColor;
import net.neverandy.moredyes.entity.EntityDyedBoat;
import net.neverandy.moredyes.reference.ColorStrings;
import net.neverandy.moredyes.reference.Reference;

/** The dyed boat, in every color; the damage is the color's position in ColorStrings.ALL. It places like the vanilla boat. */
public class ItemDyedBoat extends Item
{
	public ItemDyedBoat()
	{
		this.setMaxStackSize(1);
		this.setMaxDamage(0);
		this.setHasSubtypes(true);
		this.setRegistryName(Reference.MOD_ID,"boat");
		this.setUnlocalizedName(Reference.MOD_ID+".boat");
		this.setCreativeTab(MoreDyes.tabTrees);
	}
	@Override
	public String getItemStackDisplayName(ItemStack stack)
	{
		return ItemBlockColored.coloredName(ColorStrings.ALL[TileColor.clamp(stack.getMetadata())],this.getUnlocalizedName()+".name");
	}
	@Override
	public void getSubItems(CreativeTabs tab,NonNullList<ItemStack> items)
	{
		if(this.isInCreativeTab(tab))
		{
			for(int i=0;i<ColorStrings.ALL.length;i++)
			{
				items.add(new ItemStack(this,1,i));
			}
		}
	}
	/** Vanilla's ItemBoat, placing a dyed boat of the item's color. */
	@Override
	public ActionResult<ItemStack> onItemRightClick(World world,EntityPlayer player,EnumHand hand)
	{
		ItemStack stack=player.getHeldItem(hand);
		float pitch=player.prevRotationPitch+(player.rotationPitch-player.prevRotationPitch);
		float yaw=player.prevRotationYaw+(player.rotationYaw-player.prevRotationYaw);
		Vec3d eye=new Vec3d(player.prevPosX+(player.posX-player.prevPosX),
				player.prevPosY+(player.posY-player.prevPosY)+player.getEyeHeight(),player.prevPosZ+(player.posZ-player.prevPosZ));
		float cosYaw=MathHelper.cos(-yaw*0.017453292F-(float)Math.PI);
		float sinYaw=MathHelper.sin(-yaw*0.017453292F-(float)Math.PI);
		float cosPitch=-MathHelper.cos(-pitch*0.017453292F);
		float sinPitch=MathHelper.sin(-pitch*0.017453292F);
		Vec3d reach=eye.addVector(sinYaw*cosPitch*5.0D,sinPitch*5.0D,cosYaw*cosPitch*5.0D);
		RayTraceResult hit=world.rayTraceBlocks(eye,reach,true);
		if(hit==null)
		{
			return new ActionResult<ItemStack>(EnumActionResult.PASS,stack);
		}
		Vec3d look=player.getLook(1.0F);
		List<Entity> entities=world.getEntitiesWithinAABBExcludingEntity(player,
				player.getEntityBoundingBox().expand(look.x*5.0D,look.y*5.0D,look.z*5.0D).grow(1.0D));
		for(Entity entity:entities)
		{
			if(entity.canBeCollidedWith())
			{
				AxisAlignedBB box=entity.getEntityBoundingBox().grow(entity.getCollisionBorderSize());
				if(box.contains(eye))
				{
					return new ActionResult<ItemStack>(EnumActionResult.PASS,stack);
				}
			}
		}
		if(hit.typeOfHit!=RayTraceResult.Type.BLOCK)
		{
			return new ActionResult<ItemStack>(EnumActionResult.PASS,stack);
		}
		Block block=world.getBlockState(hit.getBlockPos()).getBlock();
		boolean water=block==Blocks.WATER||block==Blocks.FLOWING_WATER;
		EntityDyedBoat boat=new EntityDyedBoat(world,hit.hitVec.x,water?hit.hitVec.y-0.12D:hit.hitVec.y,hit.hitVec.z,stack.getMetadata());
		boat.rotationYaw=player.rotationYaw;
		if(!world.getCollisionBoxes(boat,boat.getEntityBoundingBox().grow(-0.1D)).isEmpty())
		{
			return new ActionResult<ItemStack>(EnumActionResult.FAIL,stack);
		}
		if(!world.isRemote)
		{
			world.spawnEntity(boat);
		}
		if(!player.capabilities.isCreativeMode)
		{
			stack.shrink(1);
		}
		player.addStat(StatList.getObjectUseStats(this));
		return new ActionResult<ItemStack>(EnumActionResult.SUCCESS,stack);
	}
}
