package ganymedes01.etfuturum.mixins.early.cats;

import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Wild ocelots start to trust players that feed them, but don't turn into cats. The ones that were tamed before, and those of other mods, stay as they are.
 */
@Mixin(EntityOcelot.class)
public abstract class MixinEntityOcelot extends EntityTameable {

	@Unique
	private static final String etfuturum$TRUSTING_TAG = "Trusting";
	@Unique
	private static final int etfuturum$TRUST_CHANCE = 3;

	@Shadow
	private EntityAITempt aiTempt;

	@Unique
	private boolean etfuturum$trusting;

	public MixinEntityOcelot(World world) {
		super(world);
	}

	@Unique
	private static boolean etfuturum$isWild(EntityAnimal animal) {
		return animal.getClass() == EntityOcelot.class && !((EntityOcelot) animal).isTamed();
	}

	/**
	 * It doesn't run from players anymore, and doesn't disappear.
	 */
	@Unique
	private void etfuturum$trust() {
		etfuturum$trusting = true;
		func_110163_bv/*enablePersistence*/();
		for (Object entry : tasks.taskEntries.toArray()) {
			if (((EntityAITasks.EntityAITaskEntry) entry).action instanceof EntityAIAvoidEntity avoidTask) {
				tasks.removeTask(avoidTask);
			}
		}
	}

	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void gainTrust(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (worldObj.isRemote || !etfuturum$isWild(this)) {
			return;
		}
		ItemStack held = player.getHeldItem();
		if (etfuturum$trusting || !aiTempt.isRunning() || !isBreedingItem(held) || player.getDistanceSqToEntity(this) >= 9) {
			cir.setReturnValue(super.interact(player));
			return;
		}
		if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
		boolean trusts = rand.nextInt(etfuturum$TRUST_CHANCE) == 0;
		if (trusts) {
			etfuturum$trust();
		}
		worldObj.setEntityState(this, (byte) (trusts ? 7 : 6));
		cir.setReturnValue(true);
	}

	@Inject(method = "canMateWith", at = @At("HEAD"), cancellable = true)
	private void mateInTheWild(EntityAnimal other, CallbackInfoReturnable<Boolean> cir) {
		if (other != this && etfuturum$isWild(this)) {
			cir.setReturnValue(etfuturum$isWild(other) && isInLove() && other.isInLove());
		}
	}

	@Inject(method = "writeEntityToNBT", at = @At("TAIL"))
	private void writeTrust(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$trusting) {
			nbt.setBoolean(etfuturum$TRUSTING_TAG, true);
		}
	}

	@Inject(method = "readEntityFromNBT", at = @At("TAIL"))
	private void readTrust(NBTTagCompound nbt, CallbackInfo ci) {
		if (nbt.getBoolean(etfuturum$TRUSTING_TAG)) {
			etfuturum$trust();
		}
	}
}
