package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Locale;

/**
 * Something that only shows a block, an item or a text. It has no size, doesn't move and can't be hit. All of it comes from NBT, with the names of 26.4.1:
 * <pre>
 * transformation: {translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],scale:[1f,1f,1f],right_rotation:[0f,0f,0f,1f]}, the parts can be left out
 *                 a rotation can also be {axis:[0f,1f,0f],angle:1.57f}, or the transformation a list of the 16 numbers of a matrix, row by row
 * billboard: "fixed", "vertical", "horizontal" or "center"
 * brightness: {block:15,sky:15}
 * view_range, shadow_radius, shadow_strength, width, height
 * Glowing: 1b, glow_color_override: 16711680
 * start_interpolation, interpolation_duration, teleport_duration (in ticks)
 * </pre>
 * This version drops numbers from a list if they are not of the same type as the first one, so either all of them have an "f" or none has.
 */
public abstract class EntityDisplay extends Entity {

	public enum Billboard {
		FIXED, VERTICAL, HORIZONTAL, CENTER;

		private static final Billboard[] VALUES = values();
	}

	private static final int WATCHER_TRANSLATION = 16;
	private static final int WATCHER_SCALE = 17;
	private static final int WATCHER_LEFT_ROTATION = 18;
	private static final int WATCHER_RIGHT_ROTATION = 19;
	private static final int WATCHER_ROTATIONS_BRIGHTNESS = 20;
	private static final int WATCHER_BOX_RANGE = 21;
	private static final int WATCHER_SHADOW_GLOW = 22;
	private static final int WATCHER_TIMES = 23;
	private static final int WATCHER_BILLBOARD = 24;
	/** Two for the subclasses. */
	protected static final int WATCHER_CONTENT = 25;
	protected static final int WATCHER_CONTENT_OPTIONS = 26;
	private static final int WATCHER_POSITION = 27;
	private static final int WATCHER_POSITION_2 = 28;
	private static final int WATCHER_ROTATION = 29;
	private static final int WATCHER_END = 32;

	private static final int NO_BRIGHTNESS = -1;
	/** White. */
	private static final int NO_GLOW_COLOR = -1;
	private static final int FLAG_GLOWING = 4;
	private static final int MAX_LIGHT = 15;
	private static final int MAX_TELEPORT_DURATION = 59;
	private static final int BLOCKS_PER_RANGE = 64;
	private static final float MAX_SIZE = 100000;
	private static final float MAX_SHADOW = 64;

	private DisplayTransformation transformation = DisplayTransformation.IDENTITY;
	private Billboard billboard = Billboard.FIXED;
	private int brightness = NO_BRIGHTNESS;
	private float viewRange = 1;
	private float shadowRadius;
	private float shadowStrength = 1;
	private float displayWidth;
	private float displayHeight;
	private int glowColor = NO_GLOW_COLOR;
	private boolean glowing;
	private int interpolationDelay;
	private int interpolationDuration;
	private int teleportDuration;

	private DisplayTransformation previousTransformation = DisplayTransformation.IDENTITY;
	private float previousShadowRadius;
	private float previousShadowStrength = 1;
	private float interpolationStart;
	private boolean hasNewData;
	private boolean hasNewTimes;
	private boolean hasNewPlace;
	private boolean hasData;
	private double targetX;
	private double targetY;
	private double targetZ;
	private float targetYaw;
	private float targetPitch;
	private int teleportTicks;
	private boolean broken;

	protected EntityDisplay(World world) {
		super(world);
		setSize(0, 0);
		noClip = true;
		isImmuneToFire = true;
	}

	@Override
	protected void entityInit() {
		for (int id = WATCHER_TRANSLATION; id <= WATCHER_TIMES; id++) {
			dataWatcher.addObject(id, new ChunkCoordinates());
		}
		dataWatcher.addObject(WATCHER_BILLBOARD, (byte) 0);
		for (int id = WATCHER_POSITION; id <= WATCHER_ROTATION; id++) {
			dataWatcher.addObject(id, new ChunkCoordinates());
		}
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		NbtValues.readPlace(this, nbt);
		motionX = motionY = motionZ = 0;
		transformation = DisplayTransformation.read(nbt.getTag("transformation"));
		interpolationDuration = NbtValues.getInt(nbt, "interpolation_duration", 0);
		interpolationDelay = NbtValues.getInt(nbt, "start_interpolation", 0);
		teleportDuration = MathHelper.clamp_int(NbtValues.getInt(nbt, "teleport_duration", 0), 0, MAX_TELEPORT_DURATION);
		billboard = readEnum(nbt, "billboard", Billboard.VALUES, Billboard.FIXED);
		viewRange = NbtValues.getFloat(nbt, "view_range", 1, 0, MAX_SIZE);
		shadowRadius = NbtValues.getFloat(nbt, "shadow_radius", 0, 0, MAX_SHADOW);
		shadowStrength = NbtValues.getFloat(nbt, "shadow_strength", 1, 0, MAX_SHADOW);
		displayWidth = NbtValues.getFloat(nbt, "width", 0, 0, MAX_SIZE);
		displayHeight = NbtValues.getFloat(nbt, "height", 0, 0, MAX_SIZE);
		glowColor = NbtValues.getInt(nbt, "glow_color_override", NO_GLOW_COLOR);
		glowing = NbtValues.getBoolean(nbt, "Glowing");
		brightness = readBrightness(NbtValues.getCompound(nbt, "brightness"));
		sync();
	}

	private static int readBrightness(NBTTagCompound nbt) {
		int block = NbtValues.getInt(nbt, "block", -1);
		int sky = NbtValues.getInt(nbt, "sky", -1);
		return block < 0 || block > MAX_LIGHT || sky < 0 || sky > MAX_LIGHT ? NO_BRIGHTNESS : sky << 20 | block << 4;
	}

	protected static <T extends Enum<T>> T readEnum(NBTTagCompound nbt, String key, T[] values, T fallback) {
		String name = nbt.getString(key);
		for (T value : values) {
			if (getName(value).equals(name)) {
				return value;
			}
		}
		return fallback;
	}

	protected static String getName(Enum<?> value) {
		return value.name().toLowerCase(Locale.ENGLISH);
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		nbt.setTag("transformation", transformation.write());
		nbt.setInteger("interpolation_duration", interpolationDuration);
		nbt.setInteger("teleport_duration", teleportDuration);
		nbt.setString("billboard", getName(billboard));
		nbt.setFloat("view_range", viewRange);
		nbt.setFloat("shadow_radius", shadowRadius);
		nbt.setFloat("shadow_strength", shadowStrength);
		nbt.setFloat("width", displayWidth);
		nbt.setFloat("height", displayHeight);
		nbt.setInteger("glow_color_override", glowColor);
		nbt.setBoolean("Glowing", glowing);
		if (brightness != NO_BRIGHTNESS) {
			NBTTagCompound light = new NBTTagCompound();
			light.setInteger("block", brightness >> 4 & MAX_LIGHT);
			light.setInteger("sky", brightness >> 20 & MAX_LIGHT);
			nbt.setTag("brightness", light);
		}
	}

	private void sync() {
		float[] left = transformation.leftRotation;
		float[] right = transformation.rightRotation;
		syncFloats(WATCHER_TRANSLATION, transformation.translation[0], transformation.translation[1], transformation.translation[2]);
		syncFloats(WATCHER_SCALE, transformation.scale[0], transformation.scale[1], transformation.scale[2]);
		syncFloats(WATCHER_LEFT_ROTATION, left[0], left[1], left[2]);
		syncFloats(WATCHER_RIGHT_ROTATION, right[0], right[1], right[2]);
		syncInts(WATCHER_ROTATIONS_BRIGHTNESS, Float.floatToRawIntBits(left[3]), Float.floatToRawIntBits(right[3]), brightness);
		syncFloats(WATCHER_BOX_RANGE, displayWidth, displayHeight, viewRange);
		syncInts(WATCHER_SHADOW_GLOW, Float.floatToRawIntBits(shadowRadius), Float.floatToRawIntBits(shadowStrength), glowColor);
		syncInts(WATCHER_TIMES, interpolationDelay, interpolationDuration, teleportDuration);
		//The same times again start the next interpolation
		dataWatcher.setObjectWatched(WATCHER_TIMES);
		dataWatcher.updateObject(WATCHER_BILLBOARD, (byte) (billboard.ordinal() | (glowing ? FLAG_GLOWING : 0)));
		syncPlace();
	}

	protected final void syncInts(int id, int a, int b, int c) {
		dataWatcher.updateObject(id, new ChunkCoordinates(a, b, c));
	}

	private void syncFloats(int id, float a, float b, float c) {
		syncInts(id, Float.floatToRawIntBits(a), Float.floatToRawIntBits(b), Float.floatToRawIntBits(c));
	}

	/**
	 * The packets of the game only have 1/32 of a block, which can be seen between displays that belong together.
	 */
	private void syncPlace() {
		if (ridingEntity != null || !NbtValues.isFinite(posX) || !NbtValues.isFinite(posY) || !NbtValues.isFinite(posZ)) {
			return;
		}
		long x = Double.doubleToRawLongBits(posX);
		long y = Double.doubleToRawLongBits(posY);
		long z = Double.doubleToRawLongBits(posZ);
		syncInts(WATCHER_POSITION, (int) (x >> 32), (int) x, (int) (y >> 32));
		syncInts(WATCHER_POSITION_2, (int) y, (int) (z >> 32), (int) z);
		if (NbtValues.isFinite(rotationYaw) && NbtValues.isFinite(rotationPitch)) {
			syncFloats(WATCHER_ROTATION, rotationYaw, rotationPitch, 0);
		}
	}

	@Override
	public void setPosition(double x, double y, double z) {
		super.setPosition(x, y, z);
		//The first time is before the data watcher exists
		if (dataWatcher != null && worldObj != null) {
			if (worldObj.isRemote) {
				boundingBox.setBounds(x - displayWidth / 2, y, z - displayWidth / 2, x + displayWidth / 2, y + displayHeight, z + displayWidth / 2);
			} else {
				syncPlace();
			}
		}
	}

	@Override
	public void func_145781_i(int id) {
		if (id < WATCHER_TRANSLATION || worldObj == null || !worldObj.isRemote) {
			return;
		}
		if (id >= WATCHER_POSITION) {
			hasNewPlace = true;
		} else {
			hasNewData = true;
			hasNewTimes |= id == WATCHER_TIMES;
		}
	}

	/**
	 * Takes over what the server sent. Clients call it before they use anything of it.
	 */
	public final void receiveData() {
		if (!hasNewData && !hasNewPlace) {
			return;
		}
		Object[] values = new Object[WATCHER_END];
		for (Object watched : dataWatcher.getAllWatched()) {
			DataWatcher.WatchableObject value = (DataWatcher.WatchableObject) watched;
			values[value.getDataValueId()] = value.getObject();
		}
		if (hasNewData) {
			receiveData(values);
		}
		if (hasNewPlace) {
			receivePlace(values);
		}
		setPosition(posX, posY, posZ);
		hasNewData = false;
		hasNewTimes = false;
		hasNewPlace = false;
		hasData = true;
	}

	private void receiveData(Object[] values) {
		float progress = getProgress(0);
		previousTransformation = previousTransformation.interpolate(transformation, progress);
		previousShadowRadius = getShadowRadius(progress);
		previousShadowStrength = getShadowStrength(progress);
		keepContent(progress);

		ChunkCoordinates left = (ChunkCoordinates) values[WATCHER_LEFT_ROTATION];
		ChunkCoordinates right = (ChunkCoordinates) values[WATCHER_RIGHT_ROTATION];
		ChunkCoordinates others = (ChunkCoordinates) values[WATCHER_ROTATIONS_BRIGHTNESS];
		transformation = new DisplayTransformation(getFloats(values[WATCHER_TRANSLATION]),
				new float[]{Float.intBitsToFloat(left.posX), Float.intBitsToFloat(left.posY), Float.intBitsToFloat(left.posZ), Float.intBitsToFloat(others.posX)}, getFloats(values[WATCHER_SCALE]),
				new float[]{Float.intBitsToFloat(right.posX), Float.intBitsToFloat(right.posY), Float.intBitsToFloat(right.posZ), Float.intBitsToFloat(others.posY)});
		brightness = others.posZ;
		float[] box = getFloats(values[WATCHER_BOX_RANGE]);
		displayWidth = box[0];
		displayHeight = box[1];
		viewRange = box[2];
		ignoreFrustumCheck = displayWidth == 0 || displayHeight == 0;
		ChunkCoordinates shadow = (ChunkCoordinates) values[WATCHER_SHADOW_GLOW];
		shadowRadius = Float.intBitsToFloat(shadow.posX);
		shadowStrength = Float.intBitsToFloat(shadow.posY);
		glowColor = shadow.posZ;
		ChunkCoordinates times = (ChunkCoordinates) values[WATCHER_TIMES];
		interpolationDuration = times.posY;
		teleportDuration = times.posZ;
		if (hasNewTimes) {
			interpolationStart = (float) ticksExisted + times.posX;
		}
		byte options = (Byte) values[WATCHER_BILLBOARD];
		billboard = Billboard.VALUES[options & Billboard.VALUES.length - 1];
		glowing = (options & FLAG_GLOWING) != 0;
		broken = false;
		receiveContent(values[WATCHER_CONTENT], values[WATCHER_CONTENT_OPTIONS]);
		if (!hasData) {
			previousTransformation = transformation;
			previousShadowRadius = shadowRadius;
			previousShadowStrength = shadowStrength;
			keepContent(1);
		}
	}

	private void receivePlace(Object[] values) {
		ChunkCoordinates first = (ChunkCoordinates) values[WATCHER_POSITION];
		ChunkCoordinates second = (ChunkCoordinates) values[WATCHER_POSITION_2];
		float[] rotation = getFloats(values[WATCHER_ROTATION]);
		targetX = toDouble(first.posX, first.posY);
		targetY = toDouble(first.posZ, second.posX);
		targetZ = toDouble(second.posY, second.posZ);
		targetYaw = rotation[0];
		targetPitch = rotation[1];
		teleportTicks = hasData ? teleportDuration : 0;
		if (teleportTicks == 0 && ridingEntity == null) {
			rotationYaw = prevRotationYaw = targetYaw;
			rotationPitch = prevRotationPitch = targetPitch;
			setPosition(targetX, targetY, targetZ);
			lastTickPosX = prevPosX = posX;
			lastTickPosY = prevPosY = posY;
			lastTickPosZ = prevPosZ = posZ;
		}
	}

	private static double toDouble(int high, int low) {
		return Double.longBitsToDouble((long) high << 32 | low & 0xFFFFFFFFL);
	}

	private static float[] getFloats(Object value) {
		ChunkCoordinates ints = (ChunkCoordinates) value;
		return new float[]{Float.intBitsToFloat(ints.posX), Float.intBitsToFloat(ints.posY), Float.intBitsToFloat(ints.posZ)};
	}

	/**
	 * Remembers how the content looks now, as the start of the next interpolation.
	 */
	protected void keepContent(float progress) {
	}

	protected abstract void receiveContent(Object content, Object options);

	/**
	 * @return From 0 to 1, how far the last change is
	 */
	public float getProgress(float partialTicks) {
		if (interpolationDuration <= 0) {
			return 1;
		}
		return MathHelper.clamp_float((ticksExisted + partialTicks - interpolationStart) / interpolationDuration, 0, 1);
	}

	public DisplayTransformation getTransformation(float progress) {
		return previousTransformation.interpolate(transformation, progress);
	}

	public float getShadowRadius(float progress) {
		return previousShadowRadius + (shadowRadius - previousShadowRadius) * progress;
	}

	public float getShadowStrength(float progress) {
		return previousShadowStrength + (shadowStrength - previousShadowStrength) * progress;
	}

	public Billboard getBillboard() {
		return billboard;
	}

	/**
	 * Clients only draw the outline if the glowing effect is enabled.
	 */
	public boolean isGlowing() {
		return glowing;
	}

	public int getGlowColor() {
		return glowColor & 0xFFFFFF;
	}

	/**
	 * Clients don't draw what caused an error again until it changes.
	 */
	public boolean isBroken() {
		return broken;
	}

	public void setBroken() {
		broken = true;
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		prevRotationYaw = rotationYaw;
		prevRotationPitch = rotationPitch;
		motionX = motionY = motionZ = 0;
		if (!worldObj.isRemote) {
			syncPlace();
			return;
		}
		receiveData();
		if (teleportTicks > 0) {
			rotationYaw += MathHelper.wrapAngleTo180_float(targetYaw - rotationYaw) / teleportTicks;
			rotationPitch += MathHelper.wrapAngleTo180_float(targetPitch - rotationPitch) / teleportTicks;
			if (ridingEntity == null) {
				setPosition(posX + (targetX - posX) / teleportTicks, posY + (targetY - posY) / teleportTicks, posZ + (targetZ - posZ) / teleportTicks);
			}
			teleportTicks--;
		}
	}

	/**
	 * Vehicles don't turn it.
	 */
	@Override
	public void updateRidden() {
		if (ridingEntity.isDead) {
			ridingEntity = null;
			return;
		}
		onUpdate();
		if (ridingEntity != null) {
			ridingEntity.updateRiderPosition();
		}
	}

	@Override
	public void moveEntity(double x, double y, double z) {
	}

	@Override
	public void addVelocity(double x, double y, double z) {
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void setVelocity(double x, double y, double z) {
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int steps) {
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean doesEntityNotTriggerPressurePlate() {
		return true;
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public float getShadowSize() {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean isInRangeToRenderDist(double distance) {
		double range = (double) viewRange * BLOCKS_PER_RANGE;
		return distance < range * range;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBrightnessForRender(float partialTicks) {
		if (brightness != NO_BRIGHTNESS) {
			return brightness;
		}
		int x = MathHelper.floor_double(posX);
		int z = MathHelper.floor_double(posZ);
		return worldObj.blockExists(x, 0, z) ? worldObj.getLightBrightnessForSkyBlocks(x, MathHelper.floor_double(posY), z, 0) : 0;
	}
}
