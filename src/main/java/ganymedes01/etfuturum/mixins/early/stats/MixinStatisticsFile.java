package ganymedes01.etfuturum.mixins.early.stats;

import net.minecraft.stats.StatisticsFile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(StatisticsFile.class)
public class MixinStatisticsFile {

	/**
	 * The screen of the statistics had old numbers, because the ones that changed were only sent once every 15 seconds.
	 */
	@ModifyConstant(method = "func_150876_a", constant = @Constant(intValue = 300), require = 0)
	private int sendAlways(int ticks) {
		return 0;
	}
}
