package ganymedes01.etfuturum.mixins.early.villagers;

import cpw.mods.fml.common.registry.VillagerRegistry;
import ganymedes01.etfuturum.entities.villager.VillagerAccess;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityVillager.class)
public abstract class MixinEntityVillager extends EntityAgeable implements VillagerAccess {

	/** The entity tells clients about it, and this version uses only the first six. */
	@Unique
	private static final int SLEEPING_FLAG = 6;

	@Unique
	private boolean etfuturum$isLying;

	@Shadow
	private EntityPlayer buyingPlayer;
	@Shadow
	private MerchantRecipeList buyingList;
	@Shadow
	private int wealth;

	private MixinEntityVillager(World world) {
		super(world);
	}

	@Shadow
	public abstract int getProfession();

	@Override
	public MerchantRecipeList etfuturum$getOffers() {
		return buyingList;
	}

	@Override
	public void etfuturum$setOffers(MerchantRecipeList offers) {
		buyingList = offers;
	}

	@Override
	public void etfuturum$collectOtherOffers(MerchantRecipeList list) {
		VillagerRegistry.manageVillagerTrades(list, (EntityVillager) (Object) this, getProfession(), rand);
	}

	@Inject(method = "addDefaultEquipmentAndRecipies", at = @At("HEAD"), cancellable = true)
	private void addModernOffers(int count, CallbackInfo ci) {
		VillagerData data = VillagerData.get(this);
		if (data != null) {
			data.addOffers();
			ci.cancel();
		}
	}

	@Inject(method = "useRecipe", at = @At("HEAD"), cancellable = true)
	private void trade(MerchantRecipe offer, CallbackInfo ci) {
		VillagerData data = VillagerData.get(this);
		if (data != null) {
			offer.incrementToolUses();
			livingSoundTime = -getTalkInterval();
			playSound("mob.villager.yes", getSoundVolume(), getSoundPitch());
			if (offer.getItemToBuy().getItem() == Items.emerald) {
				wealth += offer.getItemToBuy().stackSize;
			}
			data.onTrade(offer, buyingPlayer);
			ci.cancel();
		}
	}

	@Inject(method = "updateAITick", at = @At("HEAD"))
	private void updateJob(CallbackInfo ci) {
		VillagerData data = VillagerData.get(this);
		if (data != null) {
			data.update();
		}
	}

	/** New villagers have to look for a job first. Those of villages are made in another way and have one from the start. */
	@Inject(method = "onSpawnWithEgg", at = @At("RETURN"))
	private void startWithoutJob(IEntityLivingData livingData, CallbackInfoReturnable<IEntityLivingData> cir) {
		VillagerData data = VillagerData.get(this);
		if (data != null) {
			data.setJob(VillagerJob.NONE);
		}
	}

	@Shadow
	private void generateRandomParticles(String name) {
	}

	@Inject(method = "handleHealthUpdate", at = @At("HEAD"), cancellable = true)
	private void showSweat(byte state, CallbackInfo ci) {
		if (state == 42) {
			generateRandomParticles("splash");
			ci.cancel();
		}
	}

	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void letSleep(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$isSleeping()) {
			cir.setReturnValue(false);
		}
	}

	@Override
	public boolean etfuturum$isSleeping() {
		return getFlag(SLEEPING_FLAG);
	}

	@Override
	public void etfuturum$setSleeping(boolean isSleeping) {
		setFlag(SLEEPING_FLAG, isSleeping);
		etfuturum$updateSize();
	}

	@Unique
	private void etfuturum$updateSize() {
		if (etfuturum$isSleeping() != etfuturum$isLying) {
			etfuturum$isLying = !etfuturum$isLying;
			//Otherwise it would be stuck in the wall behind the bed
			setSize(etfuturum$isLying ? 0.2F : 0.6F, etfuturum$isLying ? 0.2F : 1.8F);
			setScaleForAge(isChild());
		}
	}

	@Override
	public void onLivingUpdate() {
		etfuturum$updateSize();
		super.onLivingUpdate();
		if (etfuturum$isLying) {
			rotationPitch = 0;
			rotationYawHead = renderYawOffset;
		}
	}

	@Override
	public boolean isPlayerSleeping() {
		return etfuturum$isSleeping();
	}

	@Override
	public boolean canBePushed() {
		return !etfuturum$isSleeping() && super.canBePushed();
	}

	@Override
	protected void collideWithNearbyEntities() {
		if (!etfuturum$isSleeping()) {
			super.collideWithNearbyEntities();
		}
	}

	@Override
	public void playLivingSound() {
		if (!etfuturum$isSleeping()) {
			super.playLivingSound();
		}
	}

	@Inject(method = "interact", at = @At("HEAD"))
	private void refuseAsBaby(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		VillagerData data = isChild() && !worldObj.isRemote && player.getCurrentEquippedItem() == null ? VillagerData.get(this) : null;
		if (data != null) {
			data.refuse();
		}
	}
}
