package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import ganymedes01.etfuturum.core.utils.helpers.SyncedItem;
import ganymedes01.etfuturum.core.utils.helpers.TextComponents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * Looks like a player, but does nothing:
 * <pre>
 * /summon etfuturum.mannequin ~ ~ ~ {profile:"Notch",pose:"crouching",main_hand:"left",immovable:1b,description:"Shop",hidden_layers:["hat","cape"]}
 * </pre>
 * The profile can also be a compound: {name,id,properties:[{name:"textures",value,signature}],texture:"entity/player/slim/alex",cape,elytra,model:"slim"}.
 * The poses are standing, crouching, swimming, fall_flying and sleeping, and the layers cape, jacket, left_sleeve, right_sleeve, left_pants_leg,
 * right_pants_leg and hat. hide_description:1b removes the text below the name. Items are in equipment:{mainhand,offhand,head,chest,legs,feet} or, except
 * the offhand, in the Equipment that all mobs have.
 */
public class EntityMannequin extends EntityLiving {

	public enum Pose {
		STANDING(0.6F, 1.8F, 1.62F), CROUCHING(0.6F, 1.5F, 1.27F), SWIMMING(0.6F, 0.6F, 0.4F), FALL_FLYING(0.6F, 0.6F, 0.4F), SLEEPING(0.2F, 0.2F, 0.2F);

		private static final Pose[] VALUES = values();

		private final float width;
		private final float height;
		private final float eyeHeight;

		Pose(float width, float height, float eyeHeight) {
			this.width = width;
			this.height = height;
			this.eyeHeight = eyeHeight;
		}
	}

	/** In the order of the names in the NBT of 26.4.1. */
	public enum Layer {
		CAPE, JACKET, LEFT_SLEEVE, RIGHT_SLEEVE, LEFT_PANTS_LEG, RIGHT_PANTS_LEG, HAT;

		private static final Layer[] VALUES = values();
	}

	private static final int WATCHER_PROFILE = 16;
	private static final int WATCHER_DESCRIPTION = 17;
	/** Pose in 3 bits, hidden layers in 7, main hand, immovable. */
	private static final int WATCHER_LOOK = 18;
	private static final int WATCHER_OFFHAND = 19;
	private static final int POSE_MASK = 7;
	private static final int LAYER_SHIFT = 3;
	private static final int FLAG_LEFT_HANDED = 1 << 10;
	private static final int FLAG_IMMOVABLE = 1 << 11;

	private static final String DEFAULT_DESCRIPTION = "{\"translate\":\"entity.etfuturum.mannequin.label\"}";
	private static final String[] ARMOR_SLOTS = {"feet", "legs", "chest", "head"};

	private MannequinProfile profile = MannequinProfile.NONE;
	private String description = DEFAULT_DESCRIPTION;
	private boolean hideDescription;
	private ItemStack offhand;
	/** What a client found for the profile, until it changes. */
	private Object skin;

	public EntityMannequin(World world) {
		super(world);
		updateSize();
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(WATCHER_PROFILE, MannequinProfile.NONE.toJson());
		dataWatcher.addObject(WATCHER_DESCRIPTION, DEFAULT_DESCRIPTION);
		dataWatcher.addObject(WATCHER_LOOK, 0);
		dataWatcher.addObjectByDataType(WATCHER_OFFHAND, 5);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		NbtValues.readPlace(this, nbt);
		rotationPitch = prevRotationPitch = MathHelper.clamp_float(rotationPitch, -90, 90);
		rotationYawHead = prevRotationYawHead = renderYawOffset = prevRenderYawOffset = rotationYaw;

		profile = MannequinProfile.read(nbt.getTag("profile"));
		dataWatcher.updateObject(WATCHER_PROFILE, profile.toJson());
		String text = TextComponents.read(nbt.getTag("description"));
		description = text == null ? DEFAULT_DESCRIPTION : text;
		hideDescription = NbtValues.getBoolean(nbt, "hide_description");
		dataWatcher.updateObject(WATCHER_DESCRIPTION, hideDescription ? TextComponents.EMPTY : description);

		int look = NbtValues.getBoolean(nbt, "immovable") ? FLAG_IMMOVABLE : 0;
		if (nbt.getString("main_hand").equals("left")) {
			look |= FLAG_LEFT_HANDED;
		}
		for (Pose pose : Pose.VALUES) {
			if (getName(pose).equals(nbt.getString("pose"))) {
				look |= pose.ordinal();
			}
		}
		NBTTagList hidden = nbt.getTagList("hidden_layers", 8);
		for (int i = 0; i < hidden.tagCount(); i++) {
			for (Layer layer : Layer.VALUES) {
				if (getName(layer).equals(hidden.getStringTagAt(i))) {
					look |= 1 << LAYER_SHIFT + layer.ordinal();
				}
			}
		}
		dataWatcher.updateObject(WATCHER_LOOK, look);

		NBTTagCompound equipment = NbtValues.getCompound(nbt, "equipment");
		if (equipment.hasKey("mainhand", 10)) {
			setCurrentItemOrArmor(0, NbtValues.getItem(equipment.getCompoundTag("mainhand")));
		}
		for (int i = 0; i < ARMOR_SLOTS.length; i++) {
			if (equipment.hasKey(ARMOR_SLOTS[i], 10)) {
				setCurrentItemOrArmor(i + 1, NbtValues.getItem(equipment.getCompoundTag(ARMOR_SLOTS[i])));
			}
		}
		setOffhandItem(equipment.hasKey("offhand", 10) ? NbtValues.getItem(equipment.getCompoundTag("offhand")) : null);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setTag("profile", profile.write());
		nbt.setString("description", description);
		nbt.setBoolean("hide_description", hideDescription);
		nbt.setBoolean("immovable", isImmovable());
		nbt.setString("main_hand", isLeftHanded() ? "left" : "right");
		nbt.setString("pose", getName(getPose()));
		NBTTagList hidden = new NBTTagList();
		for (Layer layer : Layer.VALUES) {
			if (!isLayerVisible(layer)) {
				hidden.appendTag(new NBTTagString(getName(layer)));
			}
		}
		nbt.setTag("hidden_layers", hidden);
		if (offhand != null) {
			NBTTagCompound equipment = new NBTTagCompound();
			equipment.setTag("offhand", offhand.writeToNBT(new NBTTagCompound()));
			nbt.setTag("equipment", equipment);
		}
	}

	private static String getName(Enum<?> value) {
		return value.name().toLowerCase(Locale.ENGLISH);
	}

	/**
	 * @return JSON, see {@link MannequinProfile#fromJson}
	 */
	public String getProfile() {
		return dataWatcher.getWatchableObjectString(WATCHER_PROFILE);
	}

	/**
	 * @return JSON, an empty text if it is hidden
	 */
	public String getDescription() {
		return dataWatcher.getWatchableObjectString(WATCHER_DESCRIPTION);
	}

	private int getLook() {
		return dataWatcher.getWatchableObjectInt(WATCHER_LOOK);
	}

	public Pose getPose() {
		return Pose.VALUES[Math.min(getLook() & POSE_MASK, Pose.VALUES.length - 1)];
	}

	public boolean isLayerVisible(Layer layer) {
		return (getLook() & 1 << LAYER_SHIFT + layer.ordinal()) == 0;
	}

	public boolean isLeftHanded() {
		return (getLook() & FLAG_LEFT_HANDED) != 0;
	}

	public boolean isImmovable() {
		return (getLook() & FLAG_IMMOVABLE) != 0;
	}

	public void setOffhandItem(@Nullable ItemStack item) {
		offhand = item;
		dataWatcher.updateObject(WATCHER_OFFHAND, SyncedItem.forClients(item));
	}

	@Nullable
	public ItemStack getOffhandItem() {
		return worldObj.isRemote ? dataWatcher.getWatchableObjectItemStack(WATCHER_OFFHAND) : offhand;
	}

	public Object getSkin() {
		return skin;
	}

	public void setSkin(Object skin) {
		this.skin = skin;
	}

	@Override
	public void func_145781_i(int id) {
		super.func_145781_i(id);
		if (id == WATCHER_LOOK) {
			updateSize();
		} else if (id == WATCHER_PROFILE) {
			skin = null;
		}
	}

	private void updateSize() {
		Pose pose = getPose();
		if (width != pose.width || height != pose.height) {
			width = pose.width;
			height = pose.height;
			setPosition(posX, posY, posZ);
		}
	}

	@Override
	public float getEyeHeight() {
		return getPose().eyeHeight;
	}

	@Override
	public boolean isSneaking() {
		return getPose() == Pose.CROUCHING;
	}

	/**
	 * Its body and head always look where it is turned to.
	 */
	@Override
	protected float func_110146_f(float yaw, float distance) {
		renderYawOffset = rotationYawHead = rotationYaw;
		return distance;
	}

	@Override
	protected void updateEntityActionState() {
		moveStrafing = 0;
		moveForward = 0;
		isJumping = false;
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (isImmovable()) {
			motionX = motionY = motionZ = 0;
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
	}

	@Override
	public void moveEntity(double x, double y, double z) {
		if (!isImmovable()) {
			super.moveEntity(x, y, z);
		}
	}

	@Override
	public void addVelocity(double x, double y, double z) {
		if (!isImmovable()) {
			super.addVelocity(x, y, z);
		}
	}

	@Override
	public void knockBack(Entity attacker, float amount, double x, double z) {
		if (!isImmovable()) {
			super.knockBack(attacker, amount, x, z);
		}
	}

	@Override
	public boolean canBePushed() {
		return !isImmovable() && super.canBePushed();
	}

	@Override
	protected boolean canDespawn() {
		return false;
	}

	@Override
	public boolean allowLeashing() {
		return false;
	}

	@Override
	protected void dropEquipment(boolean recentlyHit, int looting) {
	}

	@Override
	protected String getHurtSound() {
		return "game.player.hurt";
	}

	@Override
	protected String getDeathSound() {
		return "game.player.die";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void setRotationYawHead(float yaw) {
	}
}
