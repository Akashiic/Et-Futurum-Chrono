package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.Locale;

/**
 * The kinds of horse armor that 1.7.10 does not have, see {@link ganymedes01.etfuturum.mixins.early.horsearmor.MixinEntityHorse}.
 */
public class ItemHorseArmor extends BaseItem {

	private static final int DEFAULT_COLOR = 0xA06540;
	/** Leaves room for the kinds that other mods may add after the three of Minecraft. */
	private static final int FIRST_INDEX = 64;

	private final Type type;
	@SideOnly(Side.CLIENT)
	private IIcon overlay;

	public ItemHorseArmor(Type type) {
		super(type.getName() + "_horse_armor");
		this.type = type;
		setMaxStackSize(1);
	}

	public Type getType() {
		return type;
	}

	public static boolean isDyeable(Item item) {
		return item instanceof ItemHorseArmor && ((ItemHorseArmor) item).type == Type.LEATHER;
	}

	/**
	 * @return What horses sync: the index of the armor in the lowest byte and its color in the others
	 */
	public static int getSyncedValue(ItemStack stack) {
		Type type = ((ItemHorseArmor) stack.getItem()).type;
		return type.getIndex() | (type == Type.LEATHER ? getColor(stack) << 8 : 0);
	}

	private static int getColor(ItemStack stack) {
		int color = ItemWolfArmor.getColor(stack);
		return color == ItemWolfArmor.NO_COLOR ? DEFAULT_COLOR : color;
	}

	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		return type == Type.LEATHER && ItemWolfArmor.washInCauldron(stack, world, x, y, z);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register) {
		super.registerIcons(register);
		if (type == Type.LEATHER) {
			overlay = register.registerIcon(getIconString() + "_overlay");
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean requiresMultipleRenderPasses() {
		return type == Type.LEATHER;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(ItemStack stack, int pass) {
		return pass == 1 && type == Type.LEATHER ? overlay : itemIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int pass) {
		return pass == 0 && type == Type.LEATHER ? getColor(stack) : 0xFFFFFF;
	}

	public enum Type {
		LEATHER(3, 0, "iron"),
		COPPER(4, 0, "iron"),
		NETHERITE(19, 0.1D, "diamond");

		public final int protection;
		public final double knockbackResistance;
		/** For the horse model of 1.7.10, which the newer textures do not fit. */
		public final String oldTexture;

		Type(int protection, double knockbackResistance, String oldTexture) {
			this.protection = protection;
			this.knockbackResistance = knockbackResistance;
			this.oldTexture = "textures/entity/horse/armor/horse_armor_" + oldTexture + ".png";
		}

		public String getName() {
			return name().toLowerCase(Locale.ROOT);
		}

		public int getIndex() {
			return FIRST_INDEX + ordinal();
		}

		/**
		 * @return null if it is the index of something else
		 */
		public static Type fromIndex(int index) {
			int ordinal = index - FIRST_INDEX;
			return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null;
		}
	}
}
