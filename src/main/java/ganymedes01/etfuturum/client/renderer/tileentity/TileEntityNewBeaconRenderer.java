package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.tileentities.TileEntityNewBeacon;
import ganymedes01.etfuturum.tileentities.TileEntityNewBeacon.BeamSegment;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import java.util.List;

public class TileEntityNewBeaconRenderer extends TileEntitySpecialRenderer {

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		TileEntityNewBeacon beacon = (TileEntityNewBeacon) tile;
		// Is 0 without a beam. The other values are for the beam of 1.7.10, which appeared slowly.
		if (beacon.func_146002_i() <= 0) {
			return;
		}
		bindTexture(BeaconBeamRenderer.TEXTURE);
		double time = BeaconBeamRenderer.getTime(tile.getWorldObj(), partialTicks);
		List<BeamSegment> segments = beacon.getSegments();
		int start = 0;
		for (int i = 0; i < segments.size(); i++) {
			BeamSegment segment = segments.get(i);
			int height = i == segments.size() - 1 ? BeaconBeamRenderer.ENDLESS : segment.getHeight();
			BeaconBeamRenderer.render(x, y, z, time, start, height, segment.getColor());
			start += segment.getHeight();
		}
	}
}
