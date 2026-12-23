package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntitySculkCatalyst;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockSculkCatalyst extends BaseBlock {
	private static final int BLOOM_META = 1;
	private static final int BLOOM_TICKS = 8;

	private IIcon topIcon, bottomIcon, sideBloomIcon, topBloomIcon;

	public BlockSculkCatalyst() {
		super(Material.ground);
		setNames("sculk_catalyst");
		setHardness(3.0F);
		setResistance(3.0F);
		setBlockSound(ModSounds.soundSculkCatalyst);
		setLightLevel(0.4F);
	}

	public void bloom(World world, int x, int y, int z) {
		world.setBlockMetadataWithNotify(x, y, z, BLOOM_META, 2);
		world.scheduleBlockUpdate(x, y, z, this, BLOOM_TICKS);
		world.addBlockEvent(x, y, z, this, 0, 0); //Particles
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.sculk_catalyst.bloom", 2.0F, 0.6F + world.rand.nextFloat() * 0.4F);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (!world.isRemote && world.getBlockMetadata(x, y, z) == BLOOM_META) {
			world.setBlockMetadataWithNotify(x, y, z, 0, 2);
		}
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
		if (world.isRemote) {
			for (int i = 0; i < 2; i++) {
				CustomParticles.spawnSculkSoul(world, x + 0.5D + world.rand.nextGaussian() * 0.2D, y + 1.15D, z + 0.5D + world.rand.nextGaussian() * 0.2D);
			}
		}
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon(getTextureName() + "_side");
		this.topIcon = reg.registerIcon(getTextureName() + "_top");
		this.bottomIcon = reg.registerIcon(getTextureName() + "_bottom");
		this.sideBloomIcon = reg.registerIcon(getTextureName() + "_side_bloom");
		this.topBloomIcon = reg.registerIcon(getTextureName() + "_top_bloom");
	}

	@Override
	public int getExpDrop(IBlockAccess world, int metadata, int fortune) {
		return 20;
	}

	@Override
	protected boolean canSilkHarvest() {
		return true;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		boolean bloom = meta == BLOOM_META;
		if (side == 1) {
			return bloom ? topBloomIcon : topIcon;
		} else if (side == 0) {
			return bottomIcon;
		} else {
			return bloom ? sideBloomIcon : blockIcon;
		}
	}

	@Override
	public boolean hasTileEntity(int metadata) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int metadata) {
		return new TileEntitySculkCatalyst();
	}
}
