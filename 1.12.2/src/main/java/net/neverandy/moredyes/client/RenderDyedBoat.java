package net.neverandy.moredyes.client;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.neverandy.moredyes.block.TileColor;
import net.neverandy.moredyes.entity.EntityDyedBoat;
import net.neverandy.moredyes.reference.Reference;

/** Draws a dyed boat as the vanilla boat, from one grey texture tinted in its color, like the dyed blocks. */
@SideOnly(Side.CLIENT)
public class RenderDyedBoat extends RenderBoat
{
	private static final ResourceLocation TEXTURE=new ResourceLocation(Reference.MOD_ID,"textures/entity/boat/dyed.png");

	public RenderDyedBoat(RenderManager manager)
	{
		super(manager);
	}
	@Override
	public void doRender(EntityBoat entity,double x,double y,double z,float yaw,float partialTicks)
	{
		int rgb=TileColor.rgb(((EntityDyedBoat)entity).getColor());
		GlStateManager.color((rgb>>16&255)/255.0F,(rgb>>8&255)/255.0F,(rgb&255)/255.0F,1.0F);
		super.doRender(entity,x,y,z,yaw,partialTicks);
		GlStateManager.color(1.0F,1.0F,1.0F,1.0F);
	}
	@Override
	protected ResourceLocation getEntityTexture(EntityBoat entity)
	{
		return TEXTURE;
	}
}
