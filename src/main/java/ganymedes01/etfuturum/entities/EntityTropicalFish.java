package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.item.ItemFishFood;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.Random;

/**
 * A fish with one of twelve patterns and two colours. A variant is saved as one number, in the same way as in newer versions.
 */
public class EntityTropicalFish extends EntitySchoolingFish {

	public static final String VARIANT_TAG = "Variant";

	private static final int VARIANT = 16;
	private static final float COMMON_CHANCE = 0.9F;
	private static final int COLORS = 16;

	private static final int WHITE = 0, ORANGE = 1, LIGHT_BLUE = 3, YELLOW = 4, LIME = 5, PINK = 6, GRAY = 7, CYAN = 9, PURPLE = 10, BLUE = 11, RED = 14;

	/** The variants that have a name, most fish are one of them. */
	private static final int[] COMMON_VARIANTS = {
			pack(Pattern.STRIPEY, ORANGE, GRAY),
			pack(Pattern.FLOPPER, GRAY, GRAY),
			pack(Pattern.FLOPPER, GRAY, BLUE),
			pack(Pattern.CLAYFISH, WHITE, GRAY),
			pack(Pattern.SUNSTREAK, BLUE, GRAY),
			pack(Pattern.KOB, ORANGE, WHITE),
			pack(Pattern.SPOTTY, PINK, LIGHT_BLUE),
			pack(Pattern.BLOCKFISH, PURPLE, YELLOW),
			pack(Pattern.CLAYFISH, WHITE, RED),
			pack(Pattern.SPOTTY, WHITE, YELLOW),
			pack(Pattern.GLITTER, WHITE, GRAY),
			pack(Pattern.CLAYFISH, WHITE, ORANGE),
			pack(Pattern.DASHER, CYAN, PINK),
			pack(Pattern.BRINELY, LIME, LIGHT_BLUE),
			pack(Pattern.BETTY, RED, WHITE),
			pack(Pattern.SNOOPER, GRAY, RED),
			pack(Pattern.BLOCKFISH, RED, WHITE),
			pack(Pattern.FLOPPER, WHITE, YELLOW),
			pack(Pattern.KOB, RED, WHITE),
			pack(Pattern.SUNSTREAK, GRAY, WHITE),
			pack(Pattern.DASHER, CYAN, YELLOW),
			pack(Pattern.FLOPPER, YELLOW, YELLOW)
	};

	public EntityTropicalFish(World world) {
		super(world);
		setSize(0.5F, 0.4F);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(VARIANT, 0);
	}

	/**
	 * @param baseColor    As in the metadata of wool
	 * @param patternColor As in the metadata of wool
	 */
	public static int pack(Pattern pattern, int baseColor, int patternColor) {
		return (pattern.large ? 1 : 0) | pattern.index << 8 | baseColor << 16 | patternColor << 24;
	}

	public static Pattern getPattern(int variant) {
		for (Pattern pattern : Pattern.VALUES) {
			if (pack(pattern, 0, 0) == (variant & 0xFFFF)) {
				return pattern;
			}
		}
		return Pattern.KOB;
	}

	/**
	 * @return As in the metadata of wool
	 */
	public static int getBaseColor(int variant) {
		return variant >> 16 & COLORS - 1;
	}

	/**
	 * @return As in the metadata of wool
	 */
	public static int getPatternColor(int variant) {
		return variant >> 24 & COLORS - 1;
	}

	/**
	 * @return The number in the name of this variant, or -1 if it doesn't have one
	 */
	public static int getCommonIndex(int variant) {
		for (int i = 0; i < COMMON_VARIANTS.length; i++) {
			if (COMMON_VARIANTS[i] == variant) {
				return i;
			}
		}
		return -1;
	}

	private static int getRandomVariant(Random random) {
		return pack(Pattern.VALUES[random.nextInt(Pattern.VALUES.length)], random.nextInt(COLORS), random.nextInt(COLORS));
	}

	public int getVariant() {
		return dataWatcher.getWatchableObjectInt(VARIANT);
	}

	public void setVariant(int variant) {
		dataWatcher.updateObject(VARIANT, variant);
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		if (data instanceof TropicalSchoolData school) {
			setVariant(school.variant);
			return super.onSpawnWithEgg(data);
		}
		super.onSpawnWithEgg(null);
		if (rand.nextFloat() >= COMMON_CHANCE) {
			setVariant(getRandomVariant(rand));
			return null;
		}
		int variant = COMMON_VARIANTS[rand.nextInt(COMMON_VARIANTS.length)];
		setVariant(variant);
		return new TropicalSchoolData(this, variant);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		writeToBucket(nbt);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		readFromBucket(nbt);
	}

	@Override
	public void writeToBucket(NBTTagCompound nbt) {
		nbt.setInteger(VARIANT_TAG, getVariant());
	}

	@Override
	public void readFromBucket(NBTTagCompound nbt) {
		if (nbt.hasKey(VARIANT_TAG)) {
			setVariant(nbt.getInteger(VARIANT_TAG));
		}
	}

	@Override
	protected ModItems getBucket() {
		return ModItems.TROPICAL_FISH_BUCKET;
	}

	@Override
	protected ItemFishFood.FishType getFishType() {
		return ItemFishFood.FishType.CLOWNFISH;
	}

	@Override
	protected String getSoundName() {
		return "tropical_fish";
	}

	private static class TropicalSchoolData extends SchoolData {

		private final int variant;

		private TropicalSchoolData(EntityTropicalFish leader, int variant) {
			super(leader);
			this.variant = variant;
		}
	}

	public enum Pattern {
		KOB(false, 0),
		SUNSTREAK(false, 1),
		SNOOPER(false, 2),
		DASHER(false, 3),
		BRINELY(false, 4),
		SPOTTY(false, 5),
		FLOPPER(true, 0),
		STRIPEY(true, 1),
		GLITTER(true, 2),
		BLOCKFISH(true, 3),
		BETTY(true, 4),
		CLAYFISH(true, 5);

		private static final Pattern[] VALUES = values();

		/** If the fish has the high body with a fin at the bottom. */
		public final boolean large;
		public final int index;

		Pattern(boolean large, int index) {
			this.large = large;
			this.index = index;
		}
	}
}
