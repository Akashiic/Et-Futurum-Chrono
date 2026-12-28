package ganymedes01.etfuturum.mixins.early.boundedparticles.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.particle.BlockParticles;
import net.minecraft.block.Block;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityDiggingFX.class)
public abstract class MixinEntityDiggingFX extends EntityFX {

	@Shadow
	private int side;

	@Unique
	private int etfuturum$meta;

	private MixinEntityDiggingFX(World world, double x, double y, double z) {
		super(world, x, y, z);
	}

	@Inject(method = "<init>(Lnet/minecraft/world/World;DDDDDDLnet/minecraft/block/Block;II)V", at = @At("RETURN"))
	private void useModernIcon(World world, double x, double y, double z, double motionX, double motionY, double motionZ, Block block, int meta, int side, CallbackInfo ci) {
		etfuturum$meta = meta;
		IIcon icon = BlockParticles.getIcon(world, x, y, z, block, meta);
		if (icon != null) {
			setParticleIcon(icon);
			this.side = 0; //Only the top of grass is tinted, and that is not shown anymore
		}
		if (BlockParticles.hasNone(block)) {
			particleScale = 0; //It would still be drawn once
			setDead();
		}
	}

	@WrapOperation(method = "applyColourMultiplier", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;colorMultiplier(Lnet/minecraft/world/IBlockAccess;III)I"))
	private int useModernColor(Block block, IBlockAccess world, int x, int y, int z, Operation<Integer> original) {
		return BlockParticles.getColor(worldObj, x, y, z, block, etfuturum$meta, original.call(block, world, x, y, z));
	}

	@WrapOperation(method = "applyRenderColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getRenderColor(I)I"))
	private int useColorOfBiome(Block block, int meta, Operation<Integer> original) {
		return BlockParticles.getGroundColor(worldObj, posX, posY, posZ, block, meta, original.call(block, meta));
	}
}
