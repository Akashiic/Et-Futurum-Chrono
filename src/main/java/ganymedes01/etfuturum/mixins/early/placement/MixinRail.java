package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.block.BlockRailBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockRailBase.Rail.class)
public class MixinRail {

	@Shadow
	private World field_150660_b;
	@Shadow
	private int field_150661_c;
	@Shadow
	private int field_150658_d;
	@Shadow
	private int field_150659_e;
	/** If the rail can't have curves */
	@Shadow
	@Final
	private boolean field_150656_f;

	/**
	 * Rails without others next to them, and straight ones at crossings, keep the direction in which they were placed.
	 */
	@Inject(method = "func_150655_a", at = @At(value = "CONSTANT", args = "intValue=-1", ordinal = 0))
	private void etfuturum$keepDirection(boolean powered, boolean first, CallbackInfo ci,
										 @Local(ordinal = 2) LocalBooleanRef north, @Local(ordinal = 3) LocalBooleanRef south,
										 @Local(ordinal = 4) LocalBooleanRef west, @Local(ordinal = 5) LocalBooleanRef east) {
		boolean northOrSouth = north.get() || south.get();
		boolean westOrEast = west.get() || east.get();
		if (northOrSouth != westOrEast || northOrSouth && !field_150656_f) {
			return;
		}
		int shape = field_150660_b.getBlockMetadata(field_150661_c, field_150658_d, field_150659_e) & (field_150656_f ? 7 : 15);
		if (shape < 1 || shape > 3) { //The ones from north to south and the curves
			west.set(false);
			east.set(false);
		} else {
			north.set(false);
			south.set(false);
			west.set(true);
		}
	}
}
