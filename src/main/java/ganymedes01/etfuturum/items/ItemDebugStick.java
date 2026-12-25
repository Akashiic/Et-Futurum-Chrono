package ganymedes01.etfuturum.items;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

/**
 * Changes the metadata of blocks. Here blocks have no named properties, so there is nothing to select.
 */
public class ItemDebugStick extends BaseItem {

	private static final int PERMISSION_LEVEL = 2;
	private static final int UPDATE_CLIENTS = 2;

	public ItemDebugStick() {
		setUnlocalizedNameWithPrefix("debug_stick");
		setTextureName("stick");
		setMaxStackSize(1);
		setFull3D();
	}

	private static boolean canUse(EntityPlayer player) {
		return player.capabilities.isCreativeMode && player.canCommandSenderUseCommand(PERMISSION_LEVEL, "");
	}

	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return false;
		}
		if (canUse(player)) {
			Block block = world.getBlock(x, y, z);
			int meta = world.getBlockMetadata(x, y, z) + (player.isSneaking() ? -1 : 1) & 15;
			world.setBlockMetadataWithNotify(x, y, z, meta, UPDATE_CLIENTS);
			player.addChatMessage(new ChatComponentTranslation("item.etfuturum.debug_stick.update", new ChatComponentTranslation(block.getUnlocalizedName() + ".name"), meta));
		}
		return true;
	}

	/**
	 * It never breaks blocks.
	 */
	@Override
	public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
		return true;
	}

	@Override
	public boolean hasEffect(ItemStack stack, int pass) {
		return true;
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return EnumRarity.epic;
	}
}
