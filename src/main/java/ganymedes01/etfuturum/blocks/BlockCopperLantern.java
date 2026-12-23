package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.util.Random;

public class BlockCopperLantern extends BlockLantern implements IDegradableStages {

	private final int stage;

	public BlockCopperLantern(int stage) {
		super(IDegradableStages.getName(stage, "copper_lantern"), 15);
		this.stage = stage;
		setBlockTextureName(IDegradableStages.getTextureName(stage, "copper_lantern"));
		setResistance(5.85F);
		setTickRandomly(IDegradableStages.canDegrade(stage));
	}

	@Override
	public ModBlocks[] getStages() {
		return ModBlocks.COPPER_LANTERN_STAGES;
	}

	@Override
	public int getStage() {
		return stage;
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		tickDegradation(world, x, y, z, rand);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
		return tryWaxOnWaxOff(world, x, y, z, player);
	}
}
