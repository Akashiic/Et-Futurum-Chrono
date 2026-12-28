package ganymedes01.etfuturum.mixins.early.moblayers.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.renderer.entity.PlacedEndCrystalRenderer;
import net.minecraft.client.renderer.entity.RenderDragon;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityEnderCrystal;
import org.lwjgl.opengl.GL11;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderDragon.class)
public class MixinRenderDragon {

	/**
	 * The beam of the newer versions flows to the crystal, and none of its sides has the whole texture on it.
	 */
	@WrapOperation(method = "doRender(Lnet/minecraft/entity/boss/EntityDragon;DDDFF)V", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/boss/EntityDragon;healingEnderCrystal:Lnet/minecraft/entity/item/EntityEnderCrystal;", opcode = Opcodes.GETFIELD, ordinal = 0))
	private EntityEnderCrystal drawBeam(EntityDragon dragon, Operation<EntityEnderCrystal> original, @Local(argsOnly = true, ordinal = 0) double x, @Local(argsOnly = true, ordinal = 1) double y, @Local(argsOnly = true, ordinal = 2) double z, @Local(argsOnly = true, ordinal = 1) float partialTicks) {
		EntityEnderCrystal crystal = original.call(dragon);
		if (crystal != null) {
			double bob = Math.sin((crystal.innerRotation + partialTicks) * 0.2F) / 2 + 0.5D;
			double toX = crystal.posX - dragon.prevPosX - (dragon.posX - dragon.prevPosX) * partialTicks;
			double toY = crystal.posY - 1 + (bob * bob + bob) * 0.2D - dragon.prevPosY - (dragon.posY - dragon.prevPosY) * partialTicks;
			double toZ = crystal.posZ - dragon.prevPosZ - (dragon.posZ - dragon.prevPosZ) * partialTicks;
			GL11.glPushMatrix();
			GL11.glTranslated(x, y + 2, z);
			PlacedEndCrystalRenderer.renderBeam((float) toX, (float) toY, (float) toZ, dragon.ticksExisted + partialTicks);
			GL11.glPopMatrix();
		}
		return null;
	}
}
