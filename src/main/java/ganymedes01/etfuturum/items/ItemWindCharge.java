package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourWindCharge;
import ganymedes01.etfuturum.entities.EntityWindCharge;
import ganymedes01.etfuturum.entities.ProjectileMotion;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.storage.ItemCooldowns;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemWindCharge extends BaseItem {

	private static final int COOLDOWN = 10;
	private static final float SPEED = 1.5F;

	public ItemWindCharge() {
		super("wind_charge");
		if (ConfigEntities.enableBreezes) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourWindCharge());
		}
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (ItemCooldowns.isActive(player, this)) {
			return stack;
		}
		ItemCooldowns.start(player, this, COOLDOWN);
		if (!world.isRemote) {
			EntityWindCharge charge = new EntityWindCharge(world, player);
			Vec3 look = player.getLookVec();
			charge.setThrowableHeading(look.xCoord, look.yCoord, look.zCoord, SPEED, 1);
			ProjectileMotion.addMotionOf(player, charge);
			world.spawnEntityInWorld(charge);
			world.playSoundAtEntity(player, Reference.MCAssetVer + ":entity.wind_charge.throw", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
		}
		if (!player.capabilities.isCreativeMode) {
			stack.stackSize--;
		}
		return stack;
	}
}
