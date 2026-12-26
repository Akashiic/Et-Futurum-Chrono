package ganymedes01.etfuturum.mixins.early.portal;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.world.portal.NetherPortals;
import ganymedes01.etfuturum.world.portal.PortalPreparation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockPortal.class)
public class MixinBlockPortal extends Block {

	protected MixinBlockPortal(Material material) {
		super(material);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		super.onBlockAdded(world, x, y, z);
		NetherPortals.onPortalAdded(world, x, y, z);
	}

	@ModifyExpressionValue(method = "onEntityCollidedWithBlock", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;riddenByEntity:Lnet/minecraft/entity/Entity;", opcode = Opcodes.GETFIELD))
	private Entity letMountsIn(Entity rider) {
		return ConfigMechanics.portalsTakeRiders ? null : rider;
	}

	@Inject(method = "onEntityCollidedWithBlock", at = @At("TAIL"))
	private void prepareOtherSide(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
		if (entity instanceof EntityPlayerMP player) {
			PortalPreparation.tick(player, x, y, z);
		}
	}
}
