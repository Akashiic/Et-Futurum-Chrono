package ganymedes01.etfuturum.items.equipment;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemTurtleHelmet extends ItemArmor {

	private static final int WATER_BREATHING_TICKS = 200;

	public ItemTurtleHelmet(ArmorMaterial material) {
		super(material, 0, 0);
		setUnlocalizedName(Utils.getUnlocalisedName("turtle_helmet"));
		setTextureName("turtle_helmet");
		setCreativeTab(EtFuturum.creativeTabItems);
	}

	@Override
	public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
		if (!world.isRemote && !player.isInsideOfMaterial(Material.water)) {
			player.addPotionEffect(new PotionEffect(Potion.waterBreathing.id, WATER_BREATHING_TICKS, 0, true));
		}
	}

	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack material) {
		return material.getItem() == ModItems.TURTLE_SCUTE.get();
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
		return "textures/models/armor/turtle_layer_1.png";
	}
}
