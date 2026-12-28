package ganymedes01.etfuturum.items;

import com.google.common.collect.Lists;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourNautilusEquipment;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import java.util.List;

/**
 * Protects tamed nautiluses. The metadata is the tier.
 */
public class ItemNautilusArmor extends BaseSubtypesItem {

	public ItemNautilusArmor() {
		super(Lists.transform(Lists.newArrayList(Tier.VALUES), tier -> tier.getName() + "_nautilus_armor").toArray(new String[0]));
		setMaxStackSize(1);
		if (ConfigEntities.enableNautilus) {
			DispenserBehaviourNautilusEquipment.register(this);
			DispenserBehaviourNautilusEquipment.register(Items.saddle);
		}
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
		if (ConfigFunctions.enableModernTooltips) {
			return;
		}
		tooltip.add(EnumChatFormatting.BLUE + StatCollector.translateToLocalFormatted("item.etfuturum.nautilus_armor.protection", Tier.byId(stack.getItemDamage()).protection));
	}

	public enum Tier {
		COPPER(4, 0),
		IRON(5, 0),
		GOLDEN(7, 0),
		DIAMOND(11, 0),
		NETHERITE(19, 0.1D);

		public static final Tier[] VALUES = values();

		public final int protection;
		public final double knockbackResistance;

		Tier(int protection, double knockbackResistance) {
			this.protection = protection;
			this.knockbackResistance = knockbackResistance;
		}

		public static Tier byId(int id) {
			return VALUES[Math.floorMod(id, VALUES.length)];
		}

		public String getName() {
			return name().toLowerCase();
		}
	}
}
