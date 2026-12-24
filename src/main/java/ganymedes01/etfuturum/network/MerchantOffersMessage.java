package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import ganymedes01.etfuturum.entities.villager.VillagerOffer;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import java.util.ArrayList;
import java.util.List;

/**
 * Opens the screen for trades, or tells an open one what changed.
 */
public class MerchantOffersMessage implements IMessage {

	/** What the screen needs to know about a trade. */
	public static final class Offer {

		public final MerchantRecipe recipe;
		public final int basePrice;
		public final int experience;

		private Offer(MerchantRecipe recipe, int basePrice, int experience) {
			this.recipe = recipe;
			this.basePrice = basePrice;
			this.experience = experience;
		}
	}

	public int windowId;
	public boolean isNew;
	/** Empty for the name of the job. */
	public String title = "";
	public boolean canRestock;
	/** 0 for those that don't learn. */
	public int level;
	public int experience;
	public VillagerJob job = VillagerJob.NONE;
	public final List<Offer> offers = new ArrayList<>();

	public MerchantOffersMessage() {
	}

	/**
	 * @param title null if the screen is already open
	 * @param data  null for those that don't learn
	 */
	public MerchantOffersMessage(int windowId, String title, boolean canRestock, VillagerData data, MerchantRecipeList recipes) {
		this.windowId = windowId;
		this.isNew = title != null;
		this.title = title == null ? "" : title;
		this.canRestock = canRestock;
		if (data != null) {
			level = data.getLevel();
			experience = data.getExperience();
			job = data.getJob();
		}
		if (recipes != null) {
			for (Object object : recipes) {
				MerchantRecipe recipe = (MerchantRecipe) object;
				VillagerOffer offer = (VillagerOffer) object;
				offers.add(new Offer(recipe, offer.etfuturum$isModern() ? offer.etfuturum$getBasePrice() : recipe.getItemToBuy().stackSize, offer.etfuturum$getExperience()));
			}
		}
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		windowId = buf.readInt();
		isNew = buf.readBoolean();
		title = ByteBufUtils.readUTF8String(buf);
		canRestock = buf.readBoolean();
		level = buf.readByte();
		experience = buf.readInt();
		job = VillagerJob.byId(buf.readByte());
		int count = buf.readShort();
		for (int i = 0; i < count; i++) {
			ItemStack wanted = ByteBufUtils.readItemStack(buf);
			ItemStack alsoWanted = ByteBufUtils.readItemStack(buf);
			ItemStack sold = ByteBufUtils.readItemStack(buf);
			MerchantRecipe recipe = new MerchantRecipe(wanted, alsoWanted, sold);
			int basePrice = buf.readShort();
			int offerExperience = buf.readInt();
			boolean isExact = buf.readBoolean();
			int usesLeft = buf.readInt();
			((VillagerOffer) recipe).etfuturum$init(offerExperience, 0, isExact);
			recipe.func_82783_a/*increaseMaxTradeUses*/(usesLeft - 7);
			offers.add(new Offer(recipe, basePrice, offerExperience));
		}
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(windowId);
		buf.writeBoolean(isNew);
		ByteBufUtils.writeUTF8String(buf, title);
		buf.writeBoolean(canRestock);
		buf.writeByte(level);
		buf.writeInt(experience);
		buf.writeByte(job.ordinal());
		buf.writeShort(offers.size());
		for (Offer offer : offers) {
			VillagerOffer details = (VillagerOffer) offer.recipe;
			ByteBufUtils.writeItemStack(buf, offer.recipe.getItemToBuy());
			ByteBufUtils.writeItemStack(buf, offer.recipe.getSecondItemToBuy());
			ByteBufUtils.writeItemStack(buf, offer.recipe.getItemToSell());
			buf.writeShort(offer.basePrice);
			buf.writeInt(offer.experience);
			buf.writeBoolean(details.etfuturum$isExact());
			buf.writeInt(details.etfuturum$getUsesLeft());
		}
	}
}
