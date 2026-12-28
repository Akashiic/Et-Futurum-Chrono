package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.blocks.BlockRespawnAnchor;
import ganymedes01.etfuturum.blocks.BlockStrawBed;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.Teleporter;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Lets players respawn at respawn anchors and removes straw beds after someone slept in them.
 */
public class RespawnEventHandler {

	public static final RespawnEventHandler INSTANCE = new RespawnEventHandler();

	private static final String ANCHOR_TAG = "etfuturum_respawn_anchor";

	/** Things that can only be done after the game is finished with the player. */
	private final List<Runnable> tasks = new ArrayList<>();
	/** The players who have left the End and not died. */
	private final List<EntityPlayer> leavingEnd = new ArrayList<>();

	private RespawnEventHandler() {
	}

	private static NBTTagCompound getPersistedData(EntityPlayer player) {
		NBTTagCompound data = player.getEntityData();
		if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
			data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
		}
		return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
	}

	/**
	 * @return The place where the player respawns without the anchor, to find out if it was changed after the anchor was set
	 */
	private static int[] getOtherSpawn(EntityPlayer player) {
		ChunkCoordinates spawn = player.getBedLocation(0);
		return spawn == null ? new int[0] : new int[]{spawn.posX, spawn.posY, spawn.posZ};
	}

	/**
	 * Makes a player respawn at an anchor in the same dimension.
	 *
	 * @return If that wasn't the case already
	 */
	public boolean setAnchor(EntityPlayerMP player, int x, int y, int z) {
		NBTTagCompound anchor = new NBTTagCompound();
		anchor.setInteger("dimension", player.dimension);
		anchor.setInteger("x", x);
		anchor.setInteger("y", y);
		anchor.setInteger("z", z);
		anchor.setIntArray("other_spawn", getOtherSpawn(player));
		NBTTagCompound data = getPersistedData(player);
		if (anchor.equals(data.getTag(ANCHOR_TAG))) {
			return false;
		}
		data.setTag(ANCHOR_TAG, anchor);
		return true;
	}

	/**
	 * Makes a player respawn at a bed in the same dimension, and tells it if that wasn't the case already.
	 */
	public void setBed(EntityPlayer player, int x, int y, int z) {
		ChunkCoordinates bed = new ChunkCoordinates(x, y, z);
		NBTTagCompound data = getPersistedData(player);
		if (!data.hasKey(ANCHOR_TAG) && bed.equals(player.getBedLocation(player.dimension))) {
			return;
		}
		data.removeTag(ANCHOR_TAG);
		player.setSpawnChunk(bed, false, player.dimension);
		player.addChatComponentMessage(new ChatComponentTranslation("message.etfuturum.spawn_set"));
	}

	@SubscribeEvent
	public void onWakeUp(PlayerWakeUpEvent event) {
		EntityPlayer player = event.entityPlayer;
		ChunkCoordinates bed = player.playerLocation;
		if (player.worldObj.isRemote || bed == null) {
			return;
		}
		World world = player.worldObj;
		if (world.getBlock(bed.posX, bed.posY, bed.posZ) instanceof BlockStrawBed strawBed) {
			int dimension = player.dimension;
			ChunkCoordinates spawn = player.getBedLocation(dimension);
			boolean forced = player.isSpawnForced(dimension);
			tasks.add(() -> {
				if (event.setSpawn) {
					player.setSpawnChunk(spawn, forced, dimension);
				}
				strawBed.destroy(world, bed.posX, bed.posY, bed.posZ);
			});
		} else if (event.setSpawn) {
			getPersistedData(player).removeTag(ANCHOR_TAG);
		}
	}

	@SubscribeEvent
	public void onClone(PlayerEvent.Clone event) {
		if (!event.wasDeath) {
			leavingEnd.add(event.entityPlayer);
		}
	}

	@SubscribeEvent
	public void onRespawn(PlayerRespawnEvent event) {
		boolean died = !leavingEnd.remove(event.player);
		NBTTagCompound data = getPersistedData(event.player);
		if (event.player instanceof EntityPlayerMP player && data.hasKey(ANCHOR_TAG)) {
			NBTTagCompound anchor = data.getCompoundTag(ANCHOR_TAG);
			tasks.add(() -> moveToAnchor(player, anchor, died));
		}
	}

	private static void moveToAnchor(EntityPlayerMP player, NBTTagCompound anchor, boolean died) {
		MinecraftServer server = MinecraftServer.getServer();
		WorldServer world = server.worldServerForDimension(anchor.getInteger("dimension"));
		int x = anchor.getInteger("x");
		int y = anchor.getInteger("y");
		int z = anchor.getInteger("z");
		if (player.isDead || !player.playerNetServerHandler.netManager.isChannelOpen()) {
			return;
		}
		ChunkCoordinates position = null;
		if (world != null && Arrays.equals(anchor.getIntArray("other_spawn"), getOtherSpawn(player))
				&& world.getBlock(x, y, z) instanceof BlockRespawnAnchor && BlockRespawnAnchor.getCharges(world.getBlockMetadata(x, y, z)) > 0) {
			position = BlockRespawnAnchor.findSpawnPosition(world, x, y, z);
		}
		if (position == null) {
			getPersistedData(player).removeTag(ANCHOR_TAG);
			player.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(0, 0));
			return;
		}
		float yaw = (float) Math.toDegrees(Math.atan2(position.posX - x, z - position.posZ));
		if (player.dimension != world.provider.dimensionId) {
			server.getConfigurationManager().transferPlayerToDimension(player, world.provider.dimensionId, new AnchorTeleporter(world, position, yaw));
		}
		player.playerNetServerHandler.setPlayerLocation(position.posX + 0.5D, position.posY + 0.1D, position.posZ + 0.5D, yaw, 0);
		if (died) {
			BlockRespawnAnchor.consumeCharge(world, x, y, z);
		}
	}

	@SubscribeEvent
	public void onTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && !tasks.isEmpty()) {
			List<Runnable> current = new ArrayList<>(tasks);
			tasks.clear();
			current.forEach(Runnable::run);
		}
	}

	/**
	 * Puts the player at a fixed position and doesn't search for a portal.
	 */
	private static class AnchorTeleporter extends Teleporter {

		private final ChunkCoordinates position;
		private final float yaw;

		AnchorTeleporter(WorldServer world, ChunkCoordinates position, float yaw) {
			super(world);
			this.position = position;
			this.yaw = yaw;
		}

		@Override
		public void placeInPortal(Entity entity, double x, double y, double z, float entityYaw) {
			entity.setLocationAndAngles(position.posX + 0.5D, position.posY + 0.1D, position.posZ + 0.5D, yaw, 0);
			entity.motionX = 0;
			entity.motionY = 0;
			entity.motionZ = 0;
		}

		@Override
		public void removeStalePortalLocations(long time) {
		}
	}
}
