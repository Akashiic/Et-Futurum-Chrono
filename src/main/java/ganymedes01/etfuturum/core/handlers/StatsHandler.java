package ganymedes01.etfuturum.core.handlers;

import com.google.common.collect.Iterables;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatCrafting;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The statistics that 1.7.10 doesn't have: how many of each item were picked up and dropped, and the mobs of mods, which only had statistics
 * if they used the spawn eggs of the game.
 */
public final class StatsHandler {

	public static final StatsHandler INSTANCE = new StatsHandler();

	private final Map<Item, StatBase> pickedUp = new IdentityHashMap<>();
	private final Map<Item, StatBase> dropped = new IdentityHashMap<>();
	private final Map<Class<?>, MobStats> mobs = new LinkedHashMap<>();

	private StatsHandler() {
	}

	/**
	 * After all of the mods have registered what they have. The statistics use names, so they don't depend on the numbers of the items in a world.
	 */
	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
		for (Item item : Iterables.filter(Item.itemRegistry, Item.class)) {
			String name = Item.itemRegistry.getNameForObject(item);
			if (name != null) {
				pickedUp.put(item, createItemStat("stat.pickupItem.", "stat_type.minecraft.picked_up", item, name));
				dropped.put(item, createItemStat("stat.dropItem.", "stat_type.minecraft.dropped", item, name));
			}
		}
		//Newer versions show them in the order of their names
		List<Map.Entry<Class<? extends Entity>, String>> entries = new ArrayList<>(EntityList.classToStringMapping.entrySet());
		entries.sort(Comparator.comparing(entry -> entry.getValue().substring(entry.getValue().indexOf('.') + 1).toLowerCase(Locale.ROOT)));
		for (Map.Entry<Class<? extends Entity>, String> entry : entries) {
			Class<?> type = entry.getKey();
			if (EntityLiving.class.isAssignableFrom(type) && !Modifier.isAbstract(type.getModifiers())) {
				mobs.put(type, new MobStats(entry.getValue()));
			}
		}
	}

	/**
	 * The game finds the statistics of a mob by the number of its egg, which only its own mobs have.
	 */
	private MobStats getMissingStats(Entity entity) {
		return entity == null || EntityList.entityEggs.containsKey(EntityList.getEntityID(entity)) ? null : mobs.get(entity.getClass());
	}

	private static StatBase createItemStat(String id, String text, Item item, String name) {
		StatBase stat = StatList.func_151177_a(id + name);
		return stat == null ? new StatCrafting(id + name, new ChatComponentTranslation(text), item).registerStat() : stat;
	}

	/**
	 * Two statistics with the same name stop the game.
	 */
	private static StatBase createMobStat(String id, String text, String name) {
		StatBase stat = StatList.func_151177_a(id + name);
		return stat == null ? new StatBase(id + name, new ChatComponentTranslation(text, new ChatComponentTranslation("entity." + name + ".name"))).registerStat() : stat;
	}

	public StatBase getPickedUp(Item item) {
		return pickedUp.get(item);
	}

	public StatBase getDropped(Item item) {
		return dropped.get(item);
	}

	public Iterable<MobStats> getMobs() {
		return mobs.values();
	}

	private static void add(EntityPlayer player, StatBase stat, int count) {
		if (stat != null && count > 0 && !player.worldObj.isRemote) {
			player.addStat(stat, count);
		}
	}

	/**
	 * @param count How many there were before they went to the inventory
	 */
	public void onPickUp(EntityPlayer player, ItemStack stack, int count) {
		if (stack != null) {
			add(player, pickedUp.get(stack.getItem()), count);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onToss(ItemTossEvent event) {
		ItemStack stack = event.entityItem.getEntityItem();
		if (stack != null) {
			add(event.player, dropped.get(stack.getItem()), stack.stackSize);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		Entity killer = event.source.getEntity();
		if (killer instanceof EntityPlayer) {
			MobStats stats = getMissingStats(event.entityLiving);
			if (stats != null) {
				add((EntityPlayer) killer, stats.killed, 1);
			}
		}
		if (event.entityLiving instanceof EntityPlayer) {
			//The one that gets the points, who can be another than the one that hit last
			EntityLivingBase winner = event.entityLiving.func_94060_bK();
			MobStats stats = getMissingStats(winner);
			if (stats != null) {
				add((EntityPlayer) event.entityLiving, stats.killedBy, 1);
			}
		}
	}

	public static final class MobStats {

		/** Without the part of the language files */
		public final String name;
		public final StatBase killed;
		public final StatBase killedBy;

		private MobStats(String name) {
			this.name = name;
			killed = createMobStat("stat.killEntity.", "stat.entityKill", name);
			killedBy = createMobStat("stat.entityKilledBy.", "stat.entityKilledBy", name);
		}
	}
}
