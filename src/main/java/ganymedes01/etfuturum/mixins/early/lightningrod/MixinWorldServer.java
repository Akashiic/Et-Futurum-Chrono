package ganymedes01.etfuturum.mixins.early.lightningrod;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.advancement.OverworldAdvancementHandler;
import ganymedes01.etfuturum.blocks.BlockLightningRod;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldServer.class)
public class MixinWorldServer {

	/**
	 * The bolt has to be moved before it is created because its constructor already places fire.
	 */
	@WrapOperation(method = "func_147456_g", at = @At(value = "NEW", target = "(Lnet/minecraft/world/World;DDD)Lnet/minecraft/entity/effect/EntityLightningBolt;"))
	private EntityLightningBolt etfuturum$redirectToLightningRod(World world, double x, double y, double z, Operation<EntityLightningBolt> original) {
		ChunkCoordinates pos = BlockLightningRod.findStrikePosition(world, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
		if (pos != null) {
			return original.call(world, pos.posX + 0.5D, (double) pos.posY, pos.posZ + 0.5D);
		}
		return original.call(world, x, y, z);
	}

	/**
	 * Every bolt goes through here, no matter if it was spawned by the weather, a command or another mod.
	 */
	@Inject(method = "addWeatherEffect", at = @At("RETURN"))
	private void etfuturum$powerLightningRod(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (entity instanceof EntityLightningBolt && cir.getReturnValueZ()) {
			WorldServer world = (WorldServer) (Object) this;
			int x = MathHelper.floor_double(entity.posX);
			int y = MathHelper.floor_double(entity.posY);
			int z = MathHelper.floor_double(entity.posZ);
			for (int offset = 0; offset <= 1; offset++) {
				Block block = world.getBlock(x, y - offset, z);
				if (block instanceof BlockLightningRod) {
					((BlockLightningRod) block).onLightningStrike(world, x, y - offset, z);
					OverworldAdvancementHandler.onLightningRodStruck(world, x, y - offset, z);
					return;
				}
			}
		}
	}
}
