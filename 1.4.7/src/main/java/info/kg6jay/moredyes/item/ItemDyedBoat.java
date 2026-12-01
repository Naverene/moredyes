package info.kg6jay.moredyes.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumMovingObjectType;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import info.kg6jay.moredyes.Colors;
import info.kg6jay.moredyes.MoreDyes;
import info.kg6jay.moredyes.Textures;
import info.kg6jay.moredyes.entity.EntityDyedBoat;

/** The dyed boat: one item for every color, its damage being the color. Placed like the vanilla boat. */
public class ItemDyedBoat extends Item {

    public ItemDyedBoat(int id) {
        super(id);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setMaxStackSize(1);
        this.setItemName("moredyes.boat");
        this.setCreativeTab(MoreDyes.tabTrees);
        this.setTextureFile(Textures.SHEET);
        this.setIconIndex(Textures.BOAT_ITEM);
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        return Colors.hex(Colors.clamp(stack.getItemDamage())) + " Boat";
    }

    /** Vanilla's ItemBoat, placing a dyed boat of the item's color. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch);
        float yaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw);
        Vec3 eye = world.getWorldVec3Pool().getVecFromPool(player.prevPosX + (player.posX - player.prevPosX),
            player.prevPosY + (player.posY - player.prevPosY) + 1.62D - player.yOffset,
            player.prevPosZ + (player.posZ - player.prevPosZ));
        float cosYaw = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
        float sinYaw = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
        float cosPitch = -MathHelper.cos(-pitch * 0.017453292F);
        float sinPitch = MathHelper.sin(-pitch * 0.017453292F);
        Vec3 reach = eye.addVector(sinYaw * cosPitch * 5.0D, sinPitch * 5.0D, cosYaw * cosPitch * 5.0D);
        MovingObjectPosition hit = world.rayTraceBlocks_do(eye, reach, true);
        if (hit == null) {
            return stack;
        }
        Vec3 look = player.getLook(1.0F);
        List entities = world.getEntitiesWithinAABBExcludingEntity(player,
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
        if (hit.typeOfHit != EnumMovingObjectType.TILE) {
            return stack;
        }
        int x = hit.blockX;
        int y = hit.blockY;
        int z = hit.blockZ;
        if (world.getBlockId(x, y, z) == Block.snow.blockID) {
            --y;
        }
        EntityDyedBoat boat = new EntityDyedBoat(world, x + 0.5F, y + 1.0F, z + 0.5F, stack.getItemDamage());
        if (!world.getCollidingBoundingBoxes(boat, boat.boundingBox.expand(-0.1D, -0.1D, -0.1D)).isEmpty()) {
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

    /** The grey boat texture is multiplied by the boat's color. */
    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return Colors.rgb(Colors.clamp(stack.getItemDamage()));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(int id, CreativeTabs tab, List list) {
        for (int i = 0; i < Colors.COUNT; i++) {
            list.add(new ItemStack(id, 1, i));
        }
    }
}
