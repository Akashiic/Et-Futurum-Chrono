package ganymedes01.etfuturum.mixins.early.moblayers.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.RenderFireball;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntitySmallFireball;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Fireballs are smaller, and lit from the front like all thrown items.
 */
@Mixin(RenderFireball.class)
public class MixinRenderFireball {

	@Unique
	private static final String DO_RENDER = "doRender(Lnet/minecraft/entity/projectile/EntityFireball;DDDFF)V";

	@ModifyExpressionValue(method = DO_RENDER, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/RenderFireball;field_77002_a:F", opcode = Opcodes.GETFIELD))
	private float etfuturum$getSize(float size, @Local(argsOnly = true) EntityFireball fireball) {
		Class<?> type = fireball.getClass();
		return type == EntityLargeFireball.class || type == EntitySmallFireball.class ? size * 0.75F : size;
	}

	@ModifyArg(method = DO_RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;setNormal(FFF)V"), index = 1)
	private float etfuturum$getNormalY(float y) {
		return 0;
	}

	@ModifyArg(method = DO_RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;setNormal(FFF)V"), index = 2)
	private float etfuturum$getNormalZ(float z) {
		return 1;
	}
}
