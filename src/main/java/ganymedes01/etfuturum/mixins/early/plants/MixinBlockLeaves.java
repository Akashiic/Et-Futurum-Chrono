package ganymedes01.etfuturum.mixins.early.plants;

import com.gtnewhorizon.gtnhlib.blocks.util.BFSLeafDecay;
import ganymedes01.etfuturum.blocks.BaseLeaves;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(value = BlockLeaves.class, priority = 1100)
public abstract class MixinBlockLeaves extends Block {

	private MixinBlockLeaves(Material material) {
		super(material);
	}

	/**
	 * Leaves stay farther away from logs. The ones of other mods are left alone.
	 */
	@Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
	private void etfuturum$stayFartherAway(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		Block block = this;
		if (block != Blocks.leaves && block != Blocks.leaves2) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		if (!world.isRemote && BaseLeaves.isDecaying(meta)) {
			BFSLeafDecay.handleDecayChecked(this, world, x, y, z, meta, BaseLeaves.MODERN_RANGE);
		}
		ci.cancel();
	}
}
