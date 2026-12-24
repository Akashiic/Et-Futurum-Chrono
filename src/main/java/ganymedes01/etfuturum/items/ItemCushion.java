package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.entities.EntityCushion;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Arrays;

/**
 * The metadata is the color, as for wool.
 */
public class ItemCushion extends BaseSubtypesItem {

	public ItemCushion() {
		super(Arrays.stream(ModRecipes.dye_names).map(color -> color + "_cushion").toArray(String[]::new));
		setMaxStackSize(16);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (side != 1 || !player.canPlayerEdit(x, y, z, side, stack)) {
			return false;
		}
		EntityCushion cushion = new EntityCushion(world);
		cushion.setLocationAndAngles(x + 0.5D, y + hitY, z + 0.5D, (MathHelper.floor_double(player.rotationYaw / 90 + 0.5D) & 3) * 90, 0);
		if (!EntityCushion.canBePlacedAt(world, cushion.boundingBox)) {
			return false;
		}
		if (!world.isRemote) {
			cushion.setColor(stack.getItemDamage());
			if (stack.hasDisplayName()) {
				cushion.setCustomName(stack.getDisplayName());
			}
			world.spawnEntityInWorld(cushion);
			world.playSoundAtEntity(cushion, Reference.MCAssetVer + ":entity.cushion.place", 0.75F, 0.8F);
			if (cushion.isInFire()) {
				cushion.attackEntityFrom(DamageSource.inFire, 1);
			}
		}
		stack.stackSize--;
		return true;
	}
}
