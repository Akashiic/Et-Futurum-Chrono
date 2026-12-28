package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityPotentSulfur;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Makes water toxic, and is a geyser if there is something hot below it. The metadata is one of the states.
 */
public class BlockPotentSulfur extends Block {

	/** There is no water above it. */
	public static final int DRY = 0;
	public static final int WET = 1;
	/** A geyser that waits for the next eruption. */
	public static final int DORMANT = 2;
	public static final int ERUPTING = 3;
	/** A geyser that never stops. */
	public static final int CONTINUOUS = 4;

	private static final int GAS_SOUND_CHANCE = 10;

	public BlockPotentSulfur() {
		super(Material.rock);
		this.setHardness(1.5F);
		this.setResistance(10.0F);
		this.setHarvestLevel("pickaxe", 0);
		Utils.setBlockSound(this, ModSounds.soundPotentSulfur);
		this.setBlockName(Utils.getUnlocalisedName("potent_sulfur"));
		this.setBlockTextureName("potent_sulfur");
		this.setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	public static boolean isWaterSource(IBlockAccess world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return (block == Blocks.water || block == Blocks.flowing_water) && world.getBlockMetadata(x, y, z) == 0;
	}

	private static int calculateState(World world, int x, int y, int z, int state) {
		if (!isWaterSource(world, x, y + 1, z)) {
			return DRY;
		}
		Block below = world.getBlock(x, y - 1, z);
		if ((below == Blocks.lava || below == Blocks.flowing_lava) && world.getBlockMetadata(x, y - 1, z) == 0) {
			return CONTINUOUS;
		}
		if (ModBlocks.MAGMA.isEnabled() && below == ModBlocks.MAGMA.get()) {
			return state == ERUPTING ? ERUPTING : DORMANT;
		}
		return WET;
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		updateState(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		updateState(world, x, y, z);
	}

	private void updateState(World world, int x, int y, int z) {
		if (world.isRemote) {
			return;
		}
		int oldState = world.getBlockMetadata(x, y, z);
		int state = calculateState(world, x, y, z, oldState);
		if (state == oldState) {
			return;
		}
		if (state == DORMANT && world.getTileEntity(x, y, z) instanceof TileEntityPotentSulfur potentSulfur) {
			potentSulfur.resetCountdown();
		}
		setState(world, x, y, z, state);
	}

	public void setState(World world, int x, int y, int z, int state) {
		int oldState = world.getBlockMetadata(x, y, z);
		world.setBlockMetadataWithNotify(x, y, z, state, 3);
		if (state == ERUPTING || state == CONTINUOUS) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MODERN_ASSET_VER + (state == CONTINUOUS ? ":block.potent_sulfur.geyser_continuous_eruption" : ":block.potent_sulfur.geyser_eruption"), 1.0F, 1.0F);
			VibrationManager.emit(world, VibrationEvent.BLOCK_ACTIVATE, x, y, z, null, this);
		} else if (state == DORMANT && oldState == ERUPTING) {
			VibrationManager.emit(world, VibrationEvent.BLOCK_DEACTIVATE, x, y, z, null, this);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (world.getBlockMetadata(x, y, z) == DRY || !isWaterSource(world, x, y + 1, z)) {
			return;
		}
		for (int i = 0; i < 2; i++) {
			CustomParticles.spawnSulfurBubble(world, x + random.nextFloat(), y + 1 + random.nextFloat(), z + random.nextFloat());
		}
		if (random.nextInt(GAS_SOUND_CHANCE) == 0) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MODERN_ASSET_VER + ":block.potent_sulfur.noxious_gas", 1.0F, 1.0F, false);
		}
	}

	@Override
	public boolean hasTileEntity(int metadata) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int metadata) {
		return new TileEntityPotentSulfur();
	}

	@Override
	public int damageDropped(int meta) {
		return DRY;
	}

	@Override
	public MapColor getMapColor(int meta) {
		return MapColor.goldColor;
	}
}
