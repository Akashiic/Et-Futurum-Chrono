package ganymedes01.etfuturum.advancement;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraftforge.common.AchievementPage;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * The Nether page of the advancements in newer versions, as achievements.
 */
public enum NetherAdvancement {

	ROOT(null, 0, 8, () -> block(ModBlocks.RED_NETHERBRICK, new ItemStack(Blocks.nether_brick))),
	RETURN_TO_SENDER(ROOT, 2, 0, 50, AdvancementFrame.CHALLENGE, () -> new ItemStack(Items.fire_charge)),
	UNEASY_ALLIANCE(RETURN_TO_SENDER, 4, 0, 100, AdvancementFrame.CHALLENGE, () -> new ItemStack(Items.ghast_tear)),
	FIND_BASTION(ROOT, 2, 2, () -> block(ModBlocks.BLACKSTONE, 2, new ItemStack(Blocks.nether_brick))),
	LOOT_BASTION(FIND_BASTION, 4, 2, () -> new ItemStack(Blocks.chest)),
	OBTAIN_ANCIENT_DEBRIS(ROOT, 2, 4, () -> block(ModBlocks.ANCIENT_DEBRIS, new ItemStack(Blocks.netherrack))),
	NETHERITE_ARMOR(OBTAIN_ANCIENT_DEBRIS, 4, 4, 100, AdvancementFrame.CHALLENGE, () -> item(ModItems.NETHERITE_CHESTPLATE, new ItemStack(Items.diamond_chestplate))),
	FAST_TRAVEL(ROOT, 2, 6, 100, AdvancementFrame.CHALLENGE, () -> new ItemStack(Items.map)),
	FIND_FORTRESS(ROOT, 2, 8, () -> new ItemStack(Blocks.nether_brick)),
	GET_WITHER_SKULL(FIND_FORTRESS, 4, 8, () -> new ItemStack(Items.skull, 1, 1)),
	SUMMON_WITHER(GET_WITHER_SKULL, 6, 8, () -> new ItemStack(Items.nether_star)),
	CREATE_BEACON(SUMMON_WITHER, 8, 8, () -> new ItemStack(Blocks.beacon)),
	CREATE_FULL_BEACON(CREATE_BEACON, 10, 8, 0, AdvancementFrame.GOAL, () -> new ItemStack(Blocks.beacon)),
	OBTAIN_BLAZE_ROD(FIND_FORTRESS, 4, 10, () -> new ItemStack(Items.blaze_rod)),
	BREW_POTION(OBTAIN_BLAZE_ROD, 6, 10, () -> new ItemStack(Items.potionitem)),
	ALL_POTIONS(BREW_POTION, 8, 10, 100, AdvancementFrame.CHALLENGE, () -> new ItemStack(Items.milk_bucket)),
	ALL_EFFECTS(ALL_POTIONS, 10, 10, 1000, AdvancementFrame.CHALLENGE, () -> new ItemStack(Items.bucket)),
	OBTAIN_CRYING_OBSIDIAN(ROOT, 2, 12, () -> block(ModBlocks.CRYING_OBSIDIAN, new ItemStack(Blocks.obsidian))),
	CHARGE_RESPAWN_ANCHOR(OBTAIN_CRYING_OBSIDIAN, 4, 12, () -> block(ModBlocks.RESPAWN_ANCHOR, new ItemStack(Blocks.glowstone))),
	DISTRACT_PIGLIN(ROOT, 2, 14, () -> new ItemStack(Items.gold_ingot)),
	RIDE_STRIDER(ROOT, 2, 16, () -> item(ModItems.WARPED_FUNGUS_ON_A_STICK, new ItemStack(Items.saddle))),
	EXPLORE_NETHER(RIDE_STRIDER, 4, 16, 500, AdvancementFrame.CHALLENGE, () -> item(ModItems.NETHERITE_BOOTS, new ItemStack(Items.diamond_boots))),
	RIDE_STRIDER_IN_OVERWORLD_LAVA(RIDE_STRIDER, 4, 18, () -> item(ModItems.WARPED_FUNGUS_ON_A_STICK, new ItemStack(Items.saddle)));

	private static final int CENTER_ROW = 8;
	private static final NetherAdvancement[] VALUES = values();

	private final NetherAdvancement parent;
	private final int column;
	private final int row;
	private final int experience;
	private final AdvancementFrame frame;
	private final Supplier<ItemStack> icon;
	/** Null if they are turned off */
	private AdvancementAchievement achievement;

	NetherAdvancement(NetherAdvancement parent, int column, int row, Supplier<ItemStack> icon) {
		this(parent, column, row, 0, AdvancementFrame.TASK, icon);
	}

	NetherAdvancement(NetherAdvancement parent, int column, int row, int experience, AdvancementFrame frame, Supplier<ItemStack> icon) {
		this.parent = parent;
		this.column = column;
		this.row = row;
		this.experience = experience;
		this.frame = frame;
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
			advancement.achievement = new AdvancementAchievement("nether." + advancement.getName(), advancement.column, advancement.row - CENTER_ROW, advancement.icon.get(),
					advancement.parent == null ? null : advancement.parent.achievement, advancement.frame, advancement == ALL_EFFECTS, advancement == EXPLORE_NETHER, advancement.experience);
			achievements[advancement.ordinal()] = advancement.achievement.achievement;
		}
		AchievementPage.registerAchievementPage(new AchievementPage("Nether", achievements));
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
		return achievement != null && achievement.isMissing(player);
	}

	/**
	 * Does nothing on the client, for fake players and if the player already has it.
	 */
	public void award(EntityPlayer player) {
		if (achievement != null) {
			achievement.award(player);
		}
	}

	void setProgress(EntityPlayer player, int done, int steps) {
		if (achievement != null) {
			achievement.setProgress(player, done, steps);
		}
	}
}
