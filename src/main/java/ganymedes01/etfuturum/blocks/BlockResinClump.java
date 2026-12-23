package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.tileentities.TileEntityGlowLichen;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.ArrayList;

/**
 * Drops one clump for each side it covers.
 */
public class BlockResinClump extends BlockMultiface {

	public BlockResinClump() {
		super(Material.vine, "resin_clump");
		setHardness(0);
		Utils.setBlockSound(this, ModSounds.soundResin);
	}

	private static int countFaces(World world, int x, int y, int z) {
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityGlowLichen ? Integer.bitCount(((TileEntityGlowLichen) tile).getSideMap()) : 0;
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<>();
		int faces = countFaces(world, x, y, z);
		if (faces > 0) {
			drops.add(new ItemStack(this, faces));
		}
		return drops;
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
		return willHarvest || super.removedByPlayer(world, player, x, y, z, false); //The drops depend on the tile entity, the block is removed after they are known
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
		super.harvestBlock(world, player, x, y, z, meta);
		world.setBlockToAir(x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		int oldFaces = countFaces(world, x, y, z);
		super.onNeighborBlockChange(world, x, y, z, neighbor);
		int lostFaces = oldFaces - countFaces(world, x, y, z);
		if (!world.isRemote && lostFaces > 0) {
			dropBlockAsItem(world, x, y, z, new ItemStack(this, lostFaces));
		}
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return getTextureName();
	}
}
