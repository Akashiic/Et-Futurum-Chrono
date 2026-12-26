package ganymedes01.etfuturum.compat.netherlicious;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Changes the saved data of mobs, item entities and tile entities before they are created.
 */
public final class LegacyEntities {

	private static final String PREFIX = "netherlicious.";
	private static final int NBT_COMPOUND = 10;
	private static final int NBT_STRING = 8;
	private static final int BABY_AGE = -24000;

	private static final Map<String, String> TILES = ImmutableMap.<String, String>builder()
			.put("barrelCrimson", Utils.getUnlocalisedName("barrel")).put("barrelWarped", Utils.getUnlocalisedName("barrel")).put("barrelFoxfire", Utils.getUnlocalisedName("barrel"))
			.put("chestCrimson", "Chest").put("chestWarped", "Chest").put("chestFoxfire", "Chest")
			.put("signCrimson", Utils.getUnlocalisedName("sign")).put("signWarped", Utils.getUnlocalisedName("sign")).put("signFoxfire", Utils.getUnlocalisedName("sign"))
			.put("blackstoneFurnace", "Furnace").put("netherBeacon", "Beacon").build();
	/** Chains don't have one any more. */
	private static final Set<String> REMOVED_TILES = ImmutableSet.of("tileEntityChain", "tileEntityChainPowered", "tileEntityChainGold", "tileEntityChainPoweredGold",
			"tileEntityChainEfrine", "tileEntityChainPoweredEfrine");
	private static final Set<Integer> BEACON_EFFECTS = ImmutableSet.of(Potion.moveSpeed.id, Potion.digSpeed.id, Potion.resistance.id, Potion.jump.id, Potion.damageBoost.id,
			Potion.regeneration.id);

	private static final String PIGLIN = "Piglin";
	private static final String STRIDER = "Strider";
	private static final Map<String, String> MOBS = ImmutableMap.of(PIGLIN, Utils.getUnlocalisedName("piglin"), "Hoglin", Utils.getUnlocalisedName("hoglin"),
			"Zoglin", Utils.getUnlocalisedName("zoglin"), STRIDER, Utils.getUnlocalisedName("strider"), "ZombiePiglin", "PigZombie");
	private static final Set<String> ITEM_ENTITIES = ImmutableSet.of("FireproofItemEntity", "BlastproofItemEntity");
	/** What spawners make instead of the mobs that don't exist in newer versions. */
	private static final Map<String, String> SPAWNER_MOBS = ImmutableMap.<String, String>builder()
			.put("BlazeKnight", "Blaze").put("Ember", "Blaze").put("EmberSoul", "Blaze").put("EmberFoxfire", "Blaze").put("EmberShadow", "Blaze")
			.put("Skull", "Skeleton").put("SkullWither", "Skeleton").build();
	private static final String OTHER_SPAWNER_MOB = "LavaSlime";

	/** Everything else is about how the old mobs worked. The new ones start with the values of a new mob. */
	private static final Set<String> KEPT_TAGS = ImmutableSet.of("Pos", "Motion", "Rotation", "FallDistance", "Fire", "Air", "OnGround", "Dimension", "Invulnerable", "PortalCooldown",
			"UUIDMost", "UUIDLeast", "CustomName", "CustomNameVisible", "Equipment", "DropChances", "Leashed", "Leash", "ForgeData", "ActiveEffects", "Riding");
	private static final String[] KEPT_PLUGIN_TAGS = {"Bukkit.", "Spigot.", "WorldUUID"};
	private static final String REMOVED_PLUGIN_TAG = "Bukkit.MaxHealth";

	/** What was carried by mobs that can't carry it any more. The world can't take new entities while a chunk is loaded. */
	private static final List<Drop> DROPS = new ArrayList<>();

	private LegacyEntities() {
	}

	private static final class Drop {
		private final World world;
		private final double x;
		private final double y;
		private final double z;
		private final ItemStack stack;

		private Drop(World world, NBTTagList position, ItemStack stack) {
			this.world = world;
			x = position.func_150309_d/*getDouble*/(0);
			y = position.func_150309_d/*getDouble*/(1);
			z = position.func_150309_d/*getDouble*/(2);
			this.stack = stack;
		}
	}

	/**
	 * @return false if the tile entity should not be created
	 */
	public static boolean convertTile(NBTTagCompound nbt) {
		if (!NetherliciousMigration.isResolved()) {
			return true;
		}
		String id = nbt.getString("id");
		if (REMOVED_TILES.contains(id)) {
			return false;
		}
		String newId = TILES.get(id);
		if (newId != null) {
			nbt.setString("id", newId);
			if (id.equals("netherBeacon")) {
				removeInvalidEffect(nbt, "Primary");
				removeInvalidEffect(nbt, "Secondary");
			}
		}
		convertSpawner(nbt);
		return true;
	}

	private static void removeInvalidEffect(NBTTagCompound nbt, String name) {
		if (!BEACON_EFFECTS.contains(nbt.getInteger(name))) {
			nbt.setInteger(name, 0);
		}
	}

	/**
	 * Works for spawners, minecarts with one and everything else that saves them the same way.
	 */
	private static void convertSpawner(NBTTagCompound nbt) {
		if (nbt.hasKey("EntityId", NBT_STRING)) {
			nbt.setString("EntityId", convertSpawnerMob(nbt.getString("EntityId")));
		}
		if (nbt.hasKey("SpawnPotentials")) {
			NBTTagList potentials = nbt.getTagList("SpawnPotentials", NBT_COMPOUND);
			for (int i = 0; i < potentials.tagCount(); i++) {
				NBTTagCompound potential = potentials.getCompoundTagAt(i);
				potential.setString("Type", convertSpawnerMob(potential.getString("Type")));
			}
		}
	}

	private static String convertSpawnerMob(String id) {
		if (!id.startsWith(PREFIX)) {
			return id;
		}
		String name = id.substring(PREFIX.length());
		String mob = MOBS.get(name);
		return mob != null ? mob : SPAWNER_MOBS.getOrDefault(name, OTHER_SPAWNER_MOB);
	}

	/**
	 * @return The name of the same mob in this mod, for the ones that are created without saved data
	 */
	public static String convertName(String id) {
		if (id == null || !id.startsWith(PREFIX) || !NetherliciousMigration.isResolved()) {
			return id;
		}
		return MOBS.getOrDefault(id.substring(PREFIX.length()), id);
	}

	/**
	 * @return false if the mob doesn't exist any more
	 */
	public static boolean convertEntity(NBTTagCompound nbt, World world) {
		if (!NetherliciousMigration.isResolved()) {
			return true;
		}
		convertSpawner(nbt);
		String id = nbt.getString("id");
		while (id.startsWith(PREFIX)) {
			String name = id.substring(PREFIX.length());
			if (ITEM_ENTITIES.contains(name)) {
				nbt.setString("id", "Item");
				return true;
			}
			String mob = MOBS.get(name);
			if (mob != null) {
				convertMob(nbt, name, mob, world);
				return true;
			}
			if (nbt.hasKey("CustomName", NBT_STRING) && !nbt.getString("CustomName").isEmpty()) {
				Logger.warn("Removed " + id + " named " + nbt.getString("CustomName") + " at " + nbt.getTagList("Pos", 6) + ", because it doesn't exist any more");
			}
			if (!nbt.hasKey("Riding", NBT_COMPOUND)) {
				return false;
			}
			//Only the rider is gone.
			NBTTagCompound mount = nbt.getCompoundTag("Riding");
			clear(nbt);
			copy(mount, nbt);
			id = nbt.getString("id");
		}
		return true;
	}

	@SuppressWarnings("unchecked")
	private static void clear(NBTTagCompound nbt) {
		for (String key : new ArrayList<>((Set<String>) nbt.func_150296_c/*getKeySet*/())) {
			nbt.removeTag(key);
		}
	}

	@SuppressWarnings("unchecked")
	private static void copy(NBTTagCompound from, NBTTagCompound to) {
		for (String key : (Set<String>) from.func_150296_c/*getKeySet*/()) {
			to.setTag(key, from.getTag(key));
		}
	}

	private static boolean isKept(String tag) {
		if (KEPT_TAGS.contains(tag)) {
			return true;
		}
		for (String prefix : KEPT_PLUGIN_TAGS) {
			if (tag.startsWith(prefix)) {
				return !tag.equals(REMOVED_PLUGIN_TAG);
			}
		}
		return false;
	}

	@SuppressWarnings("unchecked")
	private static void convertMob(NBTTagCompound nbt, String name, String newId, World world) {
		NBTTagCompound old = (NBTTagCompound) nbt.copy();
		for (String key : (Set<String>) old.func_150296_c/*getKeySet*/()) {
			if (!isKept(key)) {
				nbt.removeTag(key);
			}
		}
		nbt.setString("id", newId);

		boolean baby = old.getBoolean("IsBaby") || old.getInteger("Age") < 0;
		nbt.setBoolean("IsBaby", baby);
		nbt.setInteger("Age", baby ? Math.max(old.getInteger("Age") < 0 ? old.getInteger("Age") : BABY_AGE, BABY_AGE) : 0);

		boolean saddled = false;
		if (name.equals(STRIDER)) {
			saddled = old.hasKey("SaddleItem", NBT_COMPOUND) || old.getBoolean("Saddle");
			nbt.setBoolean("Saddle", saddled);
			dropCargo(old, world);
			nbt.removeTag("Equipment");
			nbt.removeTag("DropChances");
		} else if (name.equals(PIGLIN)) {
			convertWeapon(nbt);
		}
		//The old ones never became zombies. The ones that already live somewhere else should stay what they are.
		nbt.setBoolean("IsImmuneToZombification", !world.provider.isHellWorld);
		if (saddled || old.getBoolean("Leashed") || old.getBoolean("Tame") || !old.getString("CustomName").isEmpty()) {
			nbt.setBoolean("PersistenceRequired", true);
		}
	}

	private static void dropCargo(NBTTagCompound strider, World world) {
		NBTTagList position = strider.getTagList("Pos", 6);
		NBTTagList cargo = strider.getTagList("Items", NBT_COMPOUND);
		for (int i = 0; i < cargo.tagCount(); i++) {
			drop(world, position, ItemStack.loadItemStackFromNBT(cargo.getCompoundTagAt(i)));
		}
		drop(world, position, ItemStack.loadItemStackFromNBT(strider.getCompoundTag("ArmorItem")));
		if (strider.getBoolean("ChestedHorse")) {
			drop(world, position, new ItemStack(Blocks.chest));
		}
	}

	private static void drop(World world, NBTTagList position, ItemStack stack) {
		if (stack != null) {
			synchronized (DROPS) {
				DROPS.add(new Drop(world, position, stack));
			}
		}
	}

	static void dropItems(World world) {
		synchronized (DROPS) {
			for (Iterator<Drop> iterator = DROPS.iterator(); iterator.hasNext(); ) {
				Drop drop = iterator.next();
				if (drop.world == world) {
					iterator.remove();
					world.spawnEntityInWorld(new EntityItem(world, drop.x, drop.y, drop.z, drop.stack));
				}
			}
		}
	}

	/**
	 * The old piglins had bows. The new ones only know how to use crossbows and swords.
	 */
	private static void convertWeapon(NBTTagCompound nbt) {
		NBTTagList equipment = nbt.getTagList("Equipment", NBT_COMPOUND);
		if (equipment.tagCount() == 0) {
			return;
		}
		ItemStack held = ItemStack.loadItemStackFromNBT(equipment.getCompoundTagAt(0));
		if (held != null && held.getItem() == Items.bow) {
			Item weapon = ModItems.CROSSBOW.isEnabled() ? ModItems.CROSSBOW.get() : Items.golden_sword;
			NBTBase saved = new ItemStack(weapon).writeToNBT(new NBTTagCompound());
			equipment.func_150304_a/*set*/(0, saved);
		}
	}
}
