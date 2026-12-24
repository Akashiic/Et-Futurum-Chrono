package ganymedes01.etfuturum.mixins.early.villagers;

import ganymedes01.etfuturum.entities.villager.VillagerOffer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.village.MerchantRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MerchantRecipe.class)
public class MixinMerchantRecipe implements VillagerOffer {

	@Shadow
	private ItemStack itemToBuy;
	@Shadow
	private int toolUses;
	@Shadow
	private int maxTradeUses;

	@Unique
	private boolean etfuturum$isModern;
	@Unique
	private boolean etfuturum$isExact;
	@Unique
	private int etfuturum$experience = DEFAULT_EXPERIENCE;
	@Unique
	private float etfuturum$discount;
	@Unique
	private int etfuturum$demand;
	@Unique
	private int etfuturum$basePrice;

	@Override
	public void etfuturum$init(int experience, float discount, boolean isExact) {
		etfuturum$isModern = true;
		etfuturum$isExact = isExact;
		etfuturum$experience = experience;
		etfuturum$discount = discount;
		etfuturum$basePrice = itemToBuy.stackSize;
	}

	@Override
	public boolean etfuturum$isModern() {
		return etfuturum$isModern;
	}

	@Override
	public boolean etfuturum$isExact() {
		return etfuturum$isExact;
	}

	@Override
	public int etfuturum$getExperience() {
		return etfuturum$experience;
	}

	@Override
	public int etfuturum$getUses() {
		return toolUses;
	}

	@Override
	public int etfuturum$getUsesLeft() {
		return Math.max(maxTradeUses - toolUses, 0);
	}

	@Override
	public int etfuturum$getBasePrice() {
		return etfuturum$basePrice;
	}

	@Override
	public void etfuturum$updateDemand() {
		etfuturum$demand += toolUses - (maxTradeUses - toolUses);
	}

	@Override
	public void etfuturum$resetUses() {
		toolUses = 0;
	}

	@Override
	public void etfuturum$updatePrice(int reputation, double heroDiscount) {
		if (etfuturum$isModern) {
			int more = Math.max(0, MathHelper.floor_float(etfuturum$basePrice * etfuturum$demand * etfuturum$discount));
			int less = MathHelper.floor_float(reputation * etfuturum$discount);
			if (heroDiscount > 0) {
				less += Math.max(MathHelper.floor_double(heroDiscount * etfuturum$basePrice), 1);
			}
			itemToBuy.stackSize = MathHelper.clamp_int(etfuturum$basePrice + more - less, 1, Math.max(itemToBuy.getMaxStackSize(), etfuturum$basePrice));
		}
	}

	@Inject(method = "writeToTags", at = @At("RETURN"))
	private void write(CallbackInfoReturnable<NBTTagCompound> cir) {
		if (etfuturum$isModern) {
			NBTTagCompound nbt = cir.getReturnValue();
			nbt.setInteger("xp", etfuturum$experience);
			nbt.setFloat("priceMultiplier", etfuturum$discount);
			nbt.setInteger("demand", etfuturum$demand);
			nbt.setInteger("etfuturum_price", etfuturum$basePrice);
			nbt.setBoolean("etfuturum_exact", etfuturum$isExact);
		}
	}

	@Inject(method = "readFromTags", at = @At("RETURN"))
	private void read(NBTTagCompound nbt, CallbackInfo ci) {
		if (nbt.hasKey("etfuturum_price") && itemToBuy != null) {
			etfuturum$init(nbt.getInteger("xp"), nbt.getFloat("priceMultiplier"), nbt.getBoolean("etfuturum_exact"));
			etfuturum$demand = nbt.getInteger("demand");
			etfuturum$basePrice = nbt.getInteger("etfuturum_price");
			etfuturum$updatePrice(0, 0);
		}
	}
}
