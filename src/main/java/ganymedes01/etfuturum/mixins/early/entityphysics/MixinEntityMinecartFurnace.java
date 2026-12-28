package ganymedes01.etfuturum.mixins.early.entityphysics;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartFurnace;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Furnace minecarts push with the same power on every way, and only change their direction for more fuel.
 */
@Mixin(EntityMinecartFurnace.class)
public abstract class MixinEntityMinecartFurnace extends EntityMinecart {

	@Unique
	private static final int ETFUTURUM$FUEL = 3600;
	@Unique
	private static final int ETFUTURUM$MAX_FUEL = 32000;

	@Shadow
	private int fuel;
	@Shadow
	public double pushX;
	@Shadow
	public double pushZ;

	private MixinEntityMinecartFurnace(World world) {
		super(world);
	}

	@Inject(method = "func_145821_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityMinecart;func_145821_a(IIIDDLnet/minecraft/block/Block;I)V", shift = At.Shift.AFTER), cancellable = true)
	private void etfuturum$keepPushing(int x, int y, int z, double maxSpeed, double slope, Block rail, int meta, CallbackInfo ci) {
		ci.cancel();
	}

	@Inject(method = "applyDrag", at = @At("HEAD"), cancellable = true)
	private void etfuturum$push(CallbackInfo ci) {
		if (pushX * pushX + pushZ * pushZ <= 1.0E-7D) {
			return;
		}
		double push = Math.sqrt(pushX * pushX + pushZ * pushZ);
		double speed = Math.sqrt(motionX * motionX + motionZ * motionZ);
		if (push > 0.01D && speed * speed > 0.001D) {
			//Along the rails, forwards or backwards
			double direction = Math.signum(pushX * motionX + pushZ * motionZ);
			pushX = motionX / speed * push * direction;
			pushZ = motionZ / speed * push * direction;
		}
		double water = isInWater() ? 0.1D : 1;
		motionX = (motionX * 0.8D + pushX) * water;
		motionZ = (motionZ * 0.8D + pushZ) * water;
		super.applyDrag();
		ci.cancel();
	}

	@Inject(method = "interactFirst", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;inventory:Lnet/minecraft/entity/player/InventoryPlayer;", ordinal = 0), cancellable = true)
	private void etfuturum$onlyWithFuel(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		ItemStack held = player.getHeldItem();
		if (held == null || held.getItem() != Items.coal || fuel + ETFUTURUM$FUEL > ETFUTURUM$MAX_FUEL) {
			cir.setReturnValue(true);
		}
	}
}
