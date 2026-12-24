package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourVariantEgg;
import ganymedes01.etfuturum.entities.EntityVariantEgg;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * An egg of a chicken from a warm or a cold place.
 */
public class ItemVariantEgg extends BaseItem {

	private final boolean isCold;

	public ItemVariantEgg(String name, boolean isCold) {
		super(name);
		this.isCold = isCold;
		setMaxStackSize(16);
		if (ConfigEntities.enableChickenVariants) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourVariantEgg(isCold));
		}
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!player.capabilities.isCreativeMode) {
			stack.stackSize--;
		}
		world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
		if (!world.isRemote) {
			EntityVariantEgg egg = new EntityVariantEgg(world, player);
			egg.setCold(isCold);
			world.spawnEntityInWorld(egg);
		}
		return stack;
	}
}
