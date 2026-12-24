package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityIceBall;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.PotionFreezing;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemIceBall extends BaseItem {

	public ItemIceBall() {
		super("ice_ball");
		setMaxStackSize(16);
		setPotionEffect(PotionFreezing.INGREDIENT);
		if (ConfigEntities.enableFrostbites) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new BehaviorProjectileDispense() {
				@Override
				protected IProjectile getProjectileEntity(World world, IPosition position) {
					return new EntityIceBall(world, position.getX(), position.getY(), position.getZ());
				}
			});
		}
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			world.playSoundAtEntity(player, Reference.MCAssetVer + ":entity.ice_ball.throw", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
			world.spawnEntityInWorld(new EntityIceBall(world, player));
		}
		if (!player.capabilities.isCreativeMode) {
			stack.stackSize--;
		}
		return stack;
	}
}
