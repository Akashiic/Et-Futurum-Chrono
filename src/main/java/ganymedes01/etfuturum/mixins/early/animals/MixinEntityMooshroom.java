package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.Mooshrooms;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;

@Mixin(EntityMooshroom.class)
public abstract class MixinEntityMooshroom extends EntityCow {

	protected MixinEntityMooshroom(World world) {
		super(world);
	}

	@Unique
	private EntityMooshroom etfuturum$self() {
		return (EntityMooshroom) (Object) this;
	}

	@Override
	public boolean canMateWith(EntityAnimal other) {
		return ModernMobs.isKnown(this) ? Mooshrooms.canMate(etfuturum$self(), other) : super.canMateWith(other);
	}

	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void useModernStews(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (ModernMobs.isKnown(this) && Mooshrooms.interact(etfuturum$self(), player)) {
			cir.setReturnValue(true);
		}
	}

	@WrapMethod(method = "createChild(Lnet/minecraft/entity/EntityAgeable;)Lnet/minecraft/entity/passive/EntityMooshroom;")
	private EntityMooshroom mixKinds(EntityAgeable mate, Operation<EntityMooshroom> original) {
		return ModernMobs.isKnown(this) && mate instanceof EntityMooshroom mooshroom ? Mooshrooms.createChild(etfuturum$self(), mooshroom) : original.call(mate);
	}

	@WrapMethod(method = "onSheared", remap = false)
	private ArrayList<ItemStack> keepCowData(ItemStack shears, IBlockAccess world, int x, int y, int z, int fortune, Operation<ArrayList<ItemStack>> original) {
		return ModernMobs.isKnown(this) ? Mooshrooms.shear(etfuturum$self(), Blocks.red_mushroom) : original.call(shears, world, x, y, z, fortune);
	}
}
