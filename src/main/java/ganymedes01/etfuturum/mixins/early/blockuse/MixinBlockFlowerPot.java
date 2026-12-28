package ganymedes01.etfuturum.mixins.early.blockuse;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.itemblocks.BasePotableItemBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockFlowerPot.class)
public abstract class MixinBlockFlowerPot {

	@Shadow
	private boolean func_149928_a/*canBePotted*/(Block block, int meta) {
		throw new AssertionError();
	}

	/**
	 * A click takes the plant back out, and pots don't let items be used on them.
	 */
	@WrapMethod(method = "onBlockActivated")
	private boolean takePlantOut(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, Operation<Boolean> original) {
		if (original.call(world, x, y, z, player, side, hitX, hitY, hitZ)) {
			return true;
		}
		if (!(world.getTileEntity(x, y, z) instanceof TileEntityFlowerPot pot)) {
			return false;
		}
		Item plant = pot.getFlowerPotItem();
		if (plant == null && etfuturum$pottedByItem(player.getHeldItem())) {
			return false;
		}
		if (plant != null && !etfuturum$isPlant(player.getHeldItem())) {
			if (!world.isRemote) {
				ItemStack stack = new ItemStack(plant, 1, pot.getFlowerPotData());
				pot.func_145964_a/*setFlowerPotData*/(null, 0);
				pot.markDirty();
				if (!world.setBlockMetadataWithNotify(x, y, z, 0, 2)) {
					world.markBlockForUpdate(x, y, z);
				}
				if (!player.inventory.addItemStackToInventory(stack)) {
					player.dropPlayerItemWithRandomChoice(stack, false);
				}
				player.inventoryContainer.detectAndSendChanges();
			}
		}
		return true;
	}

	/**
	 * These go into the pot when the item is used, not when the pot is clicked.
	 */
	@Unique
	private static boolean etfuturum$pottedByItem(ItemStack stack) {
		return stack != null && stack.getItem() instanceof BasePotableItemBlock;
	}

	@Unique
	private boolean etfuturum$isPlant(ItemStack stack) {
		if (stack == null) {
			return false;
		}
		if (ModItems.BAMBOO.isEnabled() && stack.getItem() == ModItems.BAMBOO.get()) {
			return true;
		}
		if (etfuturum$pottedByItem(stack)) {
			return true;
		}
		if (!(stack.getItem() instanceof ItemBlock)) {
			return false;
		}
		Block block = Block.getBlockFromItem(stack.getItem());
		return func_149928_a(block, stack.getItemDamage()) || ModBlocks.AZALEA.isEnabled() && block == ModBlocks.AZALEA.get()
				|| ModBlocks.SAPLING.isEnabled() && block == ModBlocks.SAPLING.get();
	}
}
