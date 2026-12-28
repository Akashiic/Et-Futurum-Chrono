package ganymedes01.etfuturum.mixins.early.bats;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityBat.class)
public abstract class MixinEntityBat extends EntityAmbientCreature {

	@Unique
	private static final int etfuturum$MAX_LIGHT = 4;

	protected MixinEntityBat(World world) {
		super(world);
	}

	@Unique
	private static boolean etfuturum$isCaveFloor(Block block) {
		return block == Blocks.stone || block == ModBlocks.STONE.get() || block == ModBlocks.DEEPSLATE.get() || block == ModBlocks.TUFF.get();
	}

	/**
	 * They live in caves at any height, only where the floor is stone.
	 */
	@Inject(method = "getCanSpawnHere", at = @At("HEAD"), cancellable = true)
	private void spawnInCaves(CallbackInfoReturnable<Boolean> cir) {
		if ((Class<?>) getClass() != EntityBat.class) {
			return;
		}
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		cir.setReturnValue(y < worldObj.getHeightValue(x, z) && rand.nextBoolean() && worldObj.getBlockLightValue(x, y, z) <= rand.nextInt(etfuturum$MAX_LIGHT)
				&& etfuturum$isCaveFloor(worldObj.getBlock(x, y - 1, z)) && super.getCanSpawnHere());
	}

	/**
	 * It would never settle for a place to fly to below the bottom of the old worlds.
	 */
	@ModifyExpressionValue(method = "updateAITasks", at = @At(value = "FIELD", target = "Lnet/minecraft/util/ChunkCoordinates;posY:I", opcode = Opcodes.GETFIELD, ordinal = 1))
	private int flyInDeepCaves(int y) {
		return y - CompatBelowCore.getMinY(worldObj);
	}

	/**
	 * The game rounds the height up below 0, and misses the block that the bat hangs from.
	 */
	@ModifyArg(method = "updateAITasks", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"), index = 1)
	private int hangBelowZero(int y) {
		return MathHelper.floor_double(posY) + 1;
	}
}
