package ganymedes01.etfuturum.world.portal;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Looks for the other side while the player waits in the portal, so the server doesn't have to do everything in one tick.
 */
public final class PortalPreparation {

	private static final Map<EntityPlayerMP, PortalPreparation> PREPARATIONS = new WeakHashMap<>();

	/** Without contact for this many ticks, the player has left the portal. */
	private static final int MAX_PAUSE = 5;
	private static final long MAX_NANOS = 2_000_000;
	private static final int CHUNK_INTERVAL = 3;

	private final int dimension;
	private int lastTick;
	private final int x;
	private final int y;
	private final int z;
	private boolean isFromOld;
	private boolean isScanned;
	private boolean isDone;
	/** Counts the chunks around the place for a new portal. */
	private int nextChunk;

	private PortalPreparation(EntityPlayerMP player, WorldServer target) {
		dimension = player.dimension;
		double scale = NetherPortals.getScale(player.worldObj, target);
		x = MathHelper.floor_double(player.posX * scale);
		y = MathHelper.floor_double(player.boundingBox.minY);
		z = MathHelper.floor_double(player.posZ * scale);
	}

	/**
	 * Called for every portal block that the player touches.
	 */
	public static void tick(EntityPlayerMP player, int portalX, int portalY, int portalZ) {
		if (!NetherPortals.hasPortals(player.worldObj) || player.timeUntilPortal > 0 || player.ridingEntity != null || !player.mcServer.getAllowNether()) {
			return;
		}
		PortalPreparation preparation = PREPARATIONS.get(player);
		int tick = player.ticksExisted;
		if (preparation != null && preparation.lastTick == tick) {
			return;
		}
		WorldServer target = player.mcServer.worldServerForDimension(NetherPortals.getOtherDimension(player.worldObj));
		if (target == null) {
			return;
		}
		if (preparation == null || preparation.dimension != player.dimension || Math.abs(tick - preparation.lastTick) > MAX_PAUSE) {
			preparation = new PortalPreparation(player, target);
			preparation.isFromOld = PortalIndex.get(player.worldObj).isOld(portalX, portalY, portalZ);
			PREPARATIONS.put(player, preparation);
		}
		preparation.lastTick = tick;
		if (!preparation.isDone) {
			preparation.advance(target, tick);
		}
	}

	private void advance(WorldServer target, int tick) {
		if (!isScanned) {
			isScanned = NetherPortals.prepare(target, x, z, isFromOld, System.nanoTime() + MAX_NANOS);
			if (isScanned) {
				// This loads its chunk
				ChunkCoordinates portal = NetherPortals.findPrepared(target, x, y, z, isFromOld);
				isDone = portal != null;
			}
			return;
		}
		if (tick % CHUNK_INTERVAL != 0) {
			return;
		}
		int minX = x - PortalBuilder.RADIUS >> 4;
		int minZ = z - PortalBuilder.RADIUS >> 4;
		int countX = (x + PortalBuilder.RADIUS >> 4) - minX + 1;
		int countZ = (z + PortalBuilder.RADIUS >> 4) - minZ + 1;
		while (nextChunk < countX * countZ) {
			int chunkX = minX + nextChunk / countZ;
			int chunkZ = minZ + nextChunk % countZ;
			nextChunk++;
			if (!target.theChunkProviderServer.chunkExists(chunkX, chunkZ)) {
				target.theChunkProviderServer.loadChunk(chunkX, chunkZ);
				return;
			}
		}
		isDone = true;
	}
}
