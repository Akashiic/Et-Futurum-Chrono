package ganymedes01.etfuturum.mixins.early.dyecolors.client;

import ganymedes01.etfuturum.lib.ModernDyeColors;
import net.minecraft.client.renderer.entity.RenderSheep;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderSheep.class)
public class MixinRenderSheep {

	@Redirect(method = "shouldRenderPass(Lnet/minecraft/entity/passive/EntitySheep;IF)I", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/passive/EntitySheep;fleeceColorTable:[[F", opcode = Opcodes.GETSTATIC))
	private float[][] etfuturum$useSheepColors() {
		return ModernDyeColors.getSheepColors();
	}
}
