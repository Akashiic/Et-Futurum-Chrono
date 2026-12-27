package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.items.ItemBannerPattern;
import ganymedes01.etfuturum.items.ItemNautilusArmor;
import ganymedes01.etfuturum.items.ItemPotterySherd;
import ganymedes01.etfuturum.items.ItemSmithingTemplate;
import ganymedes01.etfuturum.tileentities.TileEntityGlowLichen;
import ganymedes01.etfuturum.trim.TrimPattern;
import ganymedes01.etfuturum.world.generate.structure.WorldGenShipwreck;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Temporary ways to get blocks in survival which come from mobs and structures that do not exist yet. Nothing else depends on them,
 * so each one can be removed together with its config option when the real source is added:
 * <ul>
 * <li>Resin: from the creaking</li>
 * <li>Froglights: from frogs that eat magma cubes, so only if frogs are disabled</li>
 * <li>Sculk catalyst: from the warden and ancient cities</li>
 * <li>Sniffer eggs: from the suspicious sand of warm ocean ruins</li>
 * <li>Torchflower seeds and pitcher pods: from the sniffer, once its eggs can be found</li>
 * <li>Pottery sherds: from archaeology</li>
 * <li>Bells: from the new villages</li>
 * <li>Heavy cores: from trial chambers</li>
 * <li>Piglin heads: from piglins, so only if piglins are disabled</li>
 * <li>Heart of the sea: from buried treasure</li>
 * <li>Nautilus armor: from buried treasure and ocean ruins</li>
 * <li>Smithing templates and banner patterns: from ancient cities, bastions, end cities, mansions, outposts, trail ruins, trial chambers and
 * cartographers</li>
 * <li>Echo shards: from ancient cities</li>
 * </ul>
 */
public final class SurvivalSources {

	public static final SurvivalSources INSTANCE = new SurvivalSources();

	private static final int FROGLIGHT_TYPES = 3;
	private static final int RESIN_TRIES = 24;

	private SurvivalSources() {
	}

	public static void initLoot() {
		initFurnitureLoot();
		initSeaLoot();
		initTemplateLoot();
		if (ModItems.ECHO_SHARD.isEnabled()) {
			addLoot(ModItems.ECHO_SHARD.newItemStack(), 3, ConfigWorld.echoShardChestWeight, ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.STRONGHOLD_CORRIDOR, ChestGenHooks.STRONGHOLD_CROSSING);
		}
		if (ModBlocks.SCULK_CATALYST.isEnabled()) {
			addLoot(ModBlocks.SCULK_CATALYST.newItemStack(), 1, ConfigWorld.sculkCatalystChestWeight, ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.STRONGHOLD_CORRIDOR, ChestGenHooks.STRONGHOLD_CROSSING);
		}
		if (ModBlocks.TORCHFLOWER.isEnabled()) {
			addLoot(ModItems.TORCHFLOWER_SEEDS.newItemStack(), 3, ConfigWorld.ancientSeedChestWeight, ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.PYRAMID_JUNGLE_CHEST, ChestGenHooks.PYRAMID_DESERT_CHEST);
		}
		if (ModBlocks.PITCHER_PLANT.isEnabled()) {
			addLoot(ModItems.PITCHER_POD.newItemStack(), 3, ConfigWorld.ancientSeedChestWeight, ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.PYRAMID_JUNGLE_CHEST, ChestGenHooks.PYRAMID_DESERT_CHEST);
		}
	}

	private static void initSeaLoot() {
		if (ModBlocks.SNIFFER_EGG.isEnabled()) {
			addLoot(ModBlocks.SNIFFER_EGG.newItemStack(), 1, ConfigWorld.snifferEggChestWeight, WorldGenShipwreck.SHIPWRECK_TREASURE, ChestGenHooks.PYRAMID_DESERT_CHEST);
		}
		if (ModItems.HEART_OF_THE_SEA.isEnabled()) {
			addLoot(ModItems.HEART_OF_THE_SEA.newItemStack(), 1, ConfigWorld.heartOfTheSeaChestWeight, WorldGenShipwreck.SHIPWRECK_TREASURE, ChestGenHooks.DUNGEON_CHEST);
		}
		if (ModItems.NAUTILUS_ARMOR.isEnabled() && ConfigWorld.nautilusArmorChestWeight > 0) {
			int weight = ConfigWorld.nautilusArmorChestWeight;
			addNautilusArmor(ItemNautilusArmor.Tier.COPPER, weight);
			addNautilusArmor(ItemNautilusArmor.Tier.IRON, (weight + 1) / 2);
			addNautilusArmor(ItemNautilusArmor.Tier.GOLDEN, (weight + 3) / 4);
			addNautilusArmor(ItemNautilusArmor.Tier.DIAMOND, (weight + 9) / 10);
		}
	}

	private static void initTemplateLoot() {
		if (ModItems.SMITHING_TEMPLATE.isEnabled()) {
			addLoot(ModItems.SMITHING_TEMPLATE.newItemStack(), 1, ConfigWorld.netheriteTemplateChestWeight, EtFuturum.NETHER_FORTRESS);
		}
		if (ConfigWorld.smithingTemplateChestWeight <= 0) {
			return;
		}
		List<ItemStack> overworld = new ArrayList<>();
		List<ItemStack> nether = new ArrayList<>();
		if (ModItems.SMITHING_TEMPLATE.isEnabled()) {
			for (TrimPattern pattern : new TrimPattern[]{TrimPattern.SENTRY, TrimPattern.VEX, TrimPattern.WARD, TrimPattern.SILENCE, TrimPattern.SPIRE,
					TrimPattern.WAYFINDER, TrimPattern.RAISER, TrimPattern.SHAPER, TrimPattern.HOST, TrimPattern.BOLT, TrimPattern.FLOW}) {
				overworld.add(ItemSmithingTemplate.newStack(pattern, 1));
			}
			nether.add(ItemSmithingTemplate.newStack(TrimPattern.SNOUT, 1));
		}
		if (ModItems.BANNER_PATTERN.isEnabled()) {
			for (ItemBannerPattern.Type type : new ItemBannerPattern.Type[]{ItemBannerPattern.Type.GLOBE, ItemBannerPattern.Type.FLOW, ItemBannerPattern.Type.GUSTER}) {
				overworld.add(ModItems.BANNER_PATTERN.newItemStack(1, type.ordinal()));
			}
			nether.add(ModItems.BANNER_PATTERN.newItemStack(1, ItemBannerPattern.Type.PIGLIN.ordinal()));
		}
		if (!overworld.isEmpty()) {
			for (String chest : new String[]{ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.MINESHAFT_CORRIDOR, ChestGenHooks.STRONGHOLD_CROSSING}) {
				ChestGenHooks.addItem(chest, new RandomContent(overworld, ConfigWorld.smithingTemplateChestWeight));
			}
			ChestGenHooks.addItem(EtFuturum.NETHER_FORTRESS, new RandomContent(nether, ConfigWorld.smithingTemplateChestWeight));
		}
	}

	private static void addNautilusArmor(ItemNautilusArmor.Tier tier, int weight) {
		addLoot(ModItems.NAUTILUS_ARMOR.newItemStack(1, tier.ordinal()), 1, weight, WorldGenShipwreck.SHIPWRECK_TREASURE);
	}

	private static void initFurnitureLoot() {
		if (ModBlocks.BELL.isEnabled()) {
			addLoot(ModBlocks.BELL.newItemStack(), 1, ConfigWorld.bellChestWeight, ChestGenHooks.VILLAGE_BLACKSMITH);
		}
		if (ModBlocks.HEAVY_CORE.isEnabled()) {
			addLoot(ModBlocks.HEAVY_CORE.newItemStack(), 1, ConfigWorld.heavyCoreChestWeight, ChestGenHooks.STRONGHOLD_CORRIDOR, ChestGenHooks.STRONGHOLD_CROSSING, ChestGenHooks.STRONGHOLD_LIBRARY);
		}
		if (ModItems.POTTERY_SHERD.isEnabled() && ConfigWorld.potterySherdChestWeight > 0) {
			for (String chest : new String[]{ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.PYRAMID_JUNGLE_CHEST, ChestGenHooks.PYRAMID_DESERT_CHEST}) {
				ChestGenHooks.addItem(chest, new RandomSherd(ConfigWorld.potterySherdChestWeight));
			}
		}
	}

	private static void addLoot(ItemStack stack, int maxCount, int weight, String... chests) {
		if (weight > 0) {
			for (String chest : chests) {
				ChestGenHooks.addItem(chest, new WeightedRandomChestContent(stack.copy(), 1, maxCount, weight));
			}
		}
	}

	@SubscribeEvent
	public void onLivingDrops(LivingDropsEvent event) {
		World world = event.entity.worldObj;
		if (world.isRemote || ConfigEntities.enableFrogs || !event.recentlyHit || !ModBlocks.FROGLIGHT.isEnabled() || !(event.entity instanceof EntityMagmaCube)
				|| ((EntityMagmaCube) event.entity).getSlimeSize() != 1 || !world.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
			return;
		}
		if (world.rand.nextInt(100) < ConfigWorld.magmaCubeFroglightChance) {
			ItemStack froglight = ModBlocks.FROGLIGHT.newItemStack(1, world.rand.nextInt(FROGLIGHT_TYPES));
			event.drops.add(new EntityItem(world, event.entity.posX, event.entity.posY, event.entity.posZ, froglight));
		}
	}

	/**
	 * Puts resin on the trunk of a pale oak that has grown from saplings.
	 */
	public static void growResin(World world, Random rand, int x, int y, int z) {
		if (!ConfigWorld.paleOakResin || !ModBlocks.RESIN_CLUMP.isEnabled()) {
			return;
		}
		for (int i = 0; i < RESIN_TRIES; i++) {
			ForgeDirection direction = HorizontalFacing.getDirection(rand.nextInt(4));
			//The trunk is two blocks wide
			int logX = x + rand.nextInt(2);
			int logY = y + rand.nextInt(6);
			int logZ = z + rand.nextInt(2);
			int resinX = logX + direction.offsetX;
			int resinZ = logZ + direction.offsetZ;
			if (world.getBlock(logX, logY, logZ) == ModBlocks.PALE_OAK_LOG.get() && world.isAirBlock(resinX, logY, resinZ)) {
				world.setBlock(resinX, logY, resinZ, ModBlocks.RESIN_CLUMP.get(), 0, 3);
				if (world.getTileEntity(resinX, logY, resinZ) instanceof TileEntityGlowLichen resin) {
					resin.setSideMap(1 << direction.getOpposite().ordinal());
				}
			}
		}
	}

	private static class RandomContent extends WeightedRandomChestContent {

		private final List<ItemStack> stacks;

		private RandomContent(List<ItemStack> stacks, int weight) {
			super(stacks.get(0), 1, 1, weight);
			this.stacks = stacks;
		}

		@Override
		protected ItemStack[] generateChestContent(Random random, IInventory inventory) {
			return new ItemStack[]{stacks.get(random.nextInt(stacks.size())).copy()};
		}
	}

	private static class RandomSherd extends WeightedRandomChestContent {

		private RandomSherd(int weight) {
			super(ModItems.POTTERY_SHERD.newItemStack(), 1, 1, weight);
		}

		@Override
		protected ItemStack[] generateChestContent(Random random, IInventory inventory) {
			return new ItemStack[]{ModItems.POTTERY_SHERD.newItemStack(1, random.nextInt(ItemPotterySherd.PATTERNS.length))};
		}
	}
}
