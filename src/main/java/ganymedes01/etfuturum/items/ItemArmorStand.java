package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Iterator;

public class ItemArmorStand extends BaseItem {

	private static final double WIDTH = 0.5D;
	private static final double HEIGHT = 1.975D;

	public ItemArmorStand() {
		super("armor_stand");
		setMaxStackSize(16);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (side == 0) {
			return false;
		}
		if (!world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			x += direction.offsetX;
			y += direction.offsetY;
			z += direction.offsetZ;
		}
		if (!player.canPlayerEdit(x, y, z, side, stack)) {
			return false;
		}
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x + 0.5D - WIDTH / 2, y, z + 0.5D - WIDTH / 2, x + 0.5D + WIDTH / 2, y + HEIGHT, z + 0.5D + WIDTH / 2);
		if (!world.func_147461_a/*getCollidingBlockBounds*/(box).isEmpty() || !world.getEntitiesWithinAABBExcludingEntity(null, box).isEmpty()) {
			return false;
		}
		if (!world.isRemote) {
			float yaw = MathHelper.floor_float((MathHelper.wrapAngleTo180_float(player.rotationYaw - 180) + 22.5F) / 45) * 45;
			place(world, x, y, z, yaw, stack);
		}
		stack.stackSize--;
		return true;
	}

	/**
	 * Puts a stand with the name and the data of the item in the middle of the block. Does not take the item.
	 */
	public static void place(World world, int x, int y, int z, float yaw, ItemStack stack) {
		EntityArmourStand stand = new EntityArmourStand(world, x + 0.5D, y, z + 0.5D);
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt != null && nbt.hasKey("EntityTag", Constants.NBT.TAG_COMPOUND)) {
			NBTTagCompound data = new NBTTagCompound();
			stand.writeToNBTOptional(data);
			merge(data, nbt.getCompoundTag("EntityTag"));
			stand.readFromNBT(data);
		}
		if (stack.hasDisplayName()) {
			stand.setCustomNameTag(stack.getDisplayName());
		}
		stand.setLocationAndAngles(x + 0.5D, y, z + 0.5D, yaw, 0);
		stand.rotationYawHead = stand.renderYawOffset = yaw;
		world.spawnEntityInWorld(stand);
		world.playSoundEffect(stand.posX, stand.posY, stand.posZ, Reference.MCAssetVer + ":entity.armor_stand.place", 0.75F, 0.8F);
	}

	private static void merge(NBTTagCompound nbt, NBTTagCompound other) {
		Iterator<String> iterator = other.func_150296_c().iterator(); // getKeySet

		while (iterator.hasNext()) {
			String s = iterator.next();
			NBTBase nbtbase = other.getTag(s);

			if (nbtbase.getId() == 10) {
				if (nbt.hasKey(s, 10)) {
					NBTTagCompound nbttagcompound1 = nbt.getCompoundTag(s);
					merge(nbttagcompound1, (NBTTagCompound) nbtbase);
				} else
					nbt.setTag(s, nbtbase.copy());
			} else
				nbt.setTag(s, nbtbase.copy());
		}
	}
}