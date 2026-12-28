package ganymedes01.etfuturum.mixins.early.gamerules;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.EntitySulfurCube;
import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Explosion.class)
public class MixinExplosion {

	@Shadow
	public Entity exploder;

	@WrapOperation(method = "doExplosionB", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;dropBlockAsItemWithChance(Lnet/minecraft/world/World;IIIIFI)V"), require = 0)
	private void keepDrops(Block block, World world, int x, int y, int z, int meta, float chance, int fortune, Operation<Void> original) {
		ModernGameRule rule = exploder instanceof EntityTNTPrimed || exploder instanceof EntityMinecartTNT || exploder instanceof EntitySulfurCube ? ModernGameRule.TNT_DROP_DECAY
				: exploder instanceof EntityLivingBase || exploder instanceof EntityFireball ? ModernGameRule.MOB_DROP_DECAY : ModernGameRule.BLOCK_DROP_DECAY;
		original.call(block, world, x, y, z, meta, world.isRemote || rule.isEnabled(world) ? chance : 1F, fortune);
	}
}
