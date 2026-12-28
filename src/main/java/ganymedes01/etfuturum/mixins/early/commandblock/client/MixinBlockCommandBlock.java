package ganymedes01.etfuturum.mixins.early.commandblock.client;

import ganymedes01.etfuturum.blocks.BlockDirectionalCommandBlock;
import ganymedes01.etfuturum.blocks.IQuadModelBlock;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.model.quad.TechnicalBlockModels;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.tileentities.ICommandBlockTile;
import net.minecraft.block.BlockCommandBlock;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Gives the normal command block the same sides as the other ones.
 */
@Mixin(BlockCommandBlock.class)
public abstract class MixinBlockCommandBlock extends BlockContainer implements IQuadModelBlock {

	@Unique
	private IIcon[] etfuturum$icons;

	protected MixinBlockCommandBlock(Material material) {
		super(material);
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		ForgeDirection front = BlockDirectionalCommandBlock.getImpulseFront(world.getBlockMetadata(x, y, z));
		int conditional = world.getTileEntity(x, y, z) instanceof ICommandBlockTile tile && tile.isConditional() ? TechnicalBlockModels.CONDITIONAL : 0;
		return TechnicalBlockModels.COMMAND_BLOCK[conditional + (front == ForgeDirection.UNKNOWN ? ForgeDirection.NORTH.ordinal() : front.ordinal())];
	}

	@Override
	public QuadModel getItemModel() {
		return TechnicalBlockModels.COMMAND_BLOCK[ForgeDirection.NORTH.ordinal()];
	}

	@Override
	public IIcon getModelIcon(int icon, int meta) {
		return etfuturum$icons[icon];
	}

	@Override
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg); //The front
		etfuturum$icons = new IIcon[]{reg.registerIcon(getTextureName() + "_side"), blockIcon, reg.registerIcon(getTextureName() + "_back"), reg.registerIcon(getTextureName() + "_conditional")};
	}
}
