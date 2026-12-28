package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockPitcherPlant extends BlockTallPlant {

	@SideOnly(Side.CLIENT)
	private IIcon topIcon;

	public BlockPitcherPlant() {
		super("pitcher_plant", ModSounds.soundCrops);
	}

	@Override
	public PlantOffset getModelOffset() {
		return PlantOffset.HORIZONTAL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return isUpper(world.getBlockMetadata(x, y, z)) ? PlantModels.PITCHER_PLANT_UPPER : PlantModels.PITCHER_PLANT_LOWER;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return isUpper(meta) ? topIcon : blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return getTextureName();
	}

	/**
	 * The full grown crop has the same textures as the plant.
	 */
	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		blockIcon = reg.registerIcon("pitcher_crop_bottom_stage_4");
		topIcon = reg.registerIcon("pitcher_crop_top_stage_4");
	}
}
