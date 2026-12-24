package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * An invisible box that remembers who hit it and who used it last:
 * <pre>
 * /summon etfuturum.interaction ~ ~ ~ {width:1f,height:1f,response:1b}
 * </pre>
 * With a response, players swing their arm when they use it and hear when they hit it. The records are attack and interaction, both are
 * {player:[4 ints of the UUID],timestamp:1L} with the time of the world.
 */
public class EntityInteraction extends Entity {

	private static final int WATCHER_WIDTH = 16;
	private static final int WATCHER_HEIGHT = 17;
	private static final int WATCHER_RESPONSE = 18;
	private static final float MAX_SIZE = 256;
	/** Entities in other chunks are only found if they are at most this far away from the border. */
	private static final double MAX_SEARCH_RADIUS = 8;

	private static class Record {

		private final UUID player;
		private final long time;

		private Record(UUID player, long time) {
			this.player = player;
			this.time = time;
		}

		@Nullable
		private static Record read(NBTTagCompound nbt) {
			UUID player = NbtValues.getUuid(nbt.getTag("player"));
			return player == null ? null : new Record(player, nbt.getLong("timestamp"));
		}

		private static void write(@Nullable Record record, NBTTagCompound nbt, String key) {
			if (record != null) {
				NBTTagCompound tag = new NBTTagCompound();
				tag.setTag("player", NbtValues.toTag(record.player));
				tag.setLong("timestamp", record.time);
				nbt.setTag(key, tag);
			}
		}
	}

	private Record attack;
	private Record interaction;

	public EntityInteraction(World world) {
		super(world);
		noClip = true;
		isImmuneToFire = true;
		updateSize();
	}

	@Override
	protected void entityInit() {
		dataWatcher.addObject(WATCHER_WIDTH, 1F);
		dataWatcher.addObject(WATCHER_HEIGHT, 1F);
		dataWatcher.addObject(WATCHER_RESPONSE, (byte) 0);
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		NbtValues.readPlace(this, nbt);
		motionX = motionY = motionZ = 0;
		dataWatcher.updateObject(WATCHER_WIDTH, NbtValues.getFloat(nbt, "width", 1, 0, MAX_SIZE));
		dataWatcher.updateObject(WATCHER_HEIGHT, NbtValues.getFloat(nbt, "height", 1, 0, MAX_SIZE));
		dataWatcher.updateObject(WATCHER_RESPONSE, (byte) (NbtValues.getBoolean(nbt, "response") ? 1 : 0));
		attack = Record.read(NbtValues.getCompound(nbt, "attack"));
		interaction = Record.read(NbtValues.getCompound(nbt, "interaction"));
		updateSize();
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		nbt.setFloat("width", dataWatcher.getWatchableObjectFloat(WATCHER_WIDTH));
		nbt.setFloat("height", dataWatcher.getWatchableObjectFloat(WATCHER_HEIGHT));
		nbt.setBoolean("response", hasResponse());
		Record.write(attack, nbt, "attack");
		Record.write(interaction, nbt, "interaction");
	}

	private void updateSize() {
		width = dataWatcher.getWatchableObjectFloat(WATCHER_WIDTH);
		height = dataWatcher.getWatchableObjectFloat(WATCHER_HEIGHT);
		setPosition(posX, posY, posZ);
		if (worldObj != null && worldObj.isRemote) {
			World.MAX_ENTITY_RADIUS = Math.max(World.MAX_ENTITY_RADIUS, Math.min(Math.max(width / 2, height), MAX_SEARCH_RADIUS));
		}
	}

	@Override
	public void func_145781_i(int id) {
		if (worldObj != null && worldObj.isRemote && (id == WATCHER_WIDTH || id == WATCHER_HEIGHT)) {
			updateSize();
		}
	}

	public boolean hasResponse() {
		return dataWatcher.getWatchableObjectByte(WATCHER_RESPONSE) != 0;
	}

	/**
	 * @return Null if nobody did, or if the player is not in this world
	 */
	@Nullable
	public EntityPlayer getLastAttacker() {
		return attack == null ? null : worldObj.func_152378_a/*getPlayerEntityByUUID*/(attack.player);
	}

	/**
	 * @return Null if nobody did, or if the player is not in this world
	 */
	@Nullable
	public EntityPlayer getLastUser() {
		return interaction == null ? null : worldObj.func_152378_a/*getPlayerEntityByUUID*/(interaction.player);
	}

	/**
	 * Players aim at it, but projectiles, which the server moves, go through.
	 */
	@Override
	public boolean canBeCollidedWith() {
		return worldObj.isRemote;
	}

	/**
	 * @return True to do nothing else
	 */
	@Override
	public boolean hitByEntity(Entity attacker) {
		if (!(attacker instanceof EntityPlayer)) {
			return false;
		}
		if (!worldObj.isRemote) {
			attack = new Record(attacker.getUniqueID(), worldObj.getTotalWorldTime());
		}
		return !hasResponse();
	}

	@Override
	public boolean interactFirst(EntityPlayer player) {
		if (!worldObj.isRemote) {
			interaction = new Record(player.getUniqueID(), worldObj.getTotalWorldTime());
		} else if (hasResponse()) {
			player.swingItem();
		}
		return true;
	}

	/**
	 * @return The distance to the nearest point of the box, because its middle can be out of reach
	 */
	public double getBoxDistanceSq(Entity entity) {
		double y = entity.posY + entity.getEyeHeight();
		double distanceX = Math.max(0, Math.max(boundingBox.minX - entity.posX, entity.posX - boundingBox.maxX));
		double distanceY = Math.max(0, Math.max(boundingBox.minY - y, y - boundingBox.maxY));
		double distanceZ = Math.max(0, Math.max(boundingBox.minZ - entity.posZ, entity.posZ - boundingBox.maxZ));
		return distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ;
	}

	@Override
	public void onUpdate() {
	}

	@Override
	public void moveEntity(double x, double y, double z) {
	}

	@Override
	public void addVelocity(double x, double y, double z) {
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int steps) {
		setPosition(x, y, z);
		setRotation(yaw, pitch);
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
}
