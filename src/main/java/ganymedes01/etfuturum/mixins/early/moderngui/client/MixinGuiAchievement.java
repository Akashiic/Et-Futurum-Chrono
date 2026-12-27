package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.stats.Achievement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GuiAchievement.class)
public class MixinGuiAchievement {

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
	@ModifyConstant(method = "func_146256_a", constant = @Constant(stringValue = "achievement.get"))
	private String changeTitle(String title, @Local(argsOnly = true) Achievement achievement) {
		return !ModernGuis.areActive() ? title : achievement.getSpecial() ? "advancements.toast.challenge" : "advancements.toast.task";
	}
}
