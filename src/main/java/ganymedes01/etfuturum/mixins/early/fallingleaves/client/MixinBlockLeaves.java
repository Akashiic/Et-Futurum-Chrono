package ganymedes01.etfuturum.mixins.early.fallingleaves.client;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockNewLeaf;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/**
 * Only for the leaves of vanilla, the ones of this mod do it themselves.
 */
@Mixin(BlockLeaves.class)
public abstract class MixinBlockLeaves extends Block {

	@Unique
	private static final int ETFUTURUM$SPRUCE = 1;

	private MixinBlockLeaves(Material material) {
		super(material);
	}

	@Inject(method = "randomDisplayTick", at = @At("HEAD"))
	private void spawnFallingLeaf(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		Class<?> type = getClass();
		if (type == BlockNewLeaf.class || type == BlockOldLeaf.class && (world.getBlockMetadata(x, y, z) & 3) != ETFUTURUM$SPRUCE) {
			CustomParticles.spawnFallingLeaf(world, x, y, z, random, 0.01F, "leaf", 0, 12, colorMultiplier(world, x, y, z));
		}
	}
}
