package ganymedes01.etfuturum.client.renderer.block;

import net.minecraft.util.IIcon;

/**
 * {@link net.minecraft.client.renderer.IconFlipped} does not work in this direction.
 */
public final class UpsideDownIcon implements IIcon {

	private final IIcon icon;

	public UpsideDownIcon(IIcon icon) {
		this.icon = icon;
	}

	@Override
	public int getIconWidth() {
		return icon.getIconWidth();
	}

	@Override
	public int getIconHeight() {
		return icon.getIconHeight();
	}

	@Override
	public float getMinU() {
		return icon.getMinU();
	}

	@Override
	public float getMaxU() {
		return icon.getMaxU();
	}

	@Override
	public float getInterpolatedU(double u) {
		return icon.getInterpolatedU(u);
	}

	@Override
	public float getMinV() {
		return icon.getMaxV();
	}

	@Override
	public float getMaxV() {
		return icon.getMinV();
	}

	@Override
	public float getInterpolatedV(double v) {
		return icon.getInterpolatedV(16 - v);
	}

	@Override
	public String getIconName() {
		return icon.getIconName();
	}
}
