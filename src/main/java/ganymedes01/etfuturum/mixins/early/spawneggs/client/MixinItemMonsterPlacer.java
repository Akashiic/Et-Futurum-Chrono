package ganymedes01.etfuturum.mixins.early.spawneggs.client;

import ganymedes01.etfuturum.client.ModernSpawnEggs;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives the vanilla spawn eggs the texture of their mob. Items of other mods that extend this class are left alone, because their damage
 * values may mean other mobs.
 */
@Mixin(ItemMonsterPlacer.class)
public abstract class MixinItemMonsterPlacer extends Item {

	@Unique
	private IIcon etfuturum$getModernIcon(int damage) {
		return this == Items.spawn_egg ? ModernSpawnEggs.getIcon(damage) : null;
	}

	@Inject(method = "registerIcons", at = @At("TAIL"))
	private void etfuturum$registerModernIcons(IIconRegister register, CallbackInfo ci) {
		if (this == Items.spawn_egg) {
			ModernSpawnEggs.registerIcons(register);
		}
	}

	@Inject(method = "getIconFromDamageForRenderPass", at = @At("HEAD"), cancellable = true)
	private void etfuturum$useModernIcon(int damage, int pass, CallbackInfoReturnable<IIcon> cir) {
		IIcon icon = etfuturum$getModernIcon(damage);
		if (icon != null) {
			cir.setReturnValue(icon);
		}
	}

	@Inject(method = "getColorFromItemStack", at = @At("HEAD"), cancellable = true)
	private void etfuturum$removeTint(ItemStack stack, int pass, CallbackInfoReturnable<Integer> cir) {
		if (etfuturum$getModernIcon(stack.getItemDamage()) != null) {
			cir.setReturnValue(0xFFFFFF);
		}
	}

	/** The new textures don't have the second layer, with the spots. */
	@Override
	public int getRenderPasses(int metadata) {
		return etfuturum$getModernIcon(metadata) != null ? 1 : super.getRenderPasses(metadata);
	}
}
