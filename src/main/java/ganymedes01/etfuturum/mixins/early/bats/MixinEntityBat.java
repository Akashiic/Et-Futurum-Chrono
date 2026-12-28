package ganymedes01.etfuturum.mixins.early.bats;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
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
}
