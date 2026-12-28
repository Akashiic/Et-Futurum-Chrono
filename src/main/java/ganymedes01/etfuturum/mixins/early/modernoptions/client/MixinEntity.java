package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.options.ModernOption;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class MixinEntity {

	/** In chunks, with more or less than that entities are seen from another distance */
	@Unique
	private static final float ETFUTURUM$RENDER_DISTANCE = 8;

	@ModifyExpressionValue(method = "isInRangeToRenderDist", at = @At(value = "CONSTANT", args = "doubleValue=64.0D"))
	private double etfuturum$scaleDistance(double distance) {
		float scale = MathHelper.clamp_float(Minecraft.getMinecraft().gameSettings.renderDistanceChunks / ETFUTURUM$RENDER_DISTANCE, 1, 2.5F);
		return distance * scale * ModernOption.ENTITY_DISTANCE.getFactor();
	}
}
