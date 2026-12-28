package ganymedes01.etfuturum.blocks;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

/**
 * For blocks that stop entities, but can't hold signs, banners, cakes and paintings and don't turn the farmland below them into dirt.
 */
public class MaterialNotSolid extends Material {

	public static final Material CORAL = new MaterialNotSolid(MapColor.foliageColor).setNoPushMobility();
	public static final Material METAL = new MaterialNotSolid(MapColor.ironColor).setRequiresTool();
	public static final Material CRYSTAL = new MaterialNotSolid(MapColor.airColor).seeThrough();
	public static final Material POWDER_SNOW = new MaterialNotSolid(MapColor.snowColor).setRequiresTool();

	private boolean seeThrough;

	private MaterialNotSolid(MapColor color) {
		super(color);
	}

	private Material seeThrough() {
		seeThrough = true;
		return this;
	}

	@Override
	public boolean isSolid() {
		return false;
	}

	@Override
	public boolean isOpaque() {
		return !seeThrough && super.isOpaque();
	}

	@Override
	protected Material setNoPushMobility() {
		return super.setNoPushMobility();
	}

	@Override
	protected Material setRequiresTool() {
		return super.setRequiresTool();
	}
}
