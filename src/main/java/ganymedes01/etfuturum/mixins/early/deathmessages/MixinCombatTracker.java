package ganymedes01.etfuturum.mixins.early.deathmessages;

import ganymedes01.etfuturum.blocks.BlockScaffolding;
import ganymedes01.etfuturum.blocks.BlockTwistingVines;
import ganymedes01.etfuturum.blocks.BlockWeepingVines;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockVine;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.CombatTracker;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CombatTracker.class)
public class MixinCombatTracker {

	@Shadow
	@Final
	private EntityLivingBase fighter;

	@Shadow
	private String field_94551_f/*fallSuffix*/;

	@Inject(method = "func_94545_a", at = @At("TAIL"))
	private void etfuturum$rememberClimbed(CallbackInfo ci) {
		if (field_94551_f == null && fighter.isOnLadder()) {
			field_94551_f = etfuturum$getName(fighter.worldObj.getBlock(MathHelper.floor_double(fighter.posX), MathHelper.floor_double(fighter.boundingBox.minY), MathHelper.floor_double(fighter.posZ)));
		}
	}

	@Unique
	private static String etfuturum$getName(Block block) {
		if (block instanceof BlockTrapDoor) {
			return "ladder";
		}
		if (block instanceof BlockVine) {
			return "vines";
		}
		if (block instanceof BlockWeepingVines) {
			return "weeping_vines";
		}
		if (block instanceof BlockTwistingVines) {
			return "twisting_vines";
		}
		return block instanceof BlockScaffolding ? "scaffolding" : "other_climbable";
	}
}
