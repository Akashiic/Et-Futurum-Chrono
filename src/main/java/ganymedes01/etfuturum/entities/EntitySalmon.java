package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.item.ItemFishFood;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.Random;

public class EntitySalmon extends EntitySchoolingFish {

	private static final int VARIANT = 16;
	private static final String VARIANT_TAG = "type";

	public EntitySalmon(World world) {
		super(world);
		setSize(0.7F, 0.4F);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(VARIANT, (byte) Variant.MEDIUM.ordinal());
	}

	public Variant getVariant() {
		return Variant.VALUES[Math.min(dataWatcher.getWatchableObjectByte(VARIANT) & 255, Variant.VALUES.length - 1)];
	}

	public void setVariant(Variant variant) {
		dataWatcher.updateObject(VARIANT, (byte) variant.ordinal());
		resize(0.7F * variant.scale, 0.4F * variant.scale);
	}

	@Override
	public void func_145781_i/*onDataChanged*/(int id) {
		if (id == VARIANT && worldObj.isRemote) {
			resize(0.7F * getVariant().scale, 0.4F * getVariant().scale);
		}
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		setVariant(Variant.getRandom(rand));
		return super.onSpawnWithEgg(data);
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
		nbt.setString(VARIANT_TAG, getVariant().name);
	}

	@Override
	public void readFromBucket(NBTTagCompound nbt) {
		String name = nbt.getString(VARIANT_TAG);
		for (Variant variant : Variant.VALUES) {
			if (variant.name.equals(name)) {
				setVariant(variant);
			}
		}
	}

	@Override
	public int getMaxSpawnedInChunk() {
		return 5;
	}

	@Override
	protected ModItems getBucket() {
		return ModItems.SALMON_BUCKET;
	}

	@Override
	protected ItemFishFood.FishType getFishType() {
		return ItemFishFood.FishType.SALMON;
	}

	@Override
	protected String getSoundName() {
		return "salmon";
	}

	public enum Variant {
		SMALL("small", 0.5F, 30),
		MEDIUM("medium", 1, 50),
		LARGE("large", 1.5F, 15);

		private static final Variant[] VALUES = values();

		public final float scale;
		private final String name;
		private final int weight;

		Variant(String name, float scale, int weight) {
			this.name = name;
			this.scale = scale;
			this.weight = weight;
		}

		private static Variant getRandom(Random random) {
			int number = random.nextInt(SMALL.weight + MEDIUM.weight + LARGE.weight);
			if (number < SMALL.weight) {
				return SMALL;
			}
			return number < SMALL.weight + MEDIUM.weight ? MEDIUM : LARGE;
		}
	}
}
