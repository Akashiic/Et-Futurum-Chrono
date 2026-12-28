package ganymedes01.etfuturum.mixins.early.flowerpotfix;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Allows the plants in flower pots that are neither flowers nor in this version.
 */
@Mixin(BlockFlowerPot.class)
public class MixinBlockFlowerPot {

	@Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
	private void potNewPlants(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		ItemStack stack = player.getCurrentEquippedItem();
		if (stack == null || !etfuturum$canBePotted(stack.getItem()) || !(world.getTileEntity(x, y, z) instanceof TileEntityFlowerPot pot) || pot.getFlowerPotItem() != null) {
			return;
		}
		pot.func_145964_a/*setFlowerPotData*/(stack.getItem(), stack.getItemDamage());
		pot.markDirty();
		world.markBlockForUpdate(x, y, z);
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
		cir.setReturnValue(true);
	}

	@Unique
	private static boolean etfuturum$canBePotted(Item item) {
		if (ModItems.BAMBOO.isEnabled() && item == ModItems.BAMBOO.get()) {
			return true;
		}
		Block block = Block.getBlockFromItem(item);
		return ModBlocks.AZALEA.isEnabled() && block == ModBlocks.AZALEA.get() || ModBlocks.SAPLING.isEnabled() && block == ModBlocks.SAPLING.get();
	}
}
