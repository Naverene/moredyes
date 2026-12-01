package net.neverandy.moredyes.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.model.BoatModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3f;
import net.neverandy.moredyes.entity.DyedBoat;
import net.neverandy.moredyes.reference.ColorStrings;
import net.neverandy.moredyes.reference.Reference;

/** Draws a dyed boat like vanilla's BoatRenderer, with the boat model and a grey texture tinted in the boat's color. */
public class DyedBoatRenderer extends EntityRenderer<DyedBoat>
{
    private static final ResourceLocation BOAT = new ResourceLocation(Reference.MOD_ID, "textures/entity/boat/dyed.png");
    private final BoatModel model = new BoatModel();

    public DyedBoatRenderer(EntityRendererManager manager)
    {
        super(manager);
        shadowSize = 0.8F;
    }

    @Override
    public void render(DyedBoat boat, float yaw, float partialTicks, MatrixStack pose, IRenderTypeBuffer buffers, int light)
    {
        pose.push();
        pose.translate(0.0D, 0.375D, 0.0D);
        pose.rotate(Vector3f.YP.rotationDegrees(180.0F - yaw));
        float hurt = boat.getTimeSinceHit() - partialTicks;
        float damage = Math.max(0.0F, boat.getDamageTaken() - partialTicks);
        if (hurt > 0.0F)
        {
            pose.rotate(Vector3f.XP.rotationDegrees(MathHelper.sin(hurt) * hurt * damage / 10.0F * boat.getForwardDirection()));
        }
        float rocking = boat.getRockingAngle(partialTicks);
        if (!MathHelper.epsilonEquals(rocking, 0.0F))
        {
            pose.rotate(new Quaternion(new Vector3f(1.0F, 0.0F, 1.0F), rocking, true));
        }
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.rotate(Vector3f.YP.rotationDegrees(90.0F));
        model.setRotationAngles(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);

        int rgb = ColorHandlers.vivid(Integer.parseInt(ColorStrings.ALL[boat.getColor()], 16));
        float r = (rgb >> 16 & 0xFF) / 255.0F, g = (rgb >> 8 & 0xFF) / 255.0F, b = (rgb & 0xFF) / 255.0F;
        IVertexBuilder tinted = buffers.getBuffer(RenderType.getEntityCutoutNoCull(BOAT));
        model.render(pose, tinted, light, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
        if (!boat.canSwim())
        {
            model.func_228245_c_().render(pose, buffers.getBuffer(RenderType.getWaterMask()), light, OverlayTexture.NO_OVERLAY);
        }
        pose.pop();
        super.render(boat, yaw, partialTicks, pose, buffers, light);
    }

    @Override
    public ResourceLocation getEntityTexture(DyedBoat boat)
    {
        return BOAT;
    }
}
