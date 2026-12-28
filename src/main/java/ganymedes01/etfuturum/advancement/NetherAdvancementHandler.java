package ganymedes01.etfuturum.advancement;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.StructureHelper;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.world.nether.biome.utils.NetherBiomeManager;
import ganymedes01.etfuturum.world.ChunkGenerators;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderHell;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AchievementEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Checks when players get the advancements of the Nether. The ones that depend on one block or item are awarded there.
 */
public class NetherAdvancementHandler {

	public static final NetherAdvancementHandler INSTANCE = new NetherAdvancementHandler();

	private static final int CHECK_INTERVAL = 20;
	private static final int FAST_TRAVEL_DISTANCE = 7000;
	private static final int LAVA_RIDE_DISTANCE = 50;
	private static final String DATA_TAG = "etfuturumNetherAdvancements";
	private static final String BIOMES_TAG = "Biomes";
	private static final String ENTERED_TAG = "EnteredNether";
	private static final String ENTERED_X_TAG = "EnteredNetherX";
	private static final String ENTERED_Z_TAG = "EnteredNetherZ";

	/** Where players on a strider entered the lava */
	private final Map<EntityPlayer, ChunkCoordinates> lavaRides = new WeakHashMap<>();
	private Potion[] potions;
	private Potion[] effects;

	private NetherAdvancementHandler() {
	}

	/**
	 * Mod potions can have been turned off, those aren't needed.
	 */
	private void findEffects() {
		potions = new Potion[]{Potion.fireResistance, Potion.invisibility, Potion.jump, Potion.nightVision, Potion.poison, Potion.regeneration, Potion.resistance,
				Potion.moveSlowdown, Potion.moveSpeed, Potion.damageBoost, Potion.waterBreathing, Potion.weakness, ModPotions.freezing, ModPotions.infested,
				ModPotions.oozing, ModPotions.slowFalling, ModPotions.weaving, ModPotions.windCharged};
		effects = new Potion[]{Potion.field_76444_x/*absorption*/, Potion.blindness, Potion.digSpeed, Potion.hunger, Potion.digSlowdown, Potion.confusion, Potion.wither,
				ModPotions.badOmen, ModPotions.breathOfTheNautilus, ModPotions.conduitPower, ModPotions.darkness, ModPotions.dolphinsGrace, ModPotions.glowing,
				ModPotions.heroOfTheVillage, ModPotions.levitation, ModPotions.raidOmen, ModPotions.trialOmen};
	}

	private static boolean hasAll(EntityPlayer player, Potion[] potions) {
		for (Potion potion : potions) {
			if (potion != null && !player.isPotionActive(potion)) {
				return false;
			}
		}
		return true;
	}

	private static NBTTagCompound getData(EntityPlayer player) {
		return AdvancementData.get(player, DATA_TAG);
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP)) {
			return;
		}
		EntityPlayerMP player = (EntityPlayerMP) event.player;
		if (player.worldObj.provider.dimensionId == 0 && player.ridingEntity instanceof EntityStrider) {
			checkLavaRide(player, (EntityStrider) player.ridingEntity);
		} else if (!lavaRides.isEmpty()) {
			lavaRides.remove(player);
		}
		if ((player.ticksExisted + player.getEntityId()) % CHECK_INTERVAL == 0) {
			checkInventory(player);
			checkEffects(player);
			if (player.worldObj.provider.dimensionId == -1) {
				checkBiome(player);
				checkFortress(player);
			}
		}
	}

	private void checkLavaRide(EntityPlayerMP player, EntityStrider strider) {
		if (!strider.worldObj.isMaterialInBB(strider.boundingBox, Material.lava)) {
			lavaRides.remove(player);
			return;
		}
		ChunkCoordinates start = lavaRides.get(player);
		if (start == null) {
			lavaRides.put(player, player.getPlayerCoordinates());
		} else if (isFartherThan(player, start.posX, start.posZ, LAVA_RIDE_DISTANCE)) {
			NetherAdvancement.RIDE_STRIDER_IN_OVERWORLD_LAVA.award(player);
		}
	}

	private static boolean isFartherThan(EntityPlayer player, double x, double z, double distance) {
		return (player.posX - x) * (player.posX - x) + (player.posZ - z) * (player.posZ - z) >= distance * distance;
	}

	private static void checkInventory(EntityPlayerMP player) {
		boolean debris = NetherAdvancement.OBTAIN_ANCIENT_DEBRIS.isMissing(player) && ModBlocks.ANCIENT_DEBRIS.isEnabled();
		boolean obsidian = NetherAdvancement.OBTAIN_CRYING_OBSIDIAN.isMissing(player) && ModBlocks.CRYING_OBSIDIAN.isEnabled();
		boolean rod = NetherAdvancement.OBTAIN_BLAZE_ROD.isMissing(player);
		boolean skull = NetherAdvancement.GET_WITHER_SKULL.isMissing(player);
		boolean armor = NetherAdvancement.NETHERITE_ARMOR.isMissing(player) && ModItems.NETHERITE_HELMET.isEnabled();
		if (!debris && !obsidian && !rod && !skull && !armor) {
			return;
		}
		Item debrisItem = ModBlocks.ANCIENT_DEBRIS.getItem();
		Item obsidianItem = ModBlocks.CRYING_OBSIDIAN.getItem();
		int armorPieces = 0;
		for (int slot = 0; slot < player.inventory.getSizeInventory(); slot++) {
			ItemStack stack = player.inventory.getStackInSlot(slot);
			if (stack == null) {
				continue;
			}
			Item item = stack.getItem();
			if (debris && item == debrisItem) {
				NetherAdvancement.OBTAIN_ANCIENT_DEBRIS.award(player);
			} else if (obsidian && item == obsidianItem) {
				NetherAdvancement.OBTAIN_CRYING_OBSIDIAN.award(player);
			} else if (rod && item == Items.blaze_rod) {
				NetherAdvancement.OBTAIN_BLAZE_ROD.award(player);
			} else if (skull && item == Items.skull && stack.getItemDamage() == 1) {
				NetherAdvancement.GET_WITHER_SKULL.award(player);
			} else if (item == ModItems.NETHERITE_HELMET.get()) {
				armorPieces |= 1;
			} else if (item == ModItems.NETHERITE_CHESTPLATE.get()) {
				armorPieces |= 2;
			} else if (item == ModItems.NETHERITE_LEGGINGS.get()) {
				armorPieces |= 4;
			} else if (item == ModItems.NETHERITE_BOOTS.get()) {
				armorPieces |= 8;
			}
		}
		if (armor && armorPieces == 15) {
			NetherAdvancement.NETHERITE_ARMOR.award(player);
		}
	}

	private void checkEffects(EntityPlayerMP player) {
		if (player.getActivePotionEffects().isEmpty()) {
			return;
		}
		if (potions == null) {
			findEffects();
		}
		if (hasAll(player, potions)) {
			NetherAdvancement.ALL_POTIONS.award(player);
			if (hasAll(player, effects)) {
				NetherAdvancement.ALL_EFFECTS.award(player);
			}
		}
	}

	private static BiomeGenBase[] getBiomes() {
		return new BiomeGenBase[]{BiomeGenBase.hell, NetherBiomeManager.crimsonForest, NetherBiomeManager.warpedForest, NetherBiomeManager.soulSandValley, NetherBiomeManager.basaltDeltas};
	}

	/**
	 * Tells the client how much there is to do.
	 */
	@SubscribeEvent
	public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.player instanceof EntityPlayerMP player && NetherAdvancement.EXPLORE_NETHER.isMissing(player)) {
			NetherAdvancement.EXPLORE_NETHER.setProgress(player, Integer.bitCount(getData(player).getInteger(BIOMES_TAG)), getBiomes().length);
		}
	}

	private static void checkBiome(EntityPlayerMP player) {
		if (!NetherAdvancement.EXPLORE_NETHER.isMissing(player)) {
			return;
		}
		BiomeGenBase[] biomes = getBiomes();
		BiomeGenBase current = player.worldObj.getBiomeGenForCoords(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posZ));
		for (int i = 0; i < biomes.length; i++) {
			if (biomes[i] == null) {
				return; //It can't be done without all of them
			}
			if (biomes[i] == current) {
				NBTTagCompound data = getData(player);
				int visited = data.getInteger(BIOMES_TAG) | 1 << i;
				data.setInteger(BIOMES_TAG, visited);
				NetherAdvancement.EXPLORE_NETHER.setProgress(player, Integer.bitCount(visited), biomes.length);
			}
		}
	}

	private static void checkFortress(EntityPlayerMP player) {
		if (NetherAdvancement.FIND_FORTRESS.isMissing(player) && isInFortress(player.worldObj, MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posY), MathHelper.floor_double(player.posZ))) {
			NetherAdvancement.FIND_FORTRESS.award(player);
		}
	}

	private static boolean isInFortress(World world, int x, int y, int z) {
		if (!(world instanceof WorldServer) || ((WorldServer) world).theChunkProviderServer == null) {
			return false;
		}
		IChunkProvider generator = ChunkGenerators.unwrap(((WorldServer) world).theChunkProviderServer.currentChunkProvider);
		return generator instanceof ChunkProviderHell && StructureHelper.hasStructureAt(((ChunkProviderHell) generator).genNetherBridge, x, y, z);
	}

	@SubscribeEvent
	public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.toDim == -1) {
			NetherAdvancement.ROOT.award(event.player);
		} else if (event.toDim == 0) {
			NBTTagCompound data = getData(event.player);
			if (event.fromDim == -1 && data.getBoolean(ENTERED_TAG) && isFartherThan(event.player, data.getDouble(ENTERED_X_TAG), data.getDouble(ENTERED_Z_TAG), FAST_TRAVEL_DISTANCE)) {
				NetherAdvancement.FAST_TRAVEL.award(event.player);
			}
			data.removeTag(ENTERED_TAG);
		}
	}

	/**
	 * Vanilla triggers these each time, not only the first time.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onAchievement(AchievementEvent event) {
		EntityPlayer player = event.entityPlayer;
		if (player.worldObj.isRemote) {
			return;
		}
		if (event.achievement == AchievementList.portal) {
			if (player.dimension == 0) { //This is right before the player gets moved
				NBTTagCompound data = getData(player);
				data.setBoolean(ENTERED_TAG, true);
				data.setDouble(ENTERED_X_TAG, player.posX);
				data.setDouble(ENTERED_Z_TAG, player.posZ);
			}
		} else if (event.achievement == AchievementList.potion) {
			NetherAdvancement.BREW_POTION.award(player);
		} else if (event.achievement == AchievementList.field_150963_I/*spawnWither*/) {
			NetherAdvancement.SUMMON_WITHER.award(player);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		if (event.entityLiving instanceof EntityGhast && event.source.getEntity() instanceof EntityPlayer) {
			EntityPlayer player = (EntityPlayer) event.source.getEntity();
			if (event.source.getSourceOfDamage() instanceof EntityLargeFireball) {
				NetherAdvancement.RETURN_TO_SENDER.award(player);
			}
			if (event.entityLiving.worldObj.provider.dimensionId == 0) {
				NetherAdvancement.UNEASY_ALLIANCE.award(player);
			}
		}
	}
}
