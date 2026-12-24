package ganymedes01.etfuturum.mixins.early.dragon.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.dragon.DragonBrain;
import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A dragon that sits on the ground bends its neck down.
 */
@Mixin(ModelDragon.class)
public class MixinModelDragon {

	@Unique
	private static final int ETFUTURUM$NECK_START = 6;
	@Unique
	private static final float ETFUTURUM$BEND = 7.5F * (float) Math.PI / 180;

	@Shadow
	private ModelRenderer head;

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/boss/EntityDragon;getMovementOffsets(IF)[D"))
	private double[] bendNeck(EntityDragon dragon, int index, float partialTicks, Operation<double[]> original) {
		double[] offsets = original.call(dragon, index, partialTicks);
		int part = ETFUTURUM$NECK_START - 1 - index;
		DragonBrain brain = part >= 0 ? DragonBrain.get(dragon) : null;
		double bend = brain == null ? -1 : brain.getNeckBend(part);
		if (bend >= 0) {
			offsets[1] = original.call(dragon, ETFUTURUM$NECK_START, partialTicks)[1] + bend;
		}
		return offsets;
	}

	@Inject(method = "render", at = @At("HEAD"))
	private void bendHead(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, CallbackInfo ci) {
		DragonBrain brain = DragonBrain.get((EntityDragon) entity);
		head.rotateAngleX = brain == null ? 0 : (float) Math.max(brain.getNeckBend(ETFUTURUM$NECK_START), 0) * ETFUTURUM$BEND;
	}
}
