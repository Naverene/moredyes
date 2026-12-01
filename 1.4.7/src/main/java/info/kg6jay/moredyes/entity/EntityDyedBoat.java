package info.kg6jay.moredyes.entity;

import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import info.kg6jay.moredyes.Colors;
import info.kg6jay.moredyes.item.MDItems;

/**
 * A dyed boat: the vanilla boat with a color, saved as its hex. Broken, it drops the dyed boat of its color, and it is
 * drawn by RenderDyedBoat.
 */
public class EntityDyedBoat extends EntityBoat {

    /** The data watcher slot of the color; vanilla's boat uses 17 to 19. */
    private static final int COLOR = 25;

    public EntityDyedBoat(World world) {
        super(world);
    }

    public EntityDyedBoat(World world, double x, double y, double z, int color) {
        super(world, x, y, z);
        this.setColor(color);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(COLOR, Integer.valueOf(0));
    }

    public int getColor() {
        return Colors.clamp(this.dataWatcher.getWatchableObjectInt(COLOR));
    }

    public void setColor(int color) {
        this.dataWatcher.updateObject(COLOR, Integer.valueOf(Colors.clamp(color)));
    }

    /** The vanilla boat item it would drop is the dyed boat of its color; the planks and sticks it breaks into stay. */
    @Override
    public EntityItem dropItemWithOffset(int id, int size, float offsetY) {
        if (id == Item.boat.itemID) {
            return this.entityDropItem(new ItemStack(MDItems.boat, size, this.getColor()), offsetY);
        }
        return super.dropItemWithOffset(id, size, offsetY);
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setString("Color", Colors.hex(this.getColor()));
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        String hex = compound.getString("Color");
        for (int i = 0; i < Colors.COUNT; i++) {
            if (Colors.hex(i).equalsIgnoreCase(hex)) {
                this.setColor(i);
                return;
            }
        }
    }
}
