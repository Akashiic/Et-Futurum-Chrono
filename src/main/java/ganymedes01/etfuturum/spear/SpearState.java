package ganymedes01.etfuturum.spear;

import com.google.common.collect.MapMaker;
import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;

import java.util.HashMap;
import java.util.Map;

/**
 * What has to be remembered about someone who uses a spear, or who can be hit with one. Nothing of it is saved.
 */
public final class SpearState {

	private static final int CONTACT_COOLDOWN = 10;
	private static final int NEVER = -1000;
	/** Faster than this is a teleport, blocks per tick. */
	private static final double MAX_SPEED = 5;

	//By identity, because the entities of client and server are equal in single player
	private static final Map<EntityLivingBase, SpearState> SERVER = new MapMaker().weakKeys().makeMap();
	private static final Map<EntityLivingBase, SpearState> CLIENT = new MapMaker().weakKeys().makeMap();

	private final Map<Entity, Integer> stabbed = new HashMap<>();
	private int age;
	private int nextJab;
	private Item held;
	private boolean hasPosition;
	private double x, y, z;
	private Vec3 motion = Vec3.createVectorHelper(0, 0, 0);
	private int hitTick = NEVER;
	private int useTicks;

	private SpearState() {
	}

	private static Map<EntityLivingBase, SpearState> getStates(EntityLivingBase entity) {
		return entity.worldObj.isRemote ? CLIENT : SERVER;
	}

	public static SpearState get(EntityLivingBase entity) {
		Map<EntityLivingBase, SpearState> states = getStates(entity);
		SpearState state = states.get(entity);
		if (state == null) {
			state = new SpearState();
			states.put(entity, state);
		}
		return state;
	}

	/**
	 * @return Null if there is nothing to remember yet
	 */
	public static SpearState peek(EntityLivingBase entity) {
		return getStates(entity).get(entity);
	}

	/**
	 * On the server this comes with every movement packet, so it keeps the time of the client.
	 */
	void updatePlayer(EntityPlayer player) {
		age++;
		updateMotion(player);
		ItemStack stack = player.getHeldItem();
		Item item = stack == null ? null : stack.getItem();
		if (item != held) {
			held = item;
			if (item instanceof ItemSpear spear) {
				startCooldown(spear.getType());
			}
		}
	}

	void updateMotion(Entity entity) {
		if (hasPosition) {
			motion = Vec3.createVectorHelper(entity.posX - x, entity.posY - y, entity.posZ - z);
			if (motion.lengthVector() > MAX_SPEED) {
				motion = Vec3.createVectorHelper(0, 0, 0);
			}
		}
		hasPosition = true;
		x = entity.posX;
		y = entity.posY;
		z = entity.posZ;
	}

	/**
	 * @return Blocks per tick
	 */
	Vec3 getMotion() {
		return motion;
	}

	void startCooldown(SpearType type) {
		nextJab = age + type.attackTicks;
	}

	boolean canJab(int tolerance) {
		return age + tolerance >= nextJab;
	}

	void forgetStabbed() {
		stabbed.clear();
	}

	void startCharge() {
		forgetStabbed();
		hasPosition = false;
		motion = Vec3.createVectorHelper(0, 0, 0);
	}

	/**
	 * @return False if it was touched a moment ago
	 */
	boolean stab(Entity target, int tick) {
		Integer last = stabbed.get(target);
		if (last != null && tick - last < CONTACT_COOLDOWN) {
			return false;
		}
		stabbed.put(target, tick);
		return true;
	}

	/**
	 * @return How many different ones were touched since the spear is held forward
	 */
	int countStabbedMobs() {
		int count = 0;
		for (Entity entity : stabbed.keySet()) {
			if (entity instanceof EntityLiving) {
				count++;
			}
		}
		return count;
	}

	public void setHit(EntityLivingBase entity) {
		hitTick = entity.ticksExisted;
	}

	public float getTicksSinceHit(EntityLivingBase entity, float partialTicks) {
		return entity.ticksExisted - hitTick + partialTicks;
	}

	void setUseTicks(int useTicks) {
		this.useTicks = useTicks;
	}

	/**
	 * Only for mobs, players have their own.
	 */
	public int getUseTicks() {
		return useTicks;
	}
}
