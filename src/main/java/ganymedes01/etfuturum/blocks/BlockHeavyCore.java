package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;

public class BlockHeavyCore extends BlockQuadModel {

	private static final float[][] BOXES = {{4, 0, 4, 12, 8, 12}};

	public BlockHeavyCore() {
		super(MaterialNotSolid.METAL, "heavy_core", "heavy_core");
		setHardness(10.0F);
		setResistance(2000.0F);
		setHarvestLevel("pickaxe", 0);
		setBlockSound(ModSounds.soundHeavyCore);
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOXES;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return FurnitureModels.HEAVY_CORE;
	}

	@Override
	public QuadModel getItemModel() {
		return FurnitureModels.HEAVY_CORE;
	}
}
