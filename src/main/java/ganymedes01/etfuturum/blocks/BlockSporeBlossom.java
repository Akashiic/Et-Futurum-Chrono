package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockSporeBlossom extends BlockHangingPlant {

	private static final int SPORES = 14;
	private static final int SPORE_RANGE = 10;

	@SideOnly(Side.CLIENT)
	private IIcon baseIcon;

	public BlockSporeBlossom() {
		super("spore_blossom", ModSounds.soundSporeBlossom, false, 12, 13);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return world.getBlock(x, y, z).getMaterial() != Material.water && super.canPlaceBlockAt(world, x, y, z);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		CustomParticles.spawnFallingSpore(world, x + random.nextDouble(), y + 0.7D, z + random.nextDouble());
		for (int i = 0; i < SPORES; i++) {
			int sporeX = x + MathHelper.getRandomIntegerInRange(random, -SPORE_RANGE, SPORE_RANGE);
			int sporeY = y - random.nextInt(SPORE_RANGE);
			int sporeZ = z + MathHelper.getRandomIntegerInRange(random, -SPORE_RANGE, SPORE_RANGE);
			if (!world.getBlock(sporeX, sporeY, sporeZ).isNormalCube()) {
				CustomParticles.spawnFloatingSpore(world, sporeX + random.nextDouble(), sporeY + random.nextDouble(), sporeZ + random.nextDouble());
			}
		}
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return PlantModels.SPORE_BLOSSOM;
	}

	@Override
	public QuadModel getItemModel() {
		return PlantModels.SPORE_BLOSSOM;
	}

	@Override
	public double getMaxModelOffset() {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icon == 1 ? baseIcon : blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		baseIcon = reg.registerIcon(getTextureName() + "_base");
	}
}
