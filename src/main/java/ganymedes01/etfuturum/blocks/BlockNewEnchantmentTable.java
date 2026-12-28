package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.utils.EnchantingPower;
import ganymedes01.etfuturum.lib.GUIIDs;
import net.minecraft.block.BlockEnchantmentTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import java.util.Random;

public class BlockNewEnchantmentTable extends BlockEnchantmentTable {

	private static final int LIGHT = 7;
	private static final int PARTICLE_CHANCE = 16;

	public BlockNewEnchantmentTable() {
		setHardness(5.0F);
		setResistance(2000.0F);
		setLightLevel(LIGHT / 15.0F);
		setBlockTextureName("enchanting_table");
		setBlockName("enchantmentTable");
		setCreativeTab(ConfigWorld.tileReplacementMode == -1 ? EtFuturum.creativeTabBlocks : null);
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		if (ConfigWorld.tileReplacementMode == -1)
			return Item.getItemFromBlock(ModBlocks.ENCHANTMENT_TABLE.get());
		return Item.getItemFromBlock(Blocks.enchanting_table);
	}

	@Override
	public Item getItem(World world, int x, int y, int z) {
		if (ConfigWorld.tileReplacementMode == -1)
			return Item.getItemFromBlock(ModBlocks.ENCHANTMENT_TABLE.get());
		return Item.getItemFromBlock(Blocks.enchanting_table);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote)
			return true;
		player.openGui(EtFuturum.instance, GUIIDs.ENCHANTING_TABLE, world, x, y, z);
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
		for (int offsetY = 0; offsetY <= 1; offsetY++) {
			for (int offsetX = -2; offsetX <= 2; offsetX++) {
				for (int offsetZ = -2; offsetZ <= 2; offsetZ++) {
					if (EnchantingPower.isShelfOffset(offsetX, offsetZ) && rand.nextInt(PARTICLE_CHANCE) == 0 && EnchantingPower.getPower(world, x, y, z, offsetX, offsetY, offsetZ) > 0) {
						world.spawnParticle("enchantmenttable", x + 0.5D, y + 2, z + 0.5D, offsetX + rand.nextFloat() - 0.5D, offsetY - rand.nextFloat() - 1, offsetZ + rand.nextFloat() - 0.5D);
					}
				}
			}
		}
	}
}
