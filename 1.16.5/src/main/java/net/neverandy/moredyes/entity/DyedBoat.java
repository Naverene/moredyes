package net.neverandy.moredyes.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;
import net.neverandy.moredyes.reference.ColorStrings;

/** An oak boat in a MoreDyes color. It drops and picks as the dyed boat item of its color. */
public class DyedBoat extends BoatEntity
{
    private static final DataParameter<Integer> COLOR = EntityDataManager.createKey(DyedBoat.class, DataSerializers.VARINT);

    public DyedBoat(EntityType<? extends BoatEntity> type, World world)
    {
        super(type, world);
    }

    public DyedBoat(World world, double x, double y, double z, int color)
    {
        this(DyedBoats.BOAT.get(), world);
        setPosition(x, y, z);
        prevPosX = x;
        prevPosY = y;
        prevPosZ = z;
        setColor(color);
    }

    @Override
    protected void registerData()
    {
        super.registerData();
        dataManager.register(COLOR, 0);
    }

    /** The color as an index into ColorStrings.ALL. */
    public int getColor()
    {
        return DyedBoats.clamp(dataManager.get(COLOR));
    }

    public void setColor(int color)
    {
        dataManager.set(COLOR, DyedBoats.clamp(color));
    }

    @Override
    protected void writeAdditional(CompoundNBT tag)
    {
        super.writeAdditional(tag);
        tag.putString("Color", ColorStrings.ALL[getColor()]);
    }

    @Override
    protected void readAdditional(CompoundNBT tag)
    {
        super.readAdditional(tag);
        setColor(DyedBoats.colorOf(tag.getString("Color")));
    }

    @Override
    public Item getItemBoat()
    {
        Item item = DyedBoats.boats[getColor()];
        return item != null ? item : super.getItemBoat();
    }

    /** Vanilla's spawn packet only knows vanilla entities, so Forge's spawns the dyed boat on the client. */
    @Override
    public IPacket<?> createSpawnPacket()
    {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
