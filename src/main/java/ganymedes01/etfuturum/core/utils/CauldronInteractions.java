package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockBanner;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * What items do to cauldrons. The metadata is the level of the water or of the powder snow, from 1 to 3; an empty cauldron is one with no water.
 */
public class CauldronInteractions {

	public static final int FULL = 3;
	private static final float SNOW_TEMPERATURE = 0.15F;
	private static final float SNOW_CHANCE = 0.1F;

	/**
	 * @return If the item was used, otherwise it does what it does on any other block
	 */
	public static boolean use(World world, int x, int y, int z, EntityPlayer player) {
		ItemStack stack = player.getCurrentEquippedItem();
		if (stack == null) {
			return false;
		}
		Item item = stack.getItem();
		if (item == Items.water_bucket) {
			return empty(world, x, y, z, player, Blocks.cauldron, FULL, "bucket.empty");
		} else if (item == Items.lava_bucket && ModBlocks.LAVA_CAULDRON.isEnabled()) {
			return isUnderWater(world, x, y, z) || empty(world, x, y, z, player, ModBlocks.LAVA_CAULDRON.get(), 0, "bucket.empty_lava");
		} else if (ModBlocks.POWDER_SNOW_CAULDRON.isEnabled() && item == ModItems.POWDER_SNOW_BUCKET.get()) {
			return isUnderWater(world, x, y, z) || empty(world, x, y, z, player, ModBlocks.POWDER_SNOW_CAULDRON.get(), FULL, "bucket.empty_powder_snow");
		}

		Block block = world.getBlock(x, y, z);
		int level = world.getBlockMetadata(x, y, z);
		if (item == Items.bucket) {
			if (block == ModBlocks.LAVA_CAULDRON.get()) {
				return fill(world, x, y, z, player, new ItemStack(Items.lava_bucket), 0, "bucket.fill_lava");
			} else if (level == FULL) {
				return block == Blocks.cauldron ? fill(world, x, y, z, player, new ItemStack(Items.water_bucket), 0, "bucket.fill")
						: fill(world, x, y, z, player, ModItems.POWDER_SNOW_BUCKET.newItemStack(), 0, "bucket.fill_powder_snow");
			}
			return false;
		} else if (block != Blocks.cauldron) {
			return false;
		} else if (item == Items.potionitem) {
			if (stack.getItemDamage() != 0 || stack.hasTagCompound() || level == FULL) {
				return false;
			}
			if (!world.isRemote) {
				exchange(player, stack, new ItemStack(Items.glass_bottle), true);
				setLevel(world, x, y, z, Blocks.cauldron, level + 1);
				playSound(world, x, y, z, "bottle.empty");
				VibrationManager.emit(world, VibrationEvent.FLUID_PLACE, x + 0.5D, y + 0.5D, z + 0.5D, null, null);
			}
			return true;
		} else if (level == 0) {
			return false;
		} else if (item == Items.glass_bottle) {
			return fill(world, x, y, z, player, new ItemStack(Items.potionitem), level - 1, "bottle.fill");
		}
		return wash(world, x, y, z, player, stack, level);
	}

	private static boolean wash(World world, int x, int y, int z, EntityPlayer player, ItemStack stack, int level) {
		Block block = Block.getBlockFromItem(stack.getItem());
		if (stack.getItem() instanceof ItemArmor && ((ItemArmor) stack.getItem()).getArmorMaterial() == ItemArmor.ArmorMaterial.CLOTH) {
			if (!((ItemArmor) stack.getItem()).hasColor(stack)) {
				return false;
			}
			if (!world.isRemote) {
				((ItemArmor) stack.getItem()).removeColor(stack);
			}
		} else if (ModBlocks.BANNER.isEnabled() && block == ModBlocks.BANNER.get()) {
			if (TileEntityBanner.getPatterns(stack) == 0) {
				return false;
			}
			if (!world.isRemote) {
				ItemStack washed = stack.copy();
				washed.stackSize = 1;
				removeLastPattern(washed);
				exchange(player, stack, washed, false);
			}
		} else if (ModBlocks.SHULKER_BOX.isEnabled() && block == ModBlocks.SHULKER_BOX.get()) {
			if (!stack.hasTagCompound() || !stack.getTagCompound().hasKey("Color")) {
				return false;
			}
			if (!world.isRemote) {
				ItemStack washed = stack.copy();
				washed.stackSize = 1;
				washed.getTagCompound().removeTag("Color");
				removeEmptyTag(washed);
				exchange(player, stack, washed, false);
			}
		} else {
			return false;
		}
		if (!world.isRemote) {
			setLevel(world, x, y, z, Blocks.cauldron, level - 1);
		}
		return true;
	}

	private static void removeLastPattern(ItemStack banner) {
		NBTTagCompound data = ItemBlockBanner.getSubTag(banner, "BlockEntityTag", true);
		NBTTagList patterns = data.getTagList("Patterns", 10);
		patterns.removeTag(patterns.tagCount() - 1);
		if (patterns.tagCount() == 0) {
			data.removeTag("Patterns");
			if (data.hasNoTags()) {
				banner.getTagCompound().removeTag("BlockEntityTag");
			}
		}
		removeEmptyTag(banner);
	}

	private static void removeEmptyTag(ItemStack stack) {
		if (stack.getTagCompound().hasNoTags()) {
			stack.setTagCompound(null);
		}
	}

	private static boolean empty(World world, int x, int y, int z, EntityPlayer player, Block content, int level, String sound) {
		if (!world.isRemote) {
			exchange(player, player.getCurrentEquippedItem(), new ItemStack(Items.bucket), true);
			setLevel(world, x, y, z, content, level);
			playSound(world, x, y, z, sound);
			VibrationManager.emit(world, VibrationEvent.FLUID_PLACE, x + 0.5D, y + 0.5D, z + 0.5D, null, null);
		}
		return true;
	}

	private static boolean fill(World world, int x, int y, int z, EntityPlayer player, ItemStack filled, int waterLeft, String sound) {
		if (!world.isRemote) {
			exchange(player, player.getCurrentEquippedItem(), filled, true);
			setLevel(world, x, y, z, Blocks.cauldron, waterLeft);
			playSound(world, x, y, z, sound);
			VibrationManager.emit(world, VibrationEvent.FLUID_PICKUP, x + 0.5D, y + 0.5D, z + 0.5D, null, null);
		}
		return true;
	}

	/**
	 * @param onceInCreative If players in creative mode keep the item, and only get the result when they have none
	 */
	private static void exchange(EntityPlayer player, ItemStack held, ItemStack result, boolean onceInCreative) {
		boolean creative = player.capabilities.isCreativeMode;
		if (creative && onceInCreative) {
			if (!player.inventory.hasItemStack(result)) {
				player.inventory.addItemStackToInventory(result);
			}
			return;
		}
		if (!creative && --held.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, result);
		} else if (!player.inventory.addItemStackToInventory(result)) {
			player.dropPlayerItemWithRandomChoice(result, false);
		}
	}

	private static void setLevel(World world, int x, int y, int z, Block content, int level) {
		world.setBlock(x, y, z, content, level, 3);
	}

	private static void playSound(World world, int x, int y, int z, String sound) {
		if (ConfigSounds.fluidInteract) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item." + sound, 1, 1);
		}
	}

	private static boolean isUnderWater(World world, int x, int y, int z) {
		return world.getBlock(x, y + 1, z).getMaterial() == Material.water;
	}

	/**
	 * Called now and then for the highest block of a column while it rains or snows.
	 */
	public static void fillWithSnow(World world, int x, int y, int z) {
		if (!ConfigFunctions.enableModernCauldrons || !ModBlocks.POWDER_SNOW_CAULDRON.isEnabled() || !isSnowingAt(world, x, y, z)) {
			return;
		}
		Block block = world.getBlock(x, y, z);
		int level = world.getBlockMetadata(x, y, z);
		if ((block == Blocks.cauldron && level == 0 || block == ModBlocks.POWDER_SNOW_CAULDRON.get() && level < FULL) && world.rand.nextFloat() < SNOW_CHANCE) {
			setLevel(world, x, y, z, ModBlocks.POWDER_SNOW_CAULDRON.get(), level + 1);
		}
	}

	public static void fillWithRain(World world, int x, int y, int z) {
		int level = world.getBlockMetadata(x, y, z);
		if (level < FULL && !isSnowingAt(world, x, y, z) && world.rand.nextInt(20) == 0) {
			setLevel(world, x, y, z, Blocks.cauldron, level + 1);
		}
	}

	private static boolean isSnowingAt(World world, int x, int y, int z) {
		BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
		return (biome.getEnableSnow() || biome.canSpawnLightningBolt()) && biome.getFloatTemperature(x, y, z) < SNOW_TEMPERATURE;
	}
}
