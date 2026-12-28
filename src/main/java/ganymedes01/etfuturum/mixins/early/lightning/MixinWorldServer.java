package ganymedes01.etfuturum.mixins.early.lightning;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.advancement.OverworldAdvancementHandler;
import ganymedes01.etfuturum.blocks.BlockLightningRod;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.entities.ModernLightning;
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
	private EntityLightningBolt etfuturum$redirectLightning(World world, double x, double y, double z, Operation<EntityLightningBolt> original) {
		int blockX = MathHelper.floor_double(x);
		int blockY = MathHelper.floor_double(y);
		int blockZ = MathHelper.floor_double(z);
		ChunkCoordinates pos = ConfigExperiments.enableLightningRod ? BlockLightningRod.findStrikePosition(world, blockX, blockY, blockZ) : null;
		if (pos == null && ConfigFunctions.enableModernLightning) {
			pos = ModernLightning.findVictim(world, blockX, blockY, blockZ);
		}
		if (pos != null) {
			return original.call(world, pos.posX + 0.5D, (double) pos.posY, pos.posZ + 0.5D);
		}
		return original.call(world, x, y, z);
	}

	/**
	 * Every bolt goes through here, no matter if it was spawned by the weather, a command or another mod.
	 */
	@Inject(method = "addWeatherEffect", at = @At("RETURN"))
	private void etfuturum$onStrike(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (entity instanceof EntityLightningBolt && cir.getReturnValueZ()) {
			WorldServer world = (WorldServer) (Object) this;
			int x = MathHelper.floor_double(entity.posX);
			int y = MathHelper.floor_double(entity.posY);
			int z = MathHelper.floor_double(entity.posZ);
			if (ConfigFunctions.enableModernLightning) {
				ModernLightning.cleanCopper(world, x, MathHelper.floor_double(entity.posY - 1.0E-6), z);
			}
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
