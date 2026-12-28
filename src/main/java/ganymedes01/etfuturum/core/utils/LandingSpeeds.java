package ganymedes01.etfuturum.core.utils;

import com.google.common.collect.MapMaker;
import net.minecraft.entity.Entity;

import java.util.Map;

/**
 * Remembers how fast entities were when they landed on a block that throws them up again. The game sets their speed to 0 between
 * {@link net.minecraft.block.Block#onFallenUpon} and {@link net.minecraft.block.Block#onEntityCollidedWithBlock}.
 * <p>
 * In singleplayer the client and the server thread use the same blocks at the same time, and the entity of one equals that of the other because
 * they have the same ID. So the map is concurrent and compares by identity.
 */
public final class LandingSpeeds {

	private final Map<Entity, Landing> landings = new MapMaker().weakKeys().makeMap();

	public void put(Entity entity, double speed) {
		landings.put(entity, new Landing(speed, entity.worldObj.getTotalWorldTime()));
	}

	/**
	 * @return The speed the entity landed with in this tick and forgets it, or null if it did not land in this tick
	 */
	public Double remove(Entity entity) {
		Landing landing = landings.remove(entity);
		return landing != null && landing.tick == entity.worldObj.getTotalWorldTime() ? landing.speed : null;
	}

	private static final class Landing {

		private final double speed;
		private final long tick;

		private Landing(double speed, long tick) {
			this.speed = speed;
			this.tick = tick;
		}
	}
}
