package ganymedes01.etfuturum.core.utils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * For blocks that can be lit.
 */
public final class Lighters {

	private Lighters() {
	}

	/**
	 * Uses the item in the hand of the player if it can light something.
	 *
	 * @return If it was used
	 */
	public static boolean use(World world, int x, int y, int z, EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		if (stack == null) {
			return false;
		}
		if (stack.getItem() instanceof ItemFlintAndSteel) {
			if (!world.isRemote) {
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "fire.ignite", 1.0F, world.rand.nextFloat() * 0.4F + 0.8F);
				stack.damageItem(1, player);
			}
			return true;
		}
		if (stack.getItem() == Items.fire_charge) {
			if (!world.isRemote) {
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "mob.ghast.fireball", 1.0F, (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F + 1.0F);
				if (!player.capabilities.isCreativeMode) {
					stack.stackSize--;
				}
			}
			return true;
		}
		return false;
	}

	public static boolean isBurningProjectile(Entity entity) {
		return entity.isBurning() && entity instanceof IProjectile || entity instanceof EntityFireball;
	}
}
