package net.neverandy.moredyes.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.neverandy.moredyes.entity.DyedBoat;

import java.util.List;
import java.util.function.Predicate;

/** A dyed boat. It places the boat like vanilla's BoatItem, in its color. */
public class DyedBoatItem extends Item
{
    private static final Predicate<Entity> ENTITY_PREDICATE = EntityPredicates.NOT_SPECTATING.and(Entity::canBeCollidedWith);
    public final int color;

    public DyedBoatItem(int color, Properties properties)
    {
        super(properties);
        this.color = color;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity player, Hand hand)
    {
        ItemStack stack = player.getHeldItem(hand);
        RayTraceResult hit = rayTrace(world, player, RayTraceContext.FluidMode.ANY);
        if (hit.getType() == RayTraceResult.Type.MISS)
        {
            return ActionResult.resultPass(stack);
        }
        Vector3d look = player.getLook(1.0F);
        List<Entity> entities = world.getEntitiesInAABBexcluding(player, player.getBoundingBox().expand(look.scale(5.0D)).grow(1.0D), ENTITY_PREDICATE);
        if (!entities.isEmpty())
        {
            Vector3d eye = player.getEyePosition(1.0F);
            for (Entity entity : entities)
            {
                AxisAlignedBB box = entity.getBoundingBox().grow(entity.getCollisionBorderSize());
                if (box.contains(eye))
                {
                    return ActionResult.resultPass(stack);
                }
            }
        }
        if (hit.getType() != RayTraceResult.Type.BLOCK)
        {
            return ActionResult.resultPass(stack);
        }
        Vector3d at = hit.getHitVec();
        DyedBoat boat = new DyedBoat(world, at.x, at.y, at.z, color);
        boat.rotationYaw = player.rotationYaw;
        if (!world.hasNoCollisions(boat, boat.getBoundingBox().grow(-0.1D)))
        {
            return ActionResult.resultFail(stack);
        }
        if (!world.isRemote)
        {
            world.addEntity(boat);
            if (!player.abilities.isCreativeMode)
            {
                stack.shrink(1);
            }
        }
        player.addStat(Stats.ITEM_USED.get(this));
        return ActionResult.func_233538_a_(stack, world.isRemote());
    }
}
