package ganymedes01.etfuturum.client.offhand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.skins.ClientSkinOptions;
import ganymedes01.etfuturum.offhand.Offhand;
import ganymedes01.etfuturum.offhand.OffhandState;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Turns the poses of the right arm into those of the left one. That way everything that changes the pose of players works for both hands.
 */
@SideOnly(Side.CLIENT)
public final class OffhandPose {

	private OffhandPose() {
	}

	/**
	 * @param swing The progress of the arm that swings
	 * @return If the off hand does what the pose is about
	 */
	public static boolean isOfOffhand(EntityPlayer player, float swing) {
		if (OffhandRenderer.isInFirstPerson() || !Offhand.isAvailable(player) || Offhand.isSwapped(player)) {
			return false;
		}
		OffhandState state = Offhand.getState(player);
		if (player.isUsingItem()) {
			return state.isUsing();
		}
		return state.isSwinging() && swing > 0 || OffhandRenderer.isChargedCrossbow(Offhand.get(player)) && !OffhandRenderer.isChargedCrossbow(player.getHeldItem());
	}

	/**
	 * @param ofOffhand See {@link #isOfOffhand}
	 * @return If it is the left arm that does it
	 */
	public static boolean isMirrored(EntityPlayer player, boolean ofOffhand) {
		return !OffhandRenderer.isInFirstPerson() && ClientSkinOptions.isLeftHanded(player) != ofOffhand;
	}

	/**
	 * Has to be called before and after the angles are set, and undoes itself.
	 */
	public static void mirror(ModelBiped model) {
		ModelRenderer arm = model.bipedRightArm;
		model.bipedRightArm = model.bipedLeftArm;
		model.bipedLeftArm = arm;
		ModelRenderer leg = model.bipedRightLeg;
		model.bipedRightLeg = model.bipedLeftLeg;
		model.bipedLeftLeg = leg;
		int held = model.heldItemRight;
		model.heldItemRight = model.heldItemLeft;
		model.heldItemLeft = held;
		mirror(model.bipedHead);
		mirror(model.bipedHeadwear);
		mirror(model.bipedBody);
		mirror(model.bipedRightArm);
		mirror(model.bipedLeftArm);
		mirror(model.bipedRightLeg);
		mirror(model.bipedLeftLeg);
	}

	private static void mirror(ModelRenderer part) {
		if (part != null) {
			part.rotationPointX = -part.rotationPointX;
			part.rotateAngleY = -part.rotateAngleY;
			part.rotateAngleZ = -part.rotateAngleZ;
		}
	}
}
