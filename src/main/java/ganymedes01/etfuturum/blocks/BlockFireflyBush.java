package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockFireflyBush extends BlockSpreadingPlant {

	private static final float FIREFLY_CHANCE = 0.7F;
	private static final int MAX_LIGHT_FOR_FIREFLIES = 13;
	private static final int SOUND_CHANCE = 30;

	@SideOnly(Side.CLIENT)
	private IIcon emissiveIcon;

	public BlockFireflyBush() {
		super("firefly_bush", ModSounds.soundBerryBush, false, 16, 13);
		Utils.setLightLevel(this, 2);
		setHasItemTexture();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (random.nextInt(SOUND_CHANCE) == 0 && !isDay(world) && world.getHeightValue(x, z) <= y) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.firefly_bush.idle", 1.0F, 1.0F, false);
		}
		if (random.nextFloat() <= FIREFLY_CHANCE && world.getBlockLightValue(x, y, z) <= MAX_LIGHT_FOR_FIREFLIES) {
			CustomParticles.spawnFirefly(world, x + random.nextDouble() * 10.0D - 5.0D, y + random.nextDouble() * 5.0D, z + random.nextDouble() * 10.0D - 5.0D);
		}
	}

	/**
	 * {@link World#isDaytime()} only works on the server.
	 */
	private static boolean isDay(World world) {
		return world.calculateSkylightSubtracted(1.0F) < 4;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return PlantModels.EMISSIVE_CROSS;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icon == 1 ? emissiveIcon : blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		emissiveIcon = reg.registerIcon(getTextureName() + "_emissive");
	}
}
