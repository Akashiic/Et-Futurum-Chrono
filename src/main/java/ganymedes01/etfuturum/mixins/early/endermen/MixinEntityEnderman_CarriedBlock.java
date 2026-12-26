package ganymedes01.etfuturum.mixins.early.endermen;

import net.minecraft.block.Block;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla only keeps the lowest byte of the id of the carried block, which turns blocks of mods into other ones. This keeps all of it, for all endermen.
 */
@Mixin(EntityEnderman.class)
public abstract class MixinEntityEnderman_CarriedBlock extends EntityMob {

	@Unique
	private static final int etfuturum$CARRIED = 16;
	/** Ids can change between worlds and be larger than what vanilla saves. */
	@Unique
	private static final String etfuturum$CARRIED_NAME = "carriedName";

	public MixinEntityEnderman_CarriedBlock(World world) {
		super(world);
	}

	@ModifyArg(method = "entityInit", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/DataWatcher;addObject(ILjava/lang/Object;)V", ordinal = 0), index = 1)
	private Object useWholeId(Object value) {
		return 0;
	}

	@Inject(method = "func_146081_a", at = @At("HEAD"), cancellable = true)
	private void setCarriedBlock(Block block, CallbackInfo ci) {
		dataWatcher.updateObject(etfuturum$CARRIED, block == null ? 0 : Block.getIdFromBlock(block));
		ci.cancel();
	}

	@Inject(method = "func_146080_bZ", at = @At("HEAD"), cancellable = true)
	private void getCarriedBlock(CallbackInfoReturnable<Block> cir) {
		cir.setReturnValue(Block.getBlockById(dataWatcher.getWatchableObjectInt(etfuturum$CARRIED)));
	}

	@Inject(method = "writeEntityToNBT", at = @At("RETURN"))
	private void writeCarriedName(NBTTagCompound nbt, CallbackInfo ci) {
		Block block = ((EntityEnderman) (Object) this).func_146080_bZ();
		if (block != Blocks.air) {
			nbt.setString(etfuturum$CARRIED_NAME, Block.blockRegistry.getNameForObject(block));
		}
	}

	@Inject(method = "readEntityFromNBT", at = @At("RETURN"))
	private void readCarriedName(NBTTagCompound nbt, CallbackInfo ci) {
		if (nbt.hasKey(etfuturum$CARRIED_NAME)) {
			Block block = Block.getBlockFromName(nbt.getString(etfuturum$CARRIED_NAME));
			((EntityEnderman) (Object) this).func_146081_a(block == null ? Blocks.air : block);
		}
	}
}
