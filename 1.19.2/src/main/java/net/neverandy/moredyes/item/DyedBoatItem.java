package net.neverandy.moredyes.item;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neverandy.moredyes.entity.DyedBoat;
import net.neverandy.moredyes.entity.DyedChestBoat;

import java.util.List;
import java.util.function.Predicate;

/** A dyed boat or chest boat. It places the boat like vanilla's BoatItem, in its color. */
public class DyedBoatItem extends Item
{
    private static final Predicate<Entity> ENTITY_PREDICATE = EntitySelector.NO_SPECTATORS.and(Entity::isPickable);
    public final boolean chest;
    public final int color;

    public DyedBoatItem(boolean chest, int color, Properties properties)
    {
        super(properties);
        this.chest = chest;
        this.color = color;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() == HitResult.Type.MISS)
        {
            return InteractionResultHolder.pass(stack);
        }
        Vec3 view = player.getViewVector(1.0F);
        List<Entity> entities = level.getEntities(player, player.getBoundingBox().expandTowards(view.scale(5.0D)).inflate(1.0D), ENTITY_PREDICATE);
        if (!entities.isEmpty())
        {
            Vec3 eye = player.getEyePosition();
            for (Entity entity : entities)
            {
                AABB box = entity.getBoundingBox().inflate(entity.getPickRadius());
                if (box.contains(eye))
                {
                    return InteractionResultHolder.pass(stack);
                }
            }
        }
        if (hit.getType() != HitResult.Type.BLOCK)
        {
            return InteractionResultHolder.pass(stack);
        }
        Vec3 at = hit.getLocation();
        Boat boat = chest ? new DyedChestBoat(level, at.x, at.y, at.z, color) : new DyedBoat(level, at.x, at.y, at.z, color);
        boat.setYRot(player.getYRot());
        if (!level.noCollision(boat, boat.getBoundingBox()))
        {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide)
        {
            level.addFreshEntity(boat);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, at);
            if (!player.getAbilities().instabuild)
            {
                stack.shrink(1);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
