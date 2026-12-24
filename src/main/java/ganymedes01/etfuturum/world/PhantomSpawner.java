package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.entities.EntityPhantom;
import ganymedes01.etfuturum.gamerule.DoInsomnia;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.world.WorldEvent;

import java.util.Random;

/**
 * Counts for how long players have not slept, and spawns phantoms above those for whom it was more than three days.
 */
public class PhantomSpawner {

	public static final PhantomSpawner INSTANCE = new PhantomSpawner();

	private static final int OVERWORLD = 0;
	private static final int TICKS_PER_SECOND = 20;
	private static final int TIME_WITHOUT_SLEEP = 72000;
	private static final int MIN_DARKNESS = 5;

	private int timeToSpawn;

	private PhantomSpawner() {
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event) {
		DoInsomnia.registerGamerule(event.world);
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		EntityPlayer player = event.player;
		if (event.phase == TickEvent.Phase.END && !player.worldObj.isRemote && player.isEntityAlive() && !(player instanceof FakePlayer)) {
			EtFuturumPlayer data = EtFuturumPlayer.get(player);
			data.setTimeSinceRest(player.isPlayerSleeping() ? 0 : data.getTimeSinceRest() + 1);
		}
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		World world = event.world;
		if (event.phase != TickEvent.Phase.END || world.isRemote || world.provider.dimensionId != OVERWORLD || world.difficultySetting == EnumDifficulty.PEACEFUL
				|| !world.getGameRules().getGameRuleBooleanValue("doMobSpawning") || !DoInsomnia.isEnabled(world) || --timeToSpawn > 0) {
			return;
		}
		timeToSpawn += (60 + world.rand.nextInt(60)) * TICKS_PER_SECOND;
		spawn(world);
	}

	/**
	 * Tries it once for each player.
	 */
	public void spawn(World world) {
		if (world.skylightSubtracted < MIN_DARKNESS) {
			return;
		}
		for (Object entity : world.playerEntities) {
			EntityPlayer player = (EntityPlayer) entity;
			if (!(player instanceof FakePlayer) && !SpectatorMode.isSpectator(player)) {
				spawn(world, player);
			}
		}
	}

	private void spawn(World world, EntityPlayer player) {
		Random random = world.rand;
		int x = MathHelper.floor_double(player.posX);
		int y = MathHelper.floor_double(player.boundingBox.minY);
		int z = MathHelper.floor_double(player.posZ);
		if (y < world.provider.getAverageGroundLevel() || !world.canBlockSeeTheSky(x, y, z) || getDifficulty(world, x, z) <= random.nextFloat() * 3
				|| random.nextInt(Math.max(EtFuturumPlayer.get(player).getTimeSinceRest(), 1)) < TIME_WITHOUT_SLEEP) {
			return;
		}
		x += random.nextInt(21) - 10;
		y += 20 + random.nextInt(15);
		z += random.nextInt(21) - 10;
		Block block = world.getBlock(x, y, z);
		if (!world.blockExists(x, 0, z) || block.isNormalCube() || block.getMaterial().isLiquid()) {
			return;
		}
		for (int i = random.nextInt(world.difficultySetting.getDifficultyId() + 1); i >= 0; i--) {
			EntityPhantom phantom = new EntityPhantom(world);
			phantom.setLocationAndAngles(x + 0.5D, y, z + 0.5D, 0, 0);
			if (ForgeEventFactory.canEntitySpawn(phantom, world, x, y, z) != Event.Result.DENY && !ForgeEventFactory.doSpecialSpawn(phantom, world, x, y, z)) {
				phantom.onSpawnWithEgg(null);
				world.spawnEntityInWorld(phantom);
			}
		}
	}

	/**
	 * The regional difficulty of newer versions.
	 */
	private static float getDifficulty(World world, int x, int z) {
		boolean hard = world.difficultySetting == EnumDifficulty.HARD;
		float age = MathHelper.clamp_float((world.getTotalWorldTime() - 72000L) / 1440000F, 0, 1) * 0.25F;
		float local = MathHelper.clamp_float(world.getChunkFromBlockCoords(x, z).inhabitedTime / 3600000F, 0, 1) * (hard ? 1 : 0.75F)
				+ MathHelper.clamp_float(world.getCurrentMoonPhaseFactor() * 0.25F, 0, age);
		if (world.difficultySetting == EnumDifficulty.EASY) {
			local *= 0.5F;
		}
		return world.difficultySetting.getDifficultyId() * (0.75F + age + local);
	}
}
