package info.kg6jay.moredyes.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import info.kg6jay.moredyes.MoreDyes;
import info.kg6jay.moredyes.client.TintedTextures;
import info.kg6jay.moredyes.entity.EntityMDBoat;
import info.kg6jay.moredyes.reference.Reference;
import info.kg6jay.moredyes.utility.ColorIndex;

/** A dyed boat in every color; the damage is the color's number (see ColorIndex). Placed like the vanilla boat. */
public class MDItemDyedBoat extends Item {

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public MDItemDyedBoat() {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setMaxStackSize(1);
        this.setUnlocalizedName(Reference.MOD_ID + ".boat");
        this.setCreativeTab(MoreDyes.tabTrees);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName(stack) + "_" + stack.getItemDamage();
    }

    /** Vanilla's ItemBoat, placing a dyed boat of the item's color. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch);
        float yaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw);
        Vec3 eye = Vec3.createVectorHelper(
            player.prevPosX + (player.posX - player.prevPosX),
            player.prevPosY + (player.posY - player.prevPosY) + 1.62D - player.yOffset,
            player.prevPosZ + (player.posZ - player.prevPosZ));
        float cosYaw = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
        float sinYaw = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
        float cosPitch = -MathHelper.cos(-pitch * 0.017453292F);
        float sinPitch = MathHelper.sin(-pitch * 0.017453292F);
        Vec3 reach = eye.addVector(sinYaw * cosPitch * 5.0D, sinPitch * 5.0D, cosYaw * cosPitch * 5.0D);
        MovingObjectPosition hit = world.rayTraceBlocks(eye, reach, true);
        if (hit == null) {
            return stack;
        }
        Vec3 look = player.getLook(1.0F);
        List<?> entities = world.getEntitiesWithinAABBExcludingEntity(
            player,
            player.boundingBox.addCoord(look.xCoord * 5.0D, look.yCoord * 5.0D, look.zCoord * 5.0D)
                .expand(1.0D, 1.0D, 1.0D));
        for (Object object : entities) {
            Entity entity = (Entity) object;
            if (entity.canBeCollidedWith()) {
                float border = entity.getCollisionBorderSize();
                AxisAlignedBB box = entity.boundingBox.expand(border, border, border);
                if (box.isVecInside(eye)) {
                    return stack;
                }
            }
        }
        if (hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return stack;
        }
        int x = hit.blockX;
        int y = hit.blockY;
        int z = hit.blockZ;
        if (world.getBlock(x, y, z) == Blocks.snow_layer) {
            --y;
        }
        EntityMDBoat boat = new EntityMDBoat(world, x + 0.5F, y + 1.0F, z + 0.5F, stack.getItemDamage());
        boat.rotationYaw = (((MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3) - 1) * 90);
        if (!world.getCollidingBoundingBoxes(boat, boat.boundingBox.expand(-0.1D, -0.1D, -0.1D))
            .isEmpty()) {
            return stack;
        }
        if (!world.isRemote) {
            world.spawnEntityInWorld(boat);
        }
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        return stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < ColorIndex.count(); i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return ColorIndex.rgb(stack.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icon = TintedTextures.register(register, "boat");
    }
}
