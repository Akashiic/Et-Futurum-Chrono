package ganymedes01.etfuturum.mixins.early.advancements.client;

import ganymedes01.etfuturum.advancement.Advancements;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.stats.Achievement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiAchievement.class)
public class MixinGuiAchievement {

	/** When the popup started */
	@Shadow
	private long field_146263_l;
	/** If it tells how to open the inventory, which stays until the next popup */
	@Shadow
	private boolean field_146262_n;

	/**
	 * MCP name: {@code displayAchievement}
	 */
	@Inject(method = "func_146256_a", at = @At("HEAD"), cancellable = true)
	private void hideReplaced(Achievement achievement, CallbackInfo ci) {
		if (Advancements.isReplaced(achievement)) {
			if (field_146262_n) {
				field_146263_l = 0;
			}
			ci.cancel();
		}
	}
}
