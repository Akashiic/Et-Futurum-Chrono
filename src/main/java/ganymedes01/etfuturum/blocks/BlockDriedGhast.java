package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.client.model.quad.MobBlockModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.NamedParticles;
import ganymedes01.etfuturum.entities.HatchedMob;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Gets wet in water until a ghastling wakes up. The metadata is the direction, plus 4 for each step of hydration.
 */
public class BlockDriedGhast extends BlockQuadModel {

	private static final float[][] BOX = {{3, 0, 3, 13, 10, 13}};
	private static final int HYDRATION_STEP = 4;
	private static final int MAX_HYDRATION = 3;
	private static final int HYDRATION_TIME = 5000;
	private static final int AMBIENT_SOUND_CHANCE = 40;
	private static final int PARTICLE_CHANCE = 6;

	public BlockDriedGhast() {
		super(Material.clay, "dried_ghast", getTextures());
		setHardness(0);
		setBlockSound(ModSounds.soundDriedGhast);
	}

	private static String[] getTextures() {
		String[] sides = {"bottom", "top", "north", "south", "west", "east", "tentacles"};
		String[] textures = new String[(MAX_HYDRATION + 1) * sides.length];
		for (int i = 0; i < textures.length; i++) {
			textures[i] = "dried_ghast_hydration_" + i / sides.length + "_" + sides[i % sides.length];
		}
		return textures;
	}

	private static int getHydration(int meta) {
		return meta / HYDRATION_STEP;
	}

	private static void playSound(World world, int x, int y, int z, String name) {
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.dried_ghast." + name, 1, 1);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getFacingTowards(placer), 3);
		if (CompatWater.isSubmerged(world, x, y, z)) {
			playSound(world, x, y, z, "place_in_water");
			if (placer instanceof EntityPlayer player) {
				OverworldAdvancement.PLACE_DRIED_GHAST_IN_WATER.award(player);
			}
		}
	}

	/**
	 * The water can be added a bit later than the block, so it always starts.
	 */
	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		world.scheduleBlockUpdate(x, y, z, this, HYDRATION_TIME);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (CompatWater.isSubmerged(world, x, y, z) || getHydration(world.getBlockMetadata(x, y, z)) > 0) {
			world.scheduleBlockUpdate(x, y, z, this, HYDRATION_TIME); //Does nothing if there already is one
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		int meta = world.getBlockMetadata(x, y, z);
		int hydration = getHydration(meta);
		if (CompatWater.isSubmerged(world, x, y, z)) {
			if (hydration < MAX_HYDRATION) {
				playSound(world, x, y, z, "transition");
				world.setBlockMetadataWithNotify(x, y, z, meta + HYDRATION_STEP, 2);
			} else if (HatchedMob.HAPPY_GHAST.isAvailable()) {
				world.setBlockToAir(x, y, z);
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":entity.ghastling.spawn", 1, 1);
				HatchedMob.HAPPY_GHAST.spawn(world, x + 0.5D, y, z + 0.5D, (meta & 3) * 90 + 180);
				return;
			}
		} else if (hydration > 0) {
			world.setBlockMetadataWithNotify(x, y, z, meta - HYDRATION_STEP, 2);
		} else {
			return;
		}
		world.scheduleBlockUpdate(x, y, z, this, HYDRATION_TIME);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		boolean water = CompatWater.isSubmerged(world, x, y, z);
		if (random.nextInt(AMBIENT_SOUND_CHANCE) == 0 && (water || isSoulBlock(world.getBlock(x, y - 1, z)))) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.dried_ghast." + (water ? "ambient_water" : "ambient"), 1, 1, false);
		}
		if (random.nextInt(PARTICLE_CHANCE) == 0) {
			if (water) {
				world.spawnParticle("happyVillager", x + 0.5D + (random.nextFloat() * 2 - 1) / 3, y + 0.9D, z + 0.5D + (random.nextFloat() * 2 - 1) / 3, 0, random.nextFloat(), 0);
			} else {
				world.spawnParticle(NamedParticles.WHITE_SMOKE, x + 0.5D, y + 0.5D, z + 0.5D, 0, 0.02D, 0);
			}
		}
	}

	private static boolean isSoulBlock(Block block) {
		return block == Blocks.soul_sand || block == ModBlocks.SOUL_SOIL.get();
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOX;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return MobBlockModels.DRIED_GHAST[getHydration(meta)][meta & 3];
	}

	@Override
	public QuadModel getItemModel() {
		return MobBlockModels.DRIED_GHAST[0][0];
	}
}
