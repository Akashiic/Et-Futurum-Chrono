package ganymedes01.etfuturum.mixins.early.dispensers;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Fire charges start in the middle of the block, also to the east and the west, and are fast at once.
 */
@Mixin(targets = "net.minecraft.init.Bootstrap$8")
public class MixinFireChargeDispense {

	@ModifyExpressionValue(method = "dispenseStack", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockDispenser;func_149939_a(Lnet/minecraft/dispenser/IBlockSource;)Lnet/minecraft/dispenser/IPosition;"))
	private IPosition etfuturum$startInMiddle(IPosition position, IBlockSource source, ItemStack stack) {
		//The game uses this for the height too
		float offset = BlockDispenser.func_149937_b/*getFacing*/(source.getBlockMetadata()).getFrontOffsetX() * 0.3F;
		return new PositionImpl(position.getX(), position.getY() - offset, position.getZ());
	}

	@WrapOperation(method = "dispenseStack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
	private boolean etfuturum$startFast(World world, Entity entity, Operation<Boolean> original) {
		if (!(entity instanceof EntitySmallFireball fireball)) {
			return original.call(world, entity);
		}
		double length = Math.sqrt(fireball.accelerationX * fireball.accelerationX + fireball.accelerationY * fireball.accelerationY + fireball.accelerationZ * fireball.accelerationZ);
		if (length > 0) {
			fireball.motionX = fireball.accelerationX / length;
			fireball.motionY = fireball.accelerationY / length;
			fireball.motionZ = fireball.accelerationZ / length;
		}
		boolean spawned = original.call(world, entity);
		if (spawned && world instanceof WorldServer server) {
			//Players only get to know how it accelerates
			server.getEntityTracker().func_151247_a/*sendToTracking*/(fireball, new S12PacketEntityVelocity(fireball));
		}
		return spawned;
	}
}
