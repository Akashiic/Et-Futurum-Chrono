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
 * The End page of the advancements in newer versions, as achievements.
 */
public enum EndAdvancement {

	ROOT(null, 0, 0, () -> new ItemStack(Blocks.end_stone)),
	KILL_DRAGON(ROOT, 2, 0, () -> ModBlocks.DRAGON_HEAD.isEnabled() ? ModBlocks.DRAGON_HEAD.newItemStack() : new ItemStack(Items.skull)),
	DRAGON_EGG(KILL_DRAGON, 4, -3, 0, AdvancementFrame.GOAL, () -> new ItemStack(Blocks.dragon_egg)),
	ENTER_END_GATEWAY(KILL_DRAGON, 4, -1, () -> new ItemStack(Items.ender_pearl)),
	FIND_END_CITY(ENTER_END_GATEWAY, 6, -1, () -> ModBlocks.PURPUR_BLOCK.isEnabled() ? ModBlocks.PURPUR_BLOCK.newItemStack() : new ItemStack(Blocks.end_stone)),
	ELYTRA(FIND_END_CITY, 8, -2, 0, AdvancementFrame.GOAL, () -> ModItems.ELYTRA.isEnabled() ? ModItems.ELYTRA.newItemStack() : new ItemStack(Items.feather)),
	LEVITATE(FIND_END_CITY, 8, 0, 50, AdvancementFrame.CHALLENGE, () -> ModItems.SHULKER_SHELL.isEnabled() ? ModItems.SHULKER_SHELL.newItemStack() : new ItemStack(Items.feather)),
	RESPAWN_DRAGON(KILL_DRAGON, 4, 1, 0, AdvancementFrame.GOAL, () -> ModItems.END_CRYSTAL.isEnabled() ? ModItems.END_CRYSTAL.newItemStack() : new ItemStack(Items.ender_eye)),
	DRAGON_BREATH(KILL_DRAGON, 4, 3, 0, AdvancementFrame.GOAL, () -> ModItems.DRAGON_BREATH.isEnabled() ? ModItems.DRAGON_BREATH.newItemStack() : new ItemStack(Items.glass_bottle));

	private static final EndAdvancement[] VALUES = values();

	private final EndAdvancement parent;
	private final int column;
	private final int row;
	private final int experience;
	private final AdvancementFrame frame;
	private final Supplier<ItemStack> icon;
	/** Null if they are turned off */
	private AdvancementAchievement achievement;

	EndAdvancement(EndAdvancement parent, int column, int row, Supplier<ItemStack> icon) {
		this(parent, column, row, 0, AdvancementFrame.TASK, icon);
	}

	EndAdvancement(EndAdvancement parent, int column, int row, int experience, AdvancementFrame frame, Supplier<ItemStack> icon) {
		this.parent = parent;
		this.column = column;
		this.row = row;
		this.experience = experience;
		this.frame = frame;
		this.icon = icon;
	}

	/**
	 * Has to be called once, after all blocks and items are registered.
	 */
	public static void register() {
		Achievement[] achievements = new Achievement[VALUES.length];
		for (EndAdvancement advancement : VALUES) {
			advancement.achievement = new AdvancementAchievement("end." + advancement.getName(), advancement.column, advancement.row, advancement.icon.get(),
					advancement.parent == null ? null : advancement.parent.achievement, advancement.frame, false, false, advancement.experience);
			achievements[advancement.ordinal()] = advancement.achievement.achievement;
		}
		AchievementPage.registerAchievementPage(new AchievementPage("The End", achievements));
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
	public static EndAdvancement byName(String name) {
		for (EndAdvancement advancement : VALUES) {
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
}
