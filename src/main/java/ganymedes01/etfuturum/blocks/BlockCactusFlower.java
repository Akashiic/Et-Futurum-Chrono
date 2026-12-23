package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockFarmland;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockCactusFlower extends BlockSmallPlant {

	public BlockCactusFlower() {
		super("cactus_flower", ModSounds.soundCactusFlower, false, 14, 12);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		Block ground = world.getBlock(x, y - 1, z);
		return ground instanceof BlockCactus || ground instanceof BlockFarmland || world.isSideSolid(x, y - 1, z, ForgeDirection.UP);
	}

	@Override
	public double getMaxModelOffset() {
		return 0;
	}
}
