package info.kg6jay.moredyes.entity;

import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import info.kg6jay.moredyes.item.MDItem;
import info.kg6jay.moredyes.utility.ColorIndex;

/**
 * A dyed boat: the vanilla boat with a color (its number, see ColorIndex), saved as its hex. Broken, it drops the dyed
 * boat of its color, and it is drawn by RenderMDBoat.
 */
public class EntityMDBoat extends EntityBoat {

    /** The data watcher slot of the color; vanilla's boat uses 17 to 19. */
    private static final int COLOR = 25;

    public EntityMDBoat(World world) {
        super(world);
    }

    public EntityMDBoat(World world, double x, double y, double z, int color) {
        super(world, x, y, z);
        this.setColor(color);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(COLOR, 0);
    }

    public int getColor() {
        int color = this.dataWatcher.getWatchableObjectInt(COLOR);
        return color >= 0 && color < ColorIndex.count() ? color : 0;
    }

    public void setColor(int color) {
        this.dataWatcher.updateObject(COLOR, color >= 0 && color < ColorIndex.count() ? color : 0);
    }

    /** The vanilla boat item it would drop is the dyed boat of its color; the planks and sticks it breaks into stay. */
    @Override
    public EntityItem func_145778_a(Item item, int size, float offsetY) {
        if (item == Items.boat) {
            return this.entityDropItem(new ItemStack(MDItem.boat, size, this.getColor()), offsetY);
        }
        return super.func_145778_a(item, size, offsetY);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return new ItemStack(MDItem.boat, 1, this.getColor());
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setString("Color", ColorIndex.hex(this.getColor()));
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        String hex = compound.getString("Color");
        for (int i = 0; i < ColorIndex.count(); i++) {
            if (ColorIndex.hex(i)
                .equalsIgnoreCase(hex)) {
                this.setColor(i);
                return;
            }
        }
    }
}
