package ganymedes01.etfuturum.lib;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.block.BlockColored;
import net.minecraft.block.material.MapColor;

public enum EnumColor {

	BLACK("Black", MapColor.blackColor),
	RED("Red", MapColor.redColor),
	GREEN("Green", MapColor.greenColor),
	BROWN("Brown", MapColor.brownColor),
	BLUE("Blue", MapColor.blueColor),
	PURPLE("Purple", MapColor.purpleColor),
	CYAN("Cyan", MapColor.cyanColor),
	LIGHT_GREY("LightGray", MapColor.silverColor),
	GREY("Gray", MapColor.grayColor),
	PINK("Pink", MapColor.pinkColor),
	LIME("Lime", MapColor.limeColor),
	YELLOW("Yellow", MapColor.yellowColor),
	LIGHT_BLUE("LightBlue", MapColor.lightBlueColor),
	MAGENTA("Magenta", MapColor.magentaColor),
	ORANGE("Orange", MapColor.adobeColor),
	WHITE("White", MapColor.snowColor);

	public static final EnumColor[] VALUES = values();

	final String dye;
	final String name;
	final MapColor mapColor;

	EnumColor(String name, MapColor mapColor) {
		dye = "dye" + name;
		this.name = name;
		this.mapColor = mapColor;
	}

	public String getOreName() {
		return dye;
	}

	public MapColor getMapColour() {
		return mapColor;
	}

	public int getDamage() {
		return BlockColored.func_150031_c(ordinal());
	}

	/**
	 * @return The color of banners and shields
	 */
	public int getColor() {
		return ConfigFunctions.enableModernDyeColors ? ModernDyeColors.getDyeColor(getDamage()) : mapColor.colorValue;
	}

	public static EnumColor fromDamage(int meta) {
		meta = BlockColored.func_150031_c(meta);
		return VALUES[Math.min(Math.max(0, meta), VALUES.length - 1)];
	}

}
