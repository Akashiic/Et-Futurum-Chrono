package ganymedes01.etfuturum.tileentities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.blocks.BlockVault;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.helpers.EntityIds;
import ganymedes01.etfuturum.core.utils.helpers.LootCategory;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.world.StructureLoot;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * Opens for players that come close, takes a key from them and throws out the reward. Each player only gets one reward.
 */
public class TileEntityVault extends TileEntitySynced {

	private static final double ACTIVATION_RANGE = 4;
	private static final double DEACTIVATION_RANGE = 4.5D;
	private static final int UPDATE_INTERVAL = 20;
	private static final int UNLOCKING_DELAY = 14;
	private static final int FAIL_SOUND_INTERVAL = 15;
	private static final int MAX_REWARDED_PLAYERS = 128;
	private static final int SPIN_SPEED = 10;
	private static final int PARTICLES = 20;
	private static final double PARTICLE_SPREAD = 0.02D;
	private static final float AMBIENT_SOUND_CHANCE = 0.02F;

	private static final int EVENT_ACTIVATE = 1;
	private static final int EVENT_DEACTIVATE = 2;

	private boolean ominous;
	private ItemStack key;
	private String lootTable = "";
	private final Set<UUID> rewardedPlayers = new LinkedHashSet<>();
	private final Deque<ItemStack> reward = new ArrayDeque<>();
	private int rewardSize;
	private long resumeTime;
	private long lastFailSound;
	private ItemStack displayItem;
	/** The entity IDs of the players that can still get a reward. */
	private int[] connectedPlayers = new int[0];
	private int spin;

	public boolean isOminous() {
		return ominous;
	}

	public void setOminous(boolean ominous) {
		this.ominous = ominous;
		markForSync();
	}

	/**
	 * @param lootTable The name of a category of {@link net.minecraftforge.common.ChestGenHooks}, or an empty string for the normal reward
	 */
	public void setLootTable(String lootTable) {
		this.lootTable = lootTable;
		markDirty();
	}

	public ItemStack getDisplayItem() {
		return displayItem;
	}

	public float getSpin(float partialTicks) {
		return (spin + partialTicks) * SPIN_SPEED;
	}

	private State getState() {
		return BlockVault.getState(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
	}

	private boolean isKey(ItemStack stack) {
		if (key != null) {
			return stack.isItemEqual(key) && ItemStack.areItemStackTagsEqual(stack, key) && stack.stackSize >= key.stackSize;
		}
		return stack.getItem() == (ominous ? ModItems.OMINOUS_TRIAL_KEY : ModItems.TRIAL_KEY).get();
	}

	private List<ItemStack> rollReward() {
		return lootTable.isEmpty() ? StructureLoot.rollVault(ominous, worldObj.rand) : LootCategory.rollAll(lootTable, worldObj.rand);
	}

	/**
	 * Called when a player uses an item on it while it is active.
	 */
	public void insertKey(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		if (!isKey(stack)) {
			playFailSound("insert_item_fail");
			return;
		}
		if (rewardedPlayers.contains(player.getUniqueID())) {
			playFailSound("reject_rewarded_player");
			return;
		}
		List<ItemStack> items = rollReward();
		if (items.isEmpty()) {
			return;
		}
		if (!player.capabilities.isCreativeMode) {
			stack.stackSize -= key == null ? 1 : key.stackSize;
			if (stack.stackSize <= 0) {
				player.destroyCurrentEquippedItem();
			}
		}
		reward.clear();
		reward.addAll(items);
		rewardSize = items.size();
		displayItem = reward.peek();
		resumeTime = worldObj.getTotalWorldTime() + UNLOCKING_DELAY;
		setState(State.UNLOCKING);
		rewardedPlayers.add(player.getUniqueID());
		(isOminous() ? OverworldAdvancement.REVAULTING : OverworldAdvancement.UNDER_LOCK_AND_KEY).award(player);
		if (rewardedPlayers.size() > MAX_REWARDED_PLAYERS) {
			Iterator<UUID> oldest = rewardedPlayers.iterator();
			oldest.next();
			oldest.remove();
		}
		updateConnectedPlayers(DEACTIVATION_RANGE);
		markForSync();
	}

	private void playFailSound(String sound) {
		long time = worldObj.getTotalWorldTime();
		if (time >= lastFailSound + FAIL_SOUND_INTERVAL) {
			lastFailSound = time;
			playSound(sound, 1);
		}
	}

	private void playSound(String sound, float pitch) {
		worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.vault." + sound, 1, pitch);
	}

	private void setState(State state) {
		State old = getState();
		if (old == state) {
			return;
		}
		if (old == State.EJECTING) {
			playSound("close_shutter", 1);
		}
		BlockVault.setState(worldObj, xCoord, yCoord, zCoord, state);
		switch (state) {
			case INACTIVE -> {
				displayItem = null;
				playSound("deactivate", 1);
				worldObj.addBlockEvent(xCoord, yCoord, zCoord, getBlockType(), EVENT_DEACTIVATE, 0);
			}
			case ACTIVE -> {
				if (displayItem == null) {
					displayItem = getRandomDisplayItem();
				}
				playSound("activate", 1);
				worldObj.addBlockEvent(xCoord, yCoord, zCoord, getBlockType(), EVENT_ACTIVATE, 0);
			}
			case UNLOCKING -> playSound("insert_item", 1);
			case EJECTING -> playSound("open_shutter", 1);
		}
	}

	private ItemStack getRandomDisplayItem() {
		List<ItemStack> items = rollReward();
		return items.isEmpty() ? null : items.get(worldObj.rand.nextInt(items.size()));
	}

	/**
	 * @return If there are players in the range that can get a reward
	 */
	private boolean updateConnectedPlayers(double range) {
		double centerX = xCoord + 0.5D;
		double centerY = yCoord + 0.5D;
		double centerZ = zCoord + 0.5D;
		int[] players = worldObj.playerEntities.stream()
				.filter(player -> !player.isDead && player.getDistanceSq(centerX, centerY, centerZ) <= range * range && !rewardedPlayers.contains(player.getUniqueID()))
				.mapToInt(Entity::getEntityId).toArray();
		if (!Arrays.equals(players, connectedPlayers)) {
			connectedPlayers = players;
			markForSync();
		}
		return players.length > 0;
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) {
			updateClient();
			return;
		}
		long time = worldObj.getTotalWorldTime();
		State state = getState();
		if (state == State.ACTIVE && time % UPDATE_INTERVAL == 0) {
			displayItem = getRandomDisplayItem();
			markForSync();
		}
		if (time < resumeTime) {
			return;
		}
		resumeTime = time + UPDATE_INTERVAL;
		switch (state) {
			case INACTIVE -> setActive(ACTIVATION_RANGE);
			case ACTIVE -> setActive(DEACTIVATION_RANGE);
			case UNLOCKING -> setState(State.EJECTING);
			case EJECTING -> eject();
		}
		if (state != getState()) {
			markForSync();
		} else {
			markDirty();
		}
	}

	private void setActive(double range) {
		setState(updateConnectedPlayers(range) ? State.ACTIVE : State.INACTIVE);
	}

	private void eject() {
		if (reward.isEmpty()) {
			rewardSize = 0;
			displayItem = null;
			setActive(DEACTIVATION_RANGE);
			return;
		}
		float progress = rewardSize <= 1 ? 1 : 1 - (reward.size() - 1F) / (rewardSize - 1F);
		ejectItem(reward.poll());
		playSound("eject_item", 0.8F + 0.4F * progress);
		displayItem = reward.peek();
		markForSync();
	}

	@SideOnly(Side.CLIENT)
	private void updateClient() {
		spin++;
		Random random = worldObj.rand;
		if (worldObj.getTotalWorldTime() % UPDATE_INTERVAL == 0) {
			spawnConnectionParticles();
		}
		if (random.nextBoolean()) {
			spawnFlame(displayItem != null);
		}
		if (displayItem != null && random.nextFloat() <= AMBIENT_SOUND_CHANCE) {
			worldObj.playSound(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.vault.ambient", random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
		}
	}

	@SideOnly(Side.CLIENT)
	private void spawnFlame(boolean flame) {
		Random random = worldObj.rand;
		double x = xCoord + 0.1D + random.nextDouble() * 0.8D;
		double y = yCoord + 0.25D + random.nextDouble() * 0.5D;
		double z = zCoord + 0.1D + random.nextDouble() * 0.8D;
		worldObj.spawnParticle("smoke", x, y, z, 0, 0, 0);
		if (flame) {
			spawnFlame(x, y, z, 0, 0, 0);
		}
	}

	@SideOnly(Side.CLIENT)
	private void spawnFlame(double x, double y, double z, double speedX, double speedY, double speedZ) {
		if (ominous) {
			CustomParticles.spawnSoulFlame(worldObj, x, y, z, speedX, speedY, speedZ);
		} else {
			CustomParticles.spawnSmallFlame(worldObj, x, y, z, speedX, speedY, speedZ);
		}
	}

	/**
	 * Shows which players can still get something.
	 */
	@SideOnly(Side.CLIENT)
	private void spawnConnectionParticles() {
		Random random = worldObj.rand;
		ForgeDirection front = HorizontalFacing.getDirection(getBlockMetadata());
		double x = xCoord + 0.5D + front.offsetX * 0.5D;
		double y = yCoord + 1.75D;
		double z = zCoord + 0.5D + front.offsetZ * 0.5D;
		for (int id : connectedPlayers) {
			Entity player = worldObj.getEntityByID(id);
			if (player == null) {
				continue;
			}
			double centerY = (player.boundingBox.minY + player.boundingBox.maxY) / 2;
			for (int i = MathHelper.getRandomIntegerInRange(random, 2, 5); i > 0; i--) {
				CustomParticles.spawnVaultConnection(worldObj, x, y, z, player.posX - x + random.nextDouble() - 0.5D, centerY - y + random.nextDouble() - 0.5D, player.posZ - z + random.nextDouble() - 0.5D);
			}
		}
	}

	@Override
	public boolean receiveClientEvent(int id, int data) {
		if (id != EVENT_ACTIVATE && id != EVENT_DEACTIVATE) {
			return false;
		}
		if (worldObj.isRemote) {
			spawnEventParticles(id);
		}
		return true;
	}

	@SideOnly(Side.CLIENT)
	private void spawnEventParticles(int id) {
		Random random = worldObj.rand;
		if (id == EVENT_ACTIVATE) {
			spawnConnectionParticles();
		}
		for (int i = 0; i < PARTICLES; i++) {
			if (id == EVENT_ACTIVATE) {
				spawnFlame(true);
			} else {
				spawnFlame(xCoord + 0.4D + random.nextDouble() * 0.2D, yCoord + 0.4D + random.nextDouble() * 0.2D, zCoord + 0.4D + random.nextDouble() * 0.2D,
						random.nextGaussian() * PARTICLE_SPREAD, random.nextGaussian() * PARTICLE_SPREAD, random.nextGaussian() * PARTICLE_SPREAD);
			}
		}
	}

	/**
	 * The client doesn't get to know what the reward is or who already got one.
	 */
	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setBoolean("ominous", ominous);
		if (displayItem != null) {
			nbt.setTag("display_item", displayItem.writeToNBT(new NBTTagCompound()));
		}
		nbt.setIntArray("connected_players", connectedPlayers);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		NBTTagCompound nbt = packet.func_148857_g();
		boolean wasOminous = ominous;
		ominous = nbt.getBoolean("ominous");
		displayItem = readItem(nbt, "display_item");
		connectedPlayers = nbt.getIntArray("connected_players");
		if (ominous != wasOminous) {
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		}
	}

	private static ItemStack readItem(NBTTagCompound nbt, String key) {
		return nbt.hasKey(key, Constants.NBT.TAG_COMPOUND) ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag(key)) : null;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		ominous = nbt.getBoolean("ominous");
		key = readItem(nbt, "key_item");
		lootTable = nbt.getString("loot_table");
		EntityIds.read(nbt, "rewarded_players", rewardedPlayers);
		reward.clear();
		NBTTagList items = nbt.getTagList("items_to_eject", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < items.tagCount(); i++) {
			ItemStack stack = ItemStack.loadItemStackFromNBT(items.getCompoundTagAt(i));
			if (stack != null) {
				reward.add(stack);
			}
		}
		rewardSize = nbt.getInteger("total_ejections_needed");
		resumeTime = nbt.getLong("state_updating_resumes_at");
		displayItem = readItem(nbt, "display_item");
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("ominous", ominous);
		if (key != null) {
			nbt.setTag("key_item", key.writeToNBT(new NBTTagCompound()));
		}
		if (!lootTable.isEmpty()) {
			nbt.setString("loot_table", lootTable);
		}
		EntityIds.write(nbt, "rewarded_players", rewardedPlayers);
		NBTTagList items = new NBTTagList();
		for (ItemStack stack : reward) {
			items.appendTag(stack.writeToNBT(new NBTTagCompound()));
		}
		nbt.setTag("items_to_eject", items);
		nbt.setInteger("total_ejections_needed", rewardSize);
		nbt.setLong("state_updating_resumes_at", resumeTime);
		if (displayItem != null) {
			nbt.setTag("display_item", displayItem.writeToNBT(new NBTTagCompound()));
		}
	}

	public enum State {
		INACTIVE,
		ACTIVE,
		UNLOCKING,
		EJECTING;

		public static final State[] VALUES = values();
	}
}
