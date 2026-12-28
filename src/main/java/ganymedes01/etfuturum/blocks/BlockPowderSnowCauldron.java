package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.core.utils.CauldronInteractions;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.BlockCauldron;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/**
 * The metadata is the level, from 1 to 3.
 */
public class BlockPowderSnowCauldron extends BlockCauldron {

	public BlockPowderSnowCauldron() {
		setStepSound(Blocks.cauldron.stepSound);
		setHardness(2);
		setResistance(2);
		setBlockName(Utils.getUnlocalisedName("powder_snow_cauldron"));
	}

	/**
	 * @return In blocks
	 */
	public static float getContentHeight(int level) {
		return (6 + 3 * level) / 16.0F;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		return CauldronInteractions.use(world, x, y, z, player);
	}

	/**
	 * The snow melts to put out the fire.
	 */
	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		int level = world.getBlockMetadata(x, y, z);
		if (!world.isRemote && entity.isBurning() && entity.boundingBox.minY <= y + getContentHeight(level)) {
			entity.extinguish();
			world.setBlock(x, y, z, Blocks.cauldron, Math.max(level - 1, 0), 3);
		}
	}

	@Override
	public void fillWithRain(World world, int x, int y, int z) {
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return Blocks.cauldron.getIcon(side, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister register) {
	}

	@Override
	public int getRenderType() {
		return RenderIDs.POWDER_SNOW_CAULDRON;
	}
}
