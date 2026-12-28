package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.blocks.IDegradable;
import ganymedes01.etfuturum.core.utils.DyeUtils;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraftforge.common.util.Constants;

import java.util.Arrays;
import java.util.UUID;

/**
 * What modern versions keep in a sign: text on both sides, its color and glow, and wax.
 */
public class SignContents {

	public static final int FRONT = 0;
	public static final int BACK = 1;
	public static final int LINES = 4;
	public static final int MAX_LINE_LENGTH = 90;
	private static final String[] TAG_NAMES = {"front_text", "back_text"};
	private static final String WAXED_TAG = "is_waxed";
	private static final int BLACK = 15;
	private static final double MAX_DISTANCE = 8;

	private final TileEntity tile;
	private final Owner owner;
	private final String[] backText = new String[LINES];
	private final int[] colors = {BLACK, BLACK};
	private final boolean[] glowing = {false, false};
	private boolean waxed;
	/** The player who may change the text at the moment. */
	private UUID editor;

	public interface Owner {

		String[] getFrontText();

		/**
		 * @return The name of the block in sounds
		 */
		String getSoundName();

		/**
		 * @return If the text can be written again later
		 */
		boolean isEditable();

		/**
		 * @return If the game itself changes the text of this side when a player has written it
		 */
		boolean isTextSetByGame(int side);

		void openEditor(EntityPlayerMP player, int side);

		/**
		 * Called once nobody may change the text any longer.
		 */
		void onWaxed();

		void onContentsChanged();
	}

	/**
	 * @param tile The same object as the owner
	 */
	public SignContents(TileEntity tile, Owner owner) {
		this.tile = tile;
		this.owner = owner;
		Arrays.fill(backText, "");
	}

	public String[] getText(int side) {
		return side == FRONT ? owner.getFrontText() : backText;
	}

	/**
	 * @return The same number as for wool
	 */
	public int getColor(int side) {
		return colors[side];
	}

	/**
	 * @return If a glow ink sac was used on the text
	 */
	public boolean isGlowing(int side) {
		return glowing[side];
	}

	public boolean isWaxed() {
		return waxed;
	}

	/**
	 * Called on the server when a player clicks on the sign.
	 *
	 * @return If anything happened
	 */
	public boolean use(EntityPlayer player, int side) {
		if (waxed) {
			playSound(":block." + owner.getSoundName() + ".waxed_interact_fail");
			return true;
		}
		if (isOtherPlayerEditing(player)) {
			return true;
		}
		ItemStack stack = player.getHeldItem();
		if (stack == null || !apply(player, stack, side)) {
			if (!owner.isEditable()) {
				return false;
			}
			startEditing(player, side);
			return true;
		}
		if (!player.capabilities.isCreativeMode) {
			stack.stackSize--;
		}
		return true;
	}

	/**
	 * Uses wax, a dye or an ink sac on the sign.
	 *
	 * @return If it changed the sign
	 */
	private boolean apply(EntityPlayer player, ItemStack stack, int side) {
		if (IDegradable.isWaxableMaterial(stack)) {
			wax();
			return true;
		}
		if (!hasText(side)) {
			return false;
		}
		boolean glowInk = ModItems.GLOW_INK_SAC.isEnabled() && stack.getItem() == ModItems.GLOW_INK_SAC.get();
		if (glowInk ? !glowing[side] : glowing[side] && isInkSac(stack)) {
			glowing[side] = glowInk;
			if (glowInk) {
				OverworldAdvancement.MAKE_A_SIGN_GLOW.award(player);
			}
			playSound(glowInk ? ":item.glow_ink_sac.use" : ":item.ink_sac.use");
			owner.onContentsChanged();
			return true;
		}
		int color = glowInk ? -1 : DyeUtils.getWoolColor(stack);
		if (color < 0 || color == colors[side]) {
			return false;
		}
		colors[side] = color;
		playSound(":item.dye.use");
		owner.onContentsChanged();
		return true;
	}

	/**
	 * @return False if it had wax already
	 */
	public boolean wax() {
		if (waxed) {
			return false;
		}
		waxed = true;
		editor = null;
		playSound(":item.honeycomb.wax_on");
		owner.onWaxed();
		owner.onContentsChanged();
		return true;
	}

	/**
	 * Ink sacs are the black dye of 1.7.10 as well, they only dye the text once it doesn't glow.
	 */
	private static boolean isInkSac(ItemStack stack) {
		return stack.getItem() == Items.dye && stack.getItemDamage() == 0;
	}

	private void playSound(String sound) {
		tile.getWorldObj().playSoundEffect(tile.xCoord + 0.5D, tile.yCoord + 0.5D, tile.zCoord + 0.5D, Reference.MCAssetVer + sound, 1, 1);
	}

	private boolean hasText(int side) {
		for (String line : getText(side)) {
			if (line != null && !line.isEmpty()) {
				return true;
			}
		}
		return false;
	}

	private boolean isOtherPlayerEditing(EntityPlayer player) {
		if (editor == null || player.getUniqueID().equals(editor)) {
			return false;
		}
		EntityPlayer other = tile.getWorldObj().func_152378_a/*getPlayerByUUID*/(editor);
		return other != null && other.getDistanceSq(tile.xCoord + 0.5D, tile.yCoord + 0.5D, tile.zCoord + 0.5D) <= MAX_DISTANCE * MAX_DISTANCE;
	}

	public void startEditing(EntityPlayer player, int side) {
		if (player instanceof EntityPlayerMP && !waxed && !isOtherPlayerEditing(player)) {
			editor = player.getUniqueID();
			owner.openEditor((EntityPlayerMP) player, side);
		}
	}

	/**
	 * Called when a player has finished editing.
	 */
	public void setText(EntityPlayer player, int side, String[] lines) {
		if (waxed || !player.getUniqueID().equals(editor)) {
			return;
		}
		editor = null;
		if (owner.isTextSetByGame(side)) {
			return;
		}
		String[] text = getText(side);
		for (int i = 0; i < LINES; i++) {
			String line = ChatAllowedCharacters.filerAllowedCharacters(lines[i]);
			text[i] = line.length() > MAX_LINE_LENGTH ? line.substring(0, MAX_LINE_LENGTH) : line;
		}
		owner.onContentsChanged();
	}

	public void writeToNBT(NBTTagCompound nbt) {
		for (int side = FRONT; side <= BACK; side++) {
			NBTTagCompound tag = new NBTTagCompound();
			NBTTagList messages = new NBTTagList();
			for (String line : getText(side)) {
				messages.appendTag(new NBTTagString(line == null ? "" : line));
			}
			tag.setTag("messages", messages);
			tag.setByte("color", (byte) colors[side]);
			tag.setBoolean("has_glowing_text", glowing[side]);
			nbt.setTag(TAG_NAMES[side], tag);
		}
		nbt.setBoolean(WAXED_TAG, waxed);
	}

	/**
	 * @param frontText If the text on the front should be read as well
	 */
	public void readFromNBT(NBTTagCompound nbt, boolean frontText) {
		for (int side = FRONT; side <= BACK; side++) {
			NBTTagCompound tag = nbt.getCompoundTag(TAG_NAMES[side]);
			if (side == BACK || frontText) {
				NBTTagList messages = tag.getTagList("messages", Constants.NBT.TAG_STRING);
				for (int i = 0; i < LINES; i++) {
					getText(side)[i] = messages.getStringTagAt(i);
				}
			}
			colors[side] = tag.hasKey("color") ? tag.getByte("color") & 15 : BLACK;
			glowing[side] = tag.getBoolean("has_glowing_text");
		}
		waxed = nbt.getBoolean(WAXED_TAG);
	}

	public static boolean isIn(NBTTagCompound nbt) {
		return nbt.hasKey(WAXED_TAG);
	}
}
