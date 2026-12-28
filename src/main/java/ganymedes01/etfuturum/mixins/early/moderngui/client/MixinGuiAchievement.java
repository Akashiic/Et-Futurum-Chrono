package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.advancement.Advancements;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.toast.AdvancementToast;
import ganymedes01.etfuturum.client.gui.toast.Toasts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.stats.Achievement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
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
	 * Slides in from the right side instead of the top. MCP name: {@code updateAchievementWindow}
	 */
	@ModifyVariable(method = "func_146254_a", at = @At("STORE"), ordinal = 0)
	private int slideFromTheSide(int x, @Local(ordinal = 1) double hidden) {
		return ModernGuis.areActive() ? x + (int) (hidden * 160) : x;
	}

	@ModifyVariable(method = "func_146254_a", at = @At("STORE"), ordinal = 1)
	private int stayAtTheTop(int y) {
		ModernGuis.achievementTime = Minecraft.getSystemTime();
		return ModernGuis.areActive() ? 0 : y;
	}

	/**
	 * MCP name: {@code displayAchievement}
	 */
	@Inject(method = "func_146256_a", at = @At("HEAD"), cancellable = true)
	private void showToast(Achievement achievement, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		if (field_146262_n) {
			field_146263_l = 0;
		}
		if (!Advancements.isReplaced(achievement)) {
			Toasts.INSTANCE.add(new AdvancementToast(achievement));
		}
		ci.cancel();
	}
}
