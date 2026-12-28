package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Can drip into cauldrons, and grows if there is water above the block it hangs from.
 */
public class BlockPointedDripstone extends BaseSpeleothem {

	private static final int MAX_GROWTH_LENGTH = 7;
	private static final int MAX_DRIP_LENGTH = 11;
	private static final float WATER_TRANSFER_CHANCE = 0.17578125F;
	private static final float LAVA_TRANSFER_CHANCE = 0.05859375F;

	private static final int WATER_COLOR = 0xFF334DFF;
	private static final int LAVA_COLOR = 0xFFFF5A1E;

	public BlockPointedDripstone() {
		super(Material.rock, "pointed_dripstone", ModSounds.soundPointedDripstone);
		this.setHardness(1.5F);
		this.setResistance(3F);
		this.setHarvestLevel("pickaxe", 0);
	}

	@Override
	protected Block getBlockToGrowOn() {
		return ModBlocks.DRIPSTONE_BLOCK.get();
	}

	@Override
	protected int getMaxGrowthLength() {
		return MAX_GROWTH_LENGTH;
	}

	@Override
	public String getLandingSound() {
		return Reference.MCAssetVer + ":block.pointed_dripstone.land";
	}

	@Override
	protected boolean canGrow(World world, int x, int y, int z) {
		return super.canGrow(world, x, y, z) && getFluid(world, x, y + 2, z) == Material.water;
	}

	@Override
	protected void updateStalactite(World world, int x, int y, int z, Random random) {
		transferFluid(world, x, y, z, random.nextFloat());
		super.updateStalactite(world, x, y, z, random);
	}

	/**
	 * @return The material of the fluid if there is a source block at the position, otherwise null. Mud counts as water.
	 */
	private static Material getFluid(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block == ModBlocks.MUD.get()) {
			return world.provider.isHellWorld ? null : Material.water;
		}
		if ((block.getMaterial() == Material.water || block.getMaterial() == Material.lava) && world.getBlockMetadata(x, y, z) == 0) {
			return block.getMaterial();
		}
		return null;
	}

	private void transferFluid(World world, int x, int y, int z, float chance) {
		Material fluid = getFluid(world, x, y + 2, z);
		if (fluid == null || chance >= (fluid == Material.water ? WATER_TRANSFER_CHANCE : LAVA_TRANSFER_CHANCE)) {
			return;
		}
		int tipY = findTip(world, x, y, z, MAX_DRIP_LENGTH);
		if (tipY == NO_TIP) {
			return;
		}
		if (world.getBlock(x, y + 2, z) == ModBlocks.MUD.get()) {
			world.setBlock(x, y + 2, z, Blocks.clay);
			return;
		}
		for (int cauldronY = tipY - 1; cauldronY > tipY - MAX_DRIP_LENGTH && cauldronY >= CompatBelowCore.getMinY(world); cauldronY--) {
			if (world.getBlock(x, cauldronY, z) == Blocks.cauldron) {
				fillCauldron(world, x, cauldronY, z, fluid);
				return;
			}
			if (!canDripThrough(world, x, cauldronY, z)) {
				return;
			}
		}
	}

	private void fillCauldron(World world, int x, int y, int z, Material fluid) {
		int level = world.getBlockMetadata(x, y, z);
		String sound;
		if (fluid == Material.water && level < 3) {
			Blocks.cauldron.func_150024_a/*setWaterLevel*/(world, x, y, z, level + 1);
			sound = ":block.pointed_dripstone.drip_water_into_cauldron";
		} else if (fluid == Material.lava && level == 0 && ModBlocks.LAVA_CAULDRON.isEnabled()) {
			world.setBlock(x, y, z, ModBlocks.LAVA_CAULDRON.get());
			sound = ":block.pointed_dripstone.drip_lava_into_cauldron";
		} else {
			return;
		}
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + sound, 1.0F, 1.0F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (!isUnmergedTip(world, x, y, z, true)) {
			return;
		}
		float chance = random.nextFloat();
		if (chance > 0.12F) {
			return;
		}
		int root = y;
		for (int i = 0; i < MAX_DRIP_LENGTH && isSpeleothem(world, x, root, z, true); i++) {
			root++;
		}
		Material fluid = getFluid(world, x, root + 1, z);
		if (fluid != null || chance < 0.02F) {
			boolean lava = fluid == null ? world.provider.isHellWorld : fluid == Material.lava;
			CustomParticles.spawnDrippingParticleWithSound(world, x + 0.5D + PlantOffset.SPELEOTHEM.getX(x, z), y + 0.25D, z + 0.5D + PlantOffset.SPELEOTHEM.getZ(x, z),
					Reference.MCAssetVer + (lava ? ":block.pointed_dripstone.drip_lava" : ":block.pointed_dripstone.drip_water"), lava ? LAVA_COLOR : WATER_COLOR, !lava);
		}
	}

	@Override
	public void onFallenUpon(World world, int x, int y, int z, Entity entity, float distance) {
		hurtFallenEntity(world, x, y, z, entity, distance);
	}
}
