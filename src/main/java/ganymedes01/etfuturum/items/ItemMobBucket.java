package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourMobBucket;
import ganymedes01.etfuturum.entities.EntityFish;
import ganymedes01.etfuturum.entities.IBucketable;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.FillBucketEvent;

import java.util.function.Function;

/**
 * A bucket with a mob in it, which has to be {@link IBucketable}. Most of them also have water.
 */
public class ItemMobBucket extends ItemBucket {

	private final Function<World, ? extends EntityLiving> mob;
	private final String soundSuffix;
	private final boolean water;

	/**
	 * @param soundSuffix The end of the names of the sounds for filling and emptying the bucket
	 */
	public ItemMobBucket(boolean enabled, String name, String soundSuffix, Function<World, ? extends EntityLiving> mob) {
		this(enabled, name, soundSuffix, true, mob);
	}

	/**
	 * @param water If the bucket also has water, else an empty one catches the mob
	 */
	public ItemMobBucket(boolean enabled, String name, String soundSuffix, boolean water, Function<World, ? extends EntityLiving> mob) {
		super(water ? Blocks.flowing_water : Blocks.air);
		this.water = water;
		this.mob = mob;
		this.soundSuffix = soundSuffix;
		setUnlocalizedName(Reference.MOD_ID + "." + name);
		setTextureName(name);
		setContainerItem(Items.bucket);
		setCreativeTab(EtFuturum.creativeTabItems);
		if (enabled) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourMobBucket());
		}
	}

	/**
	 * Call it when a player interacts with the mob.
	 *
	 * @return If the player holds the right bucket, so the mob is in it now
	 */
	public static <T extends EntityLiving & IBucketable> boolean catchMob(EntityPlayer player, T mob, ModItems bucket) {
		ItemStack held = player.getHeldItem();
		if (held == null || !bucket.isEnabled() || !mob.isEntityAlive()) {
			return false;
		}
		Item empty = ((ItemMobBucket) bucket.get()).water ? Items.water_bucket : Items.bucket;
		if (held.getItem() != empty) {
			return false;
		}
		if (!mob.worldObj.isRemote) {
			ItemStack stack = bucket.newItemStack();
			NBTTagCompound nbt = new NBTTagCompound();
			nbt.setFloat("Health", mob.getHealth());
			mob.writeToBucket(nbt);
			stack.setTagCompound(nbt);
			if (mob.hasCustomNameTag()) {
				stack.setStackDisplayName(mob.getCustomNameTag());
			}
			if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
				player.inventory.setInventorySlotContents(player.inventory.currentItem, stack);
			} else if (!player.inventory.addItemStackToInventory(stack)) {
				player.dropPlayerItemWithRandomChoice(stack, false);
			}
			mob.playSound(Reference.MCAssetVer + ":item.bucket.fill_" + ((ItemMobBucket) bucket.get()).soundSuffix, 1, 1);
			mob.setDead();
			if (bucket == ModItems.TADPOLE_BUCKET) {
				OverworldAdvancement.TADPOLE_IN_A_BUCKET.award(player);
			} else if (bucket == ModItems.AXOLOTL_BUCKET) {
				OverworldAdvancement.AXOLOTL_IN_A_BUCKET.award(player);
			} else if (mob instanceof EntityFish) {
				OverworldAdvancement.TACTICAL_FISHING.award(player);
			}
		}
		return true;
	}

	/**
	 * @return If there was space
	 */
	public boolean empty(World world, int x, int y, int z, ItemStack stack) {
		if (y < CompatBelowCore.getMinY(world) || y >= world.getHeight() || !(water ? tryPlaceContainedLiquid(world, x, y, z) : !world.getBlock(x, y, z).getMaterial().isSolid())) {
			return false;
		}
		if (!world.isRemote) {
			release(world, x + 0.5D, y, z + 0.5D, stack);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.bucket.empty_" + soundSuffix, 1, 1);
		}
		return true;
	}

	private void release(World world, double x, double y, double z, ItemStack stack) {
		EntityLiving entity = mob.apply(world);
		entity.setLocationAndAngles(x, y, z, world.rand.nextFloat() * 360, 0);
		entity.rotationYawHead = entity.renderYawOffset = entity.rotationYaw;
		entity.onSpawnWithEgg(null);
		entity.func_110163_bv/*enablePersistence*/();
		NBTTagCompound nbt = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
		((IBucketable) entity).readFromBucket(nbt);
		if (nbt.hasKey("Health")) {
			entity.setHealth(nbt.getFloat("Health"));
		}
		if (stack.hasDisplayName()) {
			entity.setCustomNameTag(stack.getDisplayName());
		}
		world.spawnEntityInWorld(entity);
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, false);
		if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK || !world.canMineBlock(player, hit.blockX, hit.blockY, hit.blockZ)) {
			return stack;
		}
		//For mods that protect areas. Its result is what another bucket would have, and the mob would be lost.
		if (MinecraftForge.EVENT_BUS.post(new FillBucketEvent(player, stack, world, hit))) {
			return stack;
		}
		if (water && !player.isSneaking() && CompatWater.canPourInto(world, hit.blockX, hit.blockY, hit.blockZ)
				&& player.canPlayerEdit(hit.blockX, hit.blockY, hit.blockZ, hit.sideHit, stack) && empty(world, hit.blockX, hit.blockY, hit.blockZ, stack)) {
			return player.capabilities.isCreativeMode ? stack : new ItemStack(Items.bucket);
		}
		ForgeDirection side = ForgeDirection.getOrientation(hit.sideHit);
		int x = hit.blockX + side.offsetX;
		int y = hit.blockY + side.offsetY;
		int z = hit.blockZ + side.offsetZ;
		if (!player.canPlayerEdit(x, y, z, hit.sideHit, stack) || !empty(world, x, y, z, stack)) {
			return stack;
		}
		return player.capabilities.isCreativeMode ? stack : new ItemStack(Items.bucket);
	}
}
