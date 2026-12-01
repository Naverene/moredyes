package info.kg6jay.moredyes.client;

import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.entity.item.EntityBoat;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import info.kg6jay.moredyes.Colors;
import info.kg6jay.moredyes.Textures;
import info.kg6jay.moredyes.entity.EntityDyedBoat;

/** Draws a dyed boat as the vanilla boat, from a grey copy of its texture tinted in the boat's color. */
@SideOnly(Side.CLIENT)
public class RenderDyedBoat extends RenderBoat {

    @Override
    public void renderBoat(EntityBoat entity, double x, double y, double z, float yaw, float partialTicks) {
        int rgb = Colors.rgb(((EntityDyedBoat) entity).getColor());
        GL11.glColor4f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, 1.0F);
        super.renderBoat(entity, x, y, z, yaw, partialTicks);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Vanilla's boat renderer binds the boat texture by name; the dyed boat's grey one goes in its place. */
    @Override
    protected void loadTexture(String texture) {
        super.loadTexture("/item/boat.png".equals(texture) ? Textures.BOAT : texture);
    }
}
