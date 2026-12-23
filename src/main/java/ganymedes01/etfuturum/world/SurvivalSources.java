package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.tileentities.TileEntityGlowLichen;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import java.util.Random;

/**
 * Temporary ways to get blocks in survival which come from mobs and structures that do not exist yet. Nothing else depends on them,
 * so each one can be removed together with its config option when the real source is added:
 * <ul>
 * <li>Resin: from the creaking</li>
 * <li>Froglights: from frogs that eat magma cubes</li>
 * <li>Sculk catalyst: from the warden and ancient cities</li>
 * <li>Torchflower seeds and pitcher pods: from the sniffer</li>
 * </ul>
 */
public final class SurvivalSources {

	public static final SurvivalSources INSTANCE = new SurvivalSources();

	private static final int FROGLIGHT_TYPES = 3;
	private static final int RESIN_TRIES = 24;

	private SurvivalSources() {
	}

	public static void initLoot() {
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
		if (world.isRemote || !event.recentlyHit || !ModBlocks.FROGLIGHT.isEnabled() || !(event.entity instanceof EntityMagmaCube)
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
}
