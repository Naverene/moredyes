package net.neverandy.moredyes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import net.neverandy.moredyes.entity.DyedBoat;
import net.neverandy.moredyes.reference.ColorStrings;
import net.neverandy.moredyes.reference.Reference;

/**
 * Draws a dyed boat like vanilla's BoatRenderer, with the oak boat model and a grey texture tinted in the boat's color.
 */
public class DyedBoatRenderer<T extends Boat> extends EntityRenderer<T>
{
    private static final ResourceLocation BOAT = new ResourceLocation(Reference.MOD_ID, "textures/entity/boat/dyed.png");

    private final BoatModel model;

    public DyedBoatRenderer(EntityRendererProvider.Context context)
    {
        super(context);
        shadowRadius = 0.8F;
        model = new BoatModel(context.bakeLayer(ModelLayers.createBoatModelName(Boat.Type.OAK)));
    }

    @Override
    public void render(T boat, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light)
    {
        pose.pushPose();
        pose.translate(0.0F, 0.375F, 0.0F);
        pose.mulPose(Vector3f.YP.rotationDegrees(180.0F - yaw));
        float hurt = boat.getHurtTime() - partialTicks;
        float damage = Math.max(0.0F, boat.getDamage() - partialTicks);
        if (hurt > 0.0F)
        {
            pose.mulPose(Vector3f.XP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 10.0F * boat.getHurtDir()));
        }
        float bubble = boat.getBubbleAngle(partialTicks);
        if (!Mth.equal(bubble, 0.0F))
        {
            pose.mulPose(new Quaternion(new Vector3f(1.0F, 0.0F, 1.0F), bubble, true));
        }
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.mulPose(Vector3f.YP.rotationDegrees(90.0F));
        model.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);

        int rgb = ColorHandlers.vivid(Integer.parseInt(ColorStrings.ALL[colorOf(boat)], 16));
        float r = (rgb >> 16 & 0xFF) / 255.0F, g = (rgb >> 8 & 0xFF) / 255.0F, b = (rgb & 0xFF) / 255.0F;
        VertexConsumer tinted = buffers.getBuffer(RenderType.entityCutoutNoCull(BOAT));
        model.renderToBuffer(pose, tinted, light, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
        if (!boat.isUnderWater())
        {
            model.waterPatch().render(pose, buffers.getBuffer(RenderType.waterMask()), light, OverlayTexture.NO_OVERLAY);
        }
        pose.popPose();
        super.render(boat, yaw, partialTicks, pose, buffers, light);
    }

    private static int colorOf(Boat boat)
    {
        return boat instanceof DyedBoat dyed ? dyed.getColor() : 0;
    }

    @Override
    public ResourceLocation getTextureLocation(T boat)
    {
        return BOAT;
    }
}
