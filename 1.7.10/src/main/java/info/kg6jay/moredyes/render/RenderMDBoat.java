package info.kg6jay.moredyes.render;

import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import info.kg6jay.moredyes.client.TintedTextures;
import info.kg6jay.moredyes.entity.EntityMDBoat;
import info.kg6jay.moredyes.utility.ColorIndex;

/** Draws a dyed boat as the vanilla boat, from a grey copy of its texture tinted in the boat's color. */
@SideOnly(Side.CLIENT)
public class RenderMDBoat extends RenderBoat {

    private final ResourceLocation texture = TintedTextures.modelTexture("boat/model");

    @Override
    public void doRender(EntityBoat entity, double x, double y, double z, float yaw, float partialTicks) {
        int rgb = ColorIndex.rgb(((EntityMDBoat) entity).getColor());
        GL11.glColor4f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, 1.0F);
        super.doRender(entity, x, y, z, yaw, partialTicks);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityBoat entity) {
        return this.texture;
    }
}
