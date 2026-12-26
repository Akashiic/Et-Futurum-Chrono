package ganymedes01.etfuturum.mixins.early.advancements;

import ganymedes01.etfuturum.advancement.NetherAdvancement;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityBeacon.class)
public abstract class MixinTileEntityBeacon extends TileEntity {

	@Shadow
	private int levels;
	@Unique
	private int etfuturum$previousLevels;

	@Inject(method = "func_146003_y", at = @At("HEAD"))
	private void rememberLevels(CallbackInfo ci) {
		etfuturum$previousLevels = levels;
	}

	/**
	 * Vanilla only does this for the highest level.
	 */
	@Inject(method = "func_146003_y", at = @At("TAIL"))
	private void awardFirstLevel(CallbackInfo ci) {
		if (!worldObj.isRemote && levels > etfuturum$previousLevels) {
			AxisAlignedBB box = AxisAlignedBB.getBoundingBox(xCoord, yCoord - 4, zCoord, xCoord, yCoord, zCoord).expand(10, 5, 10);
			for (Object player : worldObj.getEntitiesWithinAABB(EntityPlayer.class, box)) {
				NetherAdvancement.CREATE_BEACON.award((EntityPlayer) player);
				if (levels == 4) {
					NetherAdvancement.CREATE_FULL_BEACON.award((EntityPlayer) player);
				}
			}
		}
	}
}
