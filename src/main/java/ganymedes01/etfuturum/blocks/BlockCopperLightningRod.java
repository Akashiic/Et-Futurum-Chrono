package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockCopperLightningRod extends BlockLightningRod implements IDegradableStages {

	private final int stage;

	public BlockCopperLightningRod(int stage) {
		super(IDegradableStages.getName(stage, "lightning_rod"));
		this.stage = stage;
		setBlockTextureName(IDegradableStages.getTextureName(stage, "lightning_rod"));
		setTickRandomly(IDegradableStages.canDegrade(stage));
	}

	@Override
	public ModBlocks[] getStages() {
		return ModBlocks.LIGHTNING_ROD_STAGES;
	}

	@Override
	public int getStage() {
		return stage;
	}

	/**
	 * The update that turns the power off is scheduled for the old block, so the new one can't start powered.
	 */
	@Override
	public int getFinalCopperMeta(IBlockAccess world, int x, int y, int z, int meta, int worldMeta) {
		return worldMeta & ~POWERED;
	}

	@Override
	public void setCopperBlock(Block newBlock, int newMeta, World world, int x, int y, int z) {
		world.setBlock(x, y, z, newBlock, newMeta, 3);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if (isPowered(world.getBlockMetadata(x, y, z))) {
			super.updateTick(world, x, y, z, rand);
		} else {
			tickDegradation(world, x, y, z, rand);
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
		return tryWaxOnWaxOff(world, x, y, z, player);
	}
}
