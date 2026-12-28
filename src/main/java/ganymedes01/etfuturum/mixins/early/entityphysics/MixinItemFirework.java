package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.api.elytra.IElytraPlayer;
import ganymedes01.etfuturum.ducks.IShotRocket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFirework;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemFirework.class)
public class MixinItemFirework {

	@Unique
	private static final double ETFUTURUM$DISTANCE = 0.15D;

	/** Players who glide are pulled by it instead. */
	@Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
	private void etfuturum$keepForGliding(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if (player instanceof IElytraPlayer glider && glider.etfu$isElytraFlying()) {
			cir.setReturnValue(false);
		}
	}

	@WrapOperation(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
	private boolean etfuturum$startAtSide(World world, Entity rocket, Operation<Boolean> original, ItemStack stack, EntityPlayer player, World sameWorld, int x, int y, int z, int side) {
		ForgeDirection direction = ForgeDirection.getOrientation(side);
		rocket.setPosition(rocket.posX + direction.offsetX * ETFUTURUM$DISTANCE, rocket.posY + direction.offsetY * ETFUTURUM$DISTANCE, rocket.posZ + direction.offsetZ * ETFUTURUM$DISTANCE);
		if (rocket instanceof IShotRocket shot) {
			shot.etfuturum$setShooter(player);
		}
		return original.call(world, rocket);
	}
}
