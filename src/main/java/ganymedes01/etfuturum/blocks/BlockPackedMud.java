package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

public class BlockPackedMud extends BaseSubtypesBlock {

	public BlockPackedMud() {
		super(Material.rock, "packed_mud", "mud_bricks");
		setHardness(1);
		setResistance(3);
		setHarvestLevel("pickaxe", 0);
		setCreativeTab(EtFuturum.creativeTabBlocks);
		setBlockSound(ModSounds.soundPackedMud);
	}

	/**
	 * The hand is not slowed down because of the material. Only the bricks need a tool.
	 */
	@Override
	public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
		float speed = super.getPlayerRelativeBlockHardness(player, world, x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		return meta == 0 && !ForgeHooks.canHarvestBlock(this, player, meta) ? speed * 100 / 30 : speed;
	}

	@Override
	public float getBlockHardness(World world, int x, int y, int z) {
		if (world.getBlockMetadata(x, y, z) == 1) {
			return 1.5F;
		}
		return blockHardness;
	}

	@Override
	public boolean canHarvestBlock(EntityPlayer player, int meta) {
		return meta == 0 || super.canHarvestBlock(player, meta);
	}
}
