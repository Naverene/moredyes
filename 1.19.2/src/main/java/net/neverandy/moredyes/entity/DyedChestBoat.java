package net.neverandy.moredyes.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neverandy.moredyes.reference.ColorStrings;

/** An oak chest boat in a MoreDyes color. It drops and picks as the dyed chest boat item of its color. */
public class DyedChestBoat extends ChestBoat
{
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(DyedChestBoat.class, EntityDataSerializers.INT);

    public DyedChestBoat(EntityType<? extends Boat> type, Level level)
    {
        super(type, level);
    }

    public DyedChestBoat(Level level, double x, double y, double z, int color)
    {
        this(DyedBoats.CHEST_BOAT.get(), level);
        setPos(x, y, z);
        xo = x;
        yo = y;
        zo = z;
        setColor(color);
    }

    @Override
    protected void defineSynchedData()
    {
        super.defineSynchedData();
        entityData.define(COLOR, 0);
    }

    /** The color as an index into ColorStrings.ALL. */
    public int getColor()
    {
        return DyedBoats.clamp(entityData.get(COLOR));
    }

    public void setColor(int color)
    {
        entityData.set(COLOR, DyedBoats.clamp(color));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag)
    {
        super.addAdditionalSaveData(tag);
        tag.putString("Color", ColorStrings.ALL[getColor()]);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag)
    {
        super.readAdditionalSaveData(tag);
        setColor(DyedBoats.colorOf(tag.getString("Color")));
    }

    @Override
    public Item getDropItem()
    {
        Item item = DyedBoats.chestBoats[getColor()];
        return item != null ? item : super.getDropItem();
    }
}
