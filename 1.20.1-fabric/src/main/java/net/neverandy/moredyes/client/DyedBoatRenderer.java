package net.neverandy.moredyes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.WaterPatchModel;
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
import net.neverandy.moredyes.entity.DyedChestBoat;
import net.neverandy.moredyes.reference.ColorStrings;
import net.neverandy.moredyes.reference.Reference;
import org.joml.Quaternionf;

/**
 * Draws a dyed boat like vanilla's BoatRenderer, with the oak boat model and a grey texture tinted in the boat's color.
 * A chest boat's chest is drawn over it untinted, from a second texture holding only the chest.
 */
public class DyedBoatRenderer<T extends Boat> extends EntityRenderer<T>
{
    private static final ResourceLocation BOAT = new ResourceLocation(Reference.MOD_ID, "textures/entity/boat/dyed.png");
    private static final ResourceLocation CHEST_BOAT = new ResourceLocation(Reference.MOD_ID, "textures/entity/chest_boat/dyed.png");
    private static final ResourceLocation CHEST = new ResourceLocation(Reference.MOD_ID, "textures/entity/chest_boat/dyed_chest.png");

    private final ListModel<Boat> model;
    private final boolean chest;

    public DyedBoatRenderer(EntityRendererProvider.Context context, boolean chest)
    {
        super(context);
        shadowRadius = 0.8F;
        this.chest = chest;
        model = chest ? new ChestBoatModel(context.bakeLayer(ModelLayers.createChestBoatModelName(Boat.Type.OAK)))
                : new BoatModel(context.bakeLayer(ModelLayers.createBoatModelName(Boat.Type.OAK)));
    }

    @Override
    public void render(T boat, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light)
    {
        pose.pushPose();
        pose.translate(0.0F, 0.375F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        float hurt = boat.getHurtTime() - partialTicks;
        float damage = Math.max(0.0F, boat.getDamage() - partialTicks);
        if (hurt > 0.0F)
        {
            pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 10.0F * boat.getHurtDir()));
        }
        float bubble = boat.getBubbleAngle(partialTicks);
        if (!Mth.equal(bubble, 0.0F))
        {
            pose.mulPose(new Quaternionf().setAngleAxis(bubble * ((float) Math.PI / 180F), 1.0F, 0.0F, 1.0F));
        }
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        model.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);

        int rgb = ColorHandlers.vivid(Integer.parseInt(ColorStrings.ALL[colorOf(boat)], 16));
        float r = (rgb >> 16 & 0xFF) / 255.0F, g = (rgb >> 8 & 0xFF) / 255.0F, b = (rgb & 0xFF) / 255.0F;
        VertexConsumer tinted = buffers.getBuffer(RenderType.entityCutoutNoCull(chest ? CHEST_BOAT : BOAT));
        model.renderToBuffer(pose, tinted, light, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
        if (chest)
        {
            VertexConsumer plain = buffers.getBuffer(RenderType.entityCutoutNoCull(CHEST));
            model.renderToBuffer(pose, plain, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
        if (!boat.isUnderWater() && model instanceof WaterPatchModel patch)
        {
            patch.waterPatch().render(pose, buffers.getBuffer(RenderType.waterMask()), light, OverlayTexture.NO_OVERLAY);
        }
        pose.popPose();
        super.render(boat, yaw, partialTicks, pose, buffers, light);
    }

    private static int colorOf(Boat boat)
    {
        if (boat instanceof DyedChestBoat dyed)
        {
            return dyed.getColor();
        }
        return boat instanceof DyedBoat dyed ? dyed.getColor() : 0;
    }

    @Override
    public ResourceLocation getTextureLocation(T boat)
    {
        return chest ? CHEST_BOAT : BOAT;
    }
}
