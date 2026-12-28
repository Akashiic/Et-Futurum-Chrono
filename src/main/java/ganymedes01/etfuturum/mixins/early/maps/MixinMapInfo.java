package ganymedes01.etfuturum.mixins.early.maps;

import ganymedes01.etfuturum.ducks.IMapColumns;
import net.minecraft.world.storage.MapData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MapData.MapInfo.class)
public class MixinMapInfo implements IMapColumns {

	@Shadow
	public int[] field_76209_b; // First changed row of each column
	@Shadow
	public int[] field_76210_c; // Last changed row of each column

	@Unique
	private int etfuturum$column;

	@Override
	public byte[] etfuturum$getNextColumn(byte[] colors) {
		for (int i = 0; i < field_76209_b.length; i++) {
			int column = etfuturum$column++ & field_76209_b.length - 1;
			int first = field_76209_b[column];
			if (first >= 0) {
				int rows = field_76210_c[column] - first + 1;
				byte[] message = new byte[rows + 3];
				message[1] = (byte) column;
				message[2] = (byte) first;
				for (int row = 0; row < rows; row++) {
					message[row + 3] = colors[(first + row) * field_76209_b.length + column];
				}
				field_76209_b[column] = -1;
				field_76210_c[column] = -1;
				return message;
			}
		}
		return null;
	}
}
