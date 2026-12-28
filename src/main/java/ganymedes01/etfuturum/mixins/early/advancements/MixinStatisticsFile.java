package ganymedes01.etfuturum.mixins.early.advancements;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.advancement.Advancements;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatisticsFile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(StatisticsFile.class)
public class MixinStatisticsFile {

	/**
	 * MCP names: {@code unlockAchievement} and {@code isAnnouncingPlayerAchievements}
	 */
	@ModifyExpressionValue(method = "func_150873_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;func_147136_ar()Z"), require = 0)
	private boolean hideReplaced(boolean announces, @Local(argsOnly = true) StatBase stat) {
		return announces && !Advancements.isReplaced(stat);
	}

	@ModifyConstant(method = "func_150873_a", constant = @Constant(stringValue = "chat.type.achievement"), require = 0)
	private String changeMessage(String message, @Local(argsOnly = true) StatBase stat) {
		return stat instanceof Achievement achievement && Advancements.isModern(stat) ? "chat.type.advancement." + Advancements.getFrame(achievement).getName() : message;
	}
}
