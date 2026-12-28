package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.client.CompassNeedle;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/**
 * Points to the lodestone it was used on, until that block is gone.
 */
public class ItemLodestoneCompass extends BaseItem {

	private static final String POSITION = "LodestonePos";
	private static final String DIMENSION = "LodestoneDimension";

	private IIcon[] frames;

	public ItemLodestoneCompass() {
		super("lodestone_compass");
		setCreativeTab(null); //Useless without a lodestone
	}

	/**
	 * @return If the item is a compass, which now points to the lodestone
	 */
	public static boolean useOnLodestone(EntityPlayer player, World world, int x, int y, int z) {
		ItemStack stack = player.getHeldItem();
		if (stack == null || !ModItems.LODESTONE_COMPASS.isEnabled() || stack.getItem() != Items.compass && stack.getItem() != ModItems.LODESTONE_COMPASS.get()) {
			return false;
		}
		if (world.isRemote) {
			return true;
		}
		NBTTagCompound nbt = stack.hasTagCompound() ? (NBTTagCompound) stack.getTagCompound().copy() : new NBTTagCompound();
		nbt.setIntArray(POSITION, new int[]{x, y, z});
		nbt.setInteger(DIMENSION, world.provider.dimensionId);
		ItemStack compass = ModItems.LODESTONE_COMPASS.newItemStack();
		compass.setTagCompound(nbt);
		if (stack.stackSize == 1 && (!player.capabilities.isCreativeMode || stack.getItem() == compass.getItem())) {
			player.setCurrentItemOrArmor(0, compass);
		} else {
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
			if (!player.inventory.addItemStackToInventory(compass)) {
				player.dropPlayerItemWithRandomChoice(compass, false);
			}
		}
		player.inventoryContainer.detectAndSendChanges();
		OverworldAdvancement.USE_LODESTONE.award(player);
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.lodestone_compass.lock", 1, 1);
		return true;
	}

	/**
	 * @return The position of the lodestone in this dimension, or null
	 */
	public static ChunkCoordinates getTarget(ItemStack stack, World world) {
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt == null || nbt.getInteger(DIMENSION) != world.provider.dimensionId) {
			return null;
		}
		int[] position = nbt.getIntArray(POSITION);
		return position.length == 3 ? new ChunkCoordinates(position[0], position[1], position[2]) : null;
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
		if (world.isRemote) {
			return;
		}
		ChunkCoordinates target = getTarget(stack, world);
		if (target != null && world.blockExists(target.posX, target.posY, target.posZ) && world.getBlock(target.posX, target.posY, target.posZ) != ModBlocks.LODESTONE.get()) {
			stack.getTagCompound().removeTag(POSITION);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		frames = new IIcon[CompassNeedle.FRAMES];
		for (int i = 0; i < frames.length; i++) {
			frames[i] = reg.registerIcon(String.format("compass_%02d", i));
		}
		itemIcon = frames[CompassNeedle.FRAMES / 2];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconIndex(ItemStack stack) {
		World world = Minecraft.getMinecraft().theWorld;
		return world == null ? itemIcon : frames[CompassNeedle.getFrame(stack, getTarget(stack, world))];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(ItemStack stack, int pass) {
		return getIconIndex(stack);
	}

	@Override
	public boolean hasEffect(ItemStack stack, int pass) {
		return true;
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return EnumRarity.common;
	}
}
