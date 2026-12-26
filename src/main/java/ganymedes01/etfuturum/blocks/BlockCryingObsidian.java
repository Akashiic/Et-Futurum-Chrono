package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlockCryingObsidian extends BaseBlock {

	public BlockCryingObsidian() {
		super(Material.rock);
		setNames("crying_obsidian");
		Utils.setLightLevel(this, 10);
	}

	private static double getOffset(int direction, Random random) {
		return direction == 0 ? random.nextDouble() : 0.5D + direction * 0.6D;
	}

	@Override
	public int getMobilityFlag() {
		return 2; //Pistons can't move it
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (random.nextInt(5) != 0) {
			return;
		}
		ForgeDirection side = ForgeDirection.getOrientation(random.nextInt(6));
		if (side != ForgeDirection.UP && !world.isSideSolid(x + side.offsetX, y + side.offsetY, z + side.offsetZ, side.getOpposite())) {
			CustomParticles.spawnObsidianTear(world, x + getOffset(side.offsetX, random), y + getOffset(side.offsetY, random), z + getOffset(side.offsetZ, random));
		}
	}
}
