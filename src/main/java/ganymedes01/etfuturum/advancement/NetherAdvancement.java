package ganymedes01.etfuturum.advancement;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatisticsFile;
import net.minecraftforge.common.AchievementPage;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.AchievementEvent;

import java.util.Collections;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * The Nether page of the advancements in newer versions, as achievements. Unlike other achievements these don't need the one before them.
 */
public enum NetherAdvancement {

	ROOT(null, 0, 8, () -> block(ModBlocks.RED_NETHERBRICK, new ItemStack(Blocks.nether_brick))),
	RETURN_TO_SENDER(ROOT, 2, 0, 50, true, () -> new ItemStack(Items.fire_charge)),
	UNEASY_ALLIANCE(RETURN_TO_SENDER, 4, 0, 100, true, () -> new ItemStack(Items.ghast_tear)),
	FIND_BASTION(ROOT, 2, 2, () -> block(ModBlocks.BLACKSTONE, 2, new ItemStack(Blocks.nether_brick))),
	LOOT_BASTION(FIND_BASTION, 4, 2, () -> new ItemStack(Blocks.chest)),
	OBTAIN_ANCIENT_DEBRIS(ROOT, 2, 4, () -> block(ModBlocks.ANCIENT_DEBRIS, new ItemStack(Blocks.netherrack))),
	NETHERITE_ARMOR(OBTAIN_ANCIENT_DEBRIS, 4, 4, 100, true, () -> item(ModItems.NETHERITE_CHESTPLATE, new ItemStack(Items.diamond_chestplate))),
	FAST_TRAVEL(ROOT, 2, 6, 100, true, () -> new ItemStack(Items.map)),
	FIND_FORTRESS(ROOT, 2, 8, () -> new ItemStack(Blocks.nether_brick)),
	GET_WITHER_SKULL(FIND_FORTRESS, 4, 8, () -> new ItemStack(Items.skull, 1, 1)),
	SUMMON_WITHER(GET_WITHER_SKULL, 6, 8, () -> new ItemStack(Items.nether_star)),
	CREATE_BEACON(SUMMON_WITHER, 8, 8, () -> new ItemStack(Blocks.beacon)),
	CREATE_FULL_BEACON(CREATE_BEACON, 10, 8, 0, true, () -> new ItemStack(Blocks.beacon)),
	OBTAIN_BLAZE_ROD(FIND_FORTRESS, 4, 10, () -> new ItemStack(Items.blaze_rod)),
	BREW_POTION(OBTAIN_BLAZE_ROD, 6, 10, () -> new ItemStack(Items.potionitem)),
	ALL_POTIONS(BREW_POTION, 8, 10, 100, true, () -> new ItemStack(Items.milk_bucket)),
	ALL_EFFECTS(ALL_POTIONS, 10, 10, 1000, true, () -> new ItemStack(Items.bucket)),
	OBTAIN_CRYING_OBSIDIAN(ROOT, 2, 12, () -> block(ModBlocks.CRYING_OBSIDIAN, new ItemStack(Blocks.obsidian))),
	CHARGE_RESPAWN_ANCHOR(OBTAIN_CRYING_OBSIDIAN, 4, 12, () -> block(ModBlocks.RESPAWN_ANCHOR, new ItemStack(Blocks.glowstone))),
	DISTRACT_PIGLIN(ROOT, 2, 14, () -> new ItemStack(Items.gold_ingot)),
	RIDE_STRIDER(ROOT, 2, 16, () -> item(ModItems.WARPED_FUNGUS_ON_A_STICK, new ItemStack(Items.saddle))),
	EXPLORE_NETHER(RIDE_STRIDER, 4, 16, 500, true, () -> item(ModItems.NETHERITE_BOOTS, new ItemStack(Items.diamond_boots))),
	RIDE_STRIDER_IN_OVERWORLD_LAVA(RIDE_STRIDER, 4, 18, () -> item(ModItems.WARPED_FUNGUS_ON_A_STICK, new ItemStack(Items.saddle)));

	private static final int CENTER_ROW = 8;
	private static final NetherAdvancement[] VALUES = values();

	private final NetherAdvancement parent;
	private final int column;
	private final int row;
	private final int experience;
	private final boolean challenge;
	private final Supplier<ItemStack> icon;
	/** Null if they are turned off */
	private Achievement achievement;

	NetherAdvancement(NetherAdvancement parent, int column, int row, Supplier<ItemStack> icon) {
		this(parent, column, row, 0, false, icon);
	}

	NetherAdvancement(NetherAdvancement parent, int column, int row, int experience, boolean challenge, Supplier<ItemStack> icon) {
		this.parent = parent;
		this.column = column;
		this.row = row;
		this.experience = experience;
		this.challenge = challenge;
		this.icon = icon;
	}

	private static ItemStack block(ModBlocks block, ItemStack fallback) {
		return block(block, 0, fallback);
	}

	private static ItemStack block(ModBlocks block, int meta, ItemStack fallback) {
		return block.isEnabled() ? block.newItemStack(1, meta) : fallback;
	}

	private static ItemStack item(ModItems item, ItemStack fallback) {
		return item.isEnabled() ? item.newItemStack() : fallback;
	}

	/**
	 * Has to be called once, after all blocks and items are registered.
	 */
	public static void register() {
		Achievement[] achievements = new Achievement[VALUES.length];
		for (NetherAdvancement advancement : VALUES) {
			achievements[advancement.ordinal()] = advancement.createAchievement();
		}
		AchievementPage.registerAchievementPage(new AchievementPage("Nether", achievements));
	}

	private Achievement createAchievement() {
		String name = "etfuturum.nether." + getName();
		achievement = new Achievement("achievement." + name, name, column, row - CENTER_ROW, icon.get(), parent == null ? null : parent.achievement);
		if (parent == null) {
			achievement.initIndependentStat();
		}
		if (challenge) {
			achievement.setSpecial();
		}
		return achievement.registerStat();
	}

	/**
	 * @return The name in newer versions, without the page
	 */
	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	/**
	 * @return Null if there is none with this name
	 */
	public static NetherAdvancement byName(String name) {
		for (NetherAdvancement advancement : VALUES) {
			if (advancement.getName().equals(name)) {
				return advancement;
			}
		}
		return null;
	}

	/**
	 * @return If the player could still get it
	 */
	public boolean isMissing(EntityPlayerMP player) {
		return achievement != null && !player.func_147099_x/*getStatFile*/().hasAchievementUnlocked(achievement);
	}

	/**
	 * Does nothing on the client, for fake players and if the player already has it.
	 */
	public void award(EntityPlayer player) {
		if (!(player instanceof EntityPlayerMP) || player instanceof FakePlayer || ((EntityPlayerMP) player).playerNetServerHandler == null) {
			return;
		}
		EntityPlayerMP playerMP = (EntityPlayerMP) player;
		if (!isMissing(playerMP) || MinecraftForge.EVENT_BUS.post(new AchievementEvent(player, achievement))) {
			return;
		}
		StatisticsFile stats = playerMP.func_147099_x/*getStatFile*/();
		if (this == ROOT) {
			//Nobody gets told about this one. There is only a message if the value was 0 before, on the client as well.
			stats.func_150873_a/*unlockAchievement*/(player, achievement, -1);
			playerMP.playerNetServerHandler.sendPacket(new S37PacketStatistics(Collections.singletonMap(achievement, -1)));
		}
		//EntityPlayerMP.addStat would refuse it without the one before
		stats.func_150873_a/*unlockAchievement*/(player, achievement, 1);
		stats.func_150876_a/*sendStats*/(playerMP);
		if (experience > 0) {
			player.addExperience(experience);
		}
	}
}
