package net.neverandy.moredyes.entity;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.neverandy.moredyes.block.TileColor;
import net.neverandy.moredyes.item.MDItem;
import net.neverandy.moredyes.reference.ColorStrings;

/**
 * A dyed boat: a vanilla oak boat that keeps its color (the position in ColorStrings.ALL), saved as its hex. It drops
 * and is picked as the dyed boat item of its color, and is drawn by RenderDyedBoat.
 */
public class EntityDyedBoat extends EntityBoat
{
	private static final DataParameter<Integer> COLOR=EntityDataManager.createKey(EntityDyedBoat.class,DataSerializers.VARINT);

	public EntityDyedBoat(World world)
	{
		super(world);
	}
	public EntityDyedBoat(World world,double x,double y,double z,int color)
	{
		super(world,x,y,z);
		this.setColor(color);
	}
	@Override
	protected void entityInit()
	{
		super.entityInit();
		this.dataManager.register(COLOR,0);
	}
	public int getColor()
	{
		return TileColor.clamp(this.dataManager.get(COLOR));
	}
	public void setColor(int color)
	{
		this.dataManager.set(COLOR,TileColor.clamp(color));
	}
	@Override
	public Item getItemBoat()
	{
		return MDItem.boat;
	}
	/** The boat item it drops when broken keeps its color; anything else (the planks it breaks into) drops as usual. */
	@Override
	public EntityItem dropItemWithOffset(Item item,int size,float offsetY)
	{
		return item==MDItem.boat?this.entityDropItem(new ItemStack(item,size,this.getColor()),offsetY):super.dropItemWithOffset(item,size,offsetY);
	}
	@Override
	public ItemStack getPickedResult(RayTraceResult target)
	{
		return new ItemStack(MDItem.boat,1,this.getColor());
	}
	@Override
	protected void writeEntityToNBT(NBTTagCompound compound)
	{
		super.writeEntityToNBT(compound);
		compound.setString("Color",ColorStrings.ALL[this.getColor()]);
	}
	@Override
	protected void readEntityFromNBT(NBTTagCompound compound)
	{
		super.readEntityFromNBT(compound);
		int color=java.util.Arrays.asList(ColorStrings.ALL).indexOf(compound.getString("Color"));
		this.setColor(Math.max(color,0));
	}
}
