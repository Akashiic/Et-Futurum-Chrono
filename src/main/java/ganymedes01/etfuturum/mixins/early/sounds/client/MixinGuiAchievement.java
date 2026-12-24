package ganymedes01.etfuturum.mixins.early.sounds.client;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.stats.Achievement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiAchievement.class)
public class MixinGuiAchievement {

	/**
	 * The popup shows for 3 seconds, the last ones it spends going away.
	 */
	@Unique
	private static final long etfuturum$TIME_UNTIL_LEAVING = 2400L;

	@Shadow
	private Minecraft field_146259_f; // mc

	/**
	 * When the popup started.
	 */
	@Shadow
	private long field_146263_l;

	@Unique
	private boolean etfuturum$leaving = true;

	/**
	 * MCP name: {@code displayAchievement}
	 */
	@Inject(method = "func_146256_a", at = @At("TAIL"))
	private void playInSound(Achievement achievement, CallbackInfo ci) {
		etfuturum$leaving = false;
		etfuturum$play("toast.in");
		if (achievement.getSpecial()) {
			etfuturum$play("toast.challenge_complete");
		}
	}

	/**
	 * MCP name: {@code updateAchievementWindow}
	 */
	@Inject(method = "func_146254_a", at = @At("HEAD"))
	private void playOutSound(CallbackInfo ci) {
		if (!etfuturum$leaving && Minecraft.getSystemTime() - field_146263_l > etfuturum$TIME_UNTIL_LEAVING) {
			etfuturum$leaving = true;
			etfuturum$play("toast.out");
		}
	}

	@Unique
	private void etfuturum$play(String sound) {
		if (field_146259_f.thePlayer != null) {
			field_146259_f.thePlayer.playSound(Reference.MCAssetVer + ":ui." + sound, 1.0F, 1.0F);
		}
	}
}
