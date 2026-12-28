package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.CauldronInteractions;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.BlockCauldron;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockLavaCauldron extends BlockCauldron {

	private static final double CONTENT_HEIGHT = 0.9375D;

	public BlockLavaCauldron() {
		super();
		this.setStepSound(Blocks.cauldron.stepSound);
		this.setHardness(2);
		this.setResistance(2);
		this.setLightLevel(1.0F);
		this.setBlockName(Utils.getUnlocalisedName("lava_cauldron"));
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
		return ConfigFunctions.enableModernCauldrons && CauldronInteractions.use(world, x, y, z, player);
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && !entity.isImmuneToFire() && entity.boundingBox.minY < y + CONTENT_HEIGHT) {
			entity.setFire(15);
			if (entity.attackEntityFrom(DamageSource.lava, 4.0F)) {
				entity.playSound("random.fizz", 0.4F, 2.0F + world.rand.nextFloat() * 0.4F);
			}
		}
	}

	@Override
	public void fillWithRain(World world, int x, int y, int z) {
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		return CauldronInteractions.FULL;
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return Blocks.cauldron.getIcon(side, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		// Taking Icons from original Cauldron
	}

	@Override
	public int getRenderType() {
		return RenderIDs.LAVA_CAULDRON;
	}

}
