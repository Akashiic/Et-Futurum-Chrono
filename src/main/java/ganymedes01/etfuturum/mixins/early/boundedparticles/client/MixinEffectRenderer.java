package ganymedes01.etfuturum.mixins.early.boundedparticles.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.particle.BlockParticles;
import net.minecraft.block.Block;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(EffectRenderer.class)
public class MixinEffectRenderer {

	@Shadow
	protected World worldObj;

	@Shadow
	public void addEffect(EntityFX p_78873_1_) {
	}

	@Unique
	private AxisAlignedBB etfuturum$hitBox;

	/**
	 * The addBlockDestroyEffects code from 1.18, ported to 1.7.10. Makes block destroy particles stay within the outline of the block.
	 * Code found by makamys and ported by Roadhog360.
	 * <p>
	 * Injects at head and returns after the custom code.
	 * This is because we're rewriting it, but @Overwrite is conflict-prone, so we'll do this to soft-fail instead.
	 * We also use the original code in specific cases where all of our fallbacks fail.
	 *
	 * @author Roadhog360
	 * @author makamys
	 */
	@Inject(method = "addBlockDestroyEffects", at = @At(value = "HEAD"), cancellable = true)
	public void addNewBlockDestroyEffects(int x, int y, int z, Block block, int p_147215_5_, CallbackInfo ci) {
		if (!block.isAir(worldObj, x, y, z)) {
			if (block.addDestroyEffects(worldObj, x, y, z, p_147215_5_, (EffectRenderer) (Object) this)) {
				ci.cancel(); //The original code would ask the block again and add its particles twice
				return;
			}
			List<AxisAlignedBB> list = BlockParticles.getBoxes(worldObj, x, y, z, block);
			if (list == null) {
				list = etfuturum$getCollisionBoxes(x, y, z, block);
				if (list.isEmpty()) {
					//The original code will run. It asks the block about its own particles again, but it has none.
					//This can only be reached if there were no collisions, the block's collision logic requires a collider, AND the block has no selection box.
					return;
				}
			}
			for (AxisAlignedBB box : list) {
				double d = Math.min(1.0, box.maxX - box.minX);
				double e = Math.min(1.0, box.maxY - box.minY);
				double f = Math.min(1.0, box.maxZ - box.minZ);
				int i = Math.max(2, MathHelper.ceiling_double_int(d * 4));
				int j = Math.max(2, MathHelper.ceiling_double_int(e * 4));
				int k = Math.max(2, MathHelper.ceiling_double_int(f * 4));
				for (int l = 0; l < i; ++l) {
					for (int m = 0; m < j; ++m) {
						for (int n = 0; n < k; ++n) {
							double g = ((double) l + 0.5D) / (double) i;
							double h = ((double) m + 0.5D) / (double) j;
							double o = ((double) n + 0.5D) / (double) k;
							double p = g * d + box.minX;
							double q = h * e + box.minY;
							double r = o * f + box.minZ;
							this.addEffect(new EntityDiggingFX(this.worldObj, x + p, y + q, z + r, g - 0.5, h - 0.5, o - 0.5, block, p_147215_5_).applyColourMultiplier(x, y, z));
						}
					}
				}
			}
			ci.cancel();
		}
	}

	/**
	 * For blocks whose outline is not known.
	 */
	@Unique
	private List<AxisAlignedBB> etfuturum$getCollisionBoxes(int x, int y, int z, Block block) {
		AxisAlignedBB FULL_AABB = AxisAlignedBB.getBoundingBox(x, y, z, (double) x + 1, (double) y + 1, (double) z + 1);
		List<AxisAlignedBB> list = new ArrayList<>();
		try {
			//Check if the block's collision boxes are within a single block estate.
			block.addCollisionBoxesToList(worldObj, x, y, z, FULL_AABB, list, null);
		} catch (NullPointerException e) {
			list.clear(); //If any elements were already added to the list, let's clear them so we don't get half-assed breaking particles
		}
		//If it throws an NPE (the collision code wanted an entity) or has no collision that means we cannot reasonably determine the block's bounds.
		//In that case this just falls back to code similar to the old one which only bounds it by the block's selection bounding box.
		if (list.isEmpty()) {
			AxisAlignedBB aabb = block.getSelectedBoundingBoxFromPool(worldObj, x, y, z);
			if (aabb != null) {
				list.add(aabb);
			}
		}
		list.replaceAll(box -> box.getOffsetBoundingBox(-x, -y, -z));
		return list;
	}

	/**
	 * Newer versions put the particles of a hit block around the whole shape, not around the box it was given last.
	 */
	@Inject(method = "addBlockHitEffects(IIII)V", at = @At("HEAD"))
	private void findHitBox(int x, int y, int z, int side, CallbackInfo ci) {
		etfuturum$hitBox = null;
		List<AxisAlignedBB> list = BlockParticles.getBoxes(worldObj, x, y, z, worldObj.getBlock(x, y, z));
		if (list != null) {
			for (AxisAlignedBB box : list) {
				etfuturum$hitBox = etfuturum$hitBox == null ? box : etfuturum$hitBox.func_111270_a/*union*/(box);
			}
		}
	}

	@WrapOperation(method = "addBlockHitEffects(IIII)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getBlockBoundsMinX()D"))
	private double useMinX(Block block, Operation<Double> original) {
		return etfuturum$hitBox == null ? original.call(block) : etfuturum$hitBox.minX;
	}

	@WrapOperation(method = "addBlockHitEffects(IIII)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getBlockBoundsMinY()D"))
	private double useMinY(Block block, Operation<Double> original) {
		return etfuturum$hitBox == null ? original.call(block) : etfuturum$hitBox.minY;
	}

	@WrapOperation(method = "addBlockHitEffects(IIII)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getBlockBoundsMinZ()D"))
	private double useMinZ(Block block, Operation<Double> original) {
		return etfuturum$hitBox == null ? original.call(block) : etfuturum$hitBox.minZ;
	}

	@WrapOperation(method = "addBlockHitEffects(IIII)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getBlockBoundsMaxX()D"))
	private double useMaxX(Block block, Operation<Double> original) {
		return etfuturum$hitBox == null ? original.call(block) : etfuturum$hitBox.maxX;
	}

	@WrapOperation(method = "addBlockHitEffects(IIII)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getBlockBoundsMaxY()D"))
	private double useMaxY(Block block, Operation<Double> original) {
		return etfuturum$hitBox == null ? original.call(block) : etfuturum$hitBox.maxY;
	}

	@WrapOperation(method = "addBlockHitEffects(IIII)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getBlockBoundsMaxZ()D"))
	private double useMaxZ(Block block, Operation<Double> original) {
		return etfuturum$hitBox == null ? original.call(block) : etfuturum$hitBox.maxZ;
	}
}
