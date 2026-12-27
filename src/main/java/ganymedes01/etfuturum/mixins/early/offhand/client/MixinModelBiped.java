package ganymedes01.etfuturum.mixins.early.offhand.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.client.offhand.OffhandPose;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ModelBiped.class)
public class MixinModelBiped extends ModelBase {

	/** Half of the way that both legs take, so that they stay where they are in the mirror image. */
	@Unique
	private static final float ETFUTURUM$HALF_SWING = (float) Math.PI / 0.6662F;

	@WrapMethod(method = "setRotationAngles")
	private void mirrorPose(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, Operation<Void> original) {
		if (!(entity instanceof EntityPlayer player) || !OffhandPose.isMirrored(player, onGround)) {
			original.call(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
			return;
		}
		ModelBiped model = (ModelBiped) (Object) this;
		OffhandPose.mirror(model);
		try {
			Offhand.run(player, () -> original.call(limbSwing + ETFUTURUM$HALF_SWING, limbSwingAmount, age, -headYaw, headPitch, scale, entity));
		} finally {
			OffhandPose.mirror(model);
		}
	}
}
