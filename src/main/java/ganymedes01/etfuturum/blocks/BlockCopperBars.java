package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.BlockPane;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.util.Random;

public class BlockCopperBars extends BlockPane implements IDegradableStages {

	private final int stage;

	public BlockCopperBars(int stage) {
		super(IDegradableStages.getTextureName(stage, "copper_bars"), IDegradableStages.getTextureName(stage, "copper_bars"), Material.iron, true);
		this.stage = stage;
		setBlockName(Utils.getUnlocalisedName(IDegradableStages.getName(stage, "copper_bars")));
		Utils.setBlockSound(this, ModSounds.soundCopper);
		setHardness(5.0F);
		setResistance(10.0F);
		setTickRandomly(IDegradableStages.canDegrade(stage));
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	@Override
	public ModBlocks[] getStages() {
		return ModBlocks.COPPER_BARS_STAGES;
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
