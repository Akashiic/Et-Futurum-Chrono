package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.entities.EntityBee;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Opens at night and closes in the morning. One that changes makes the ones around it change as well.
 */
public class BlockEyeblossom extends BaseFlower implements IQuadModelBlock {

	private static final int RANGE = 3;
	private static final int VERTICAL_RANGE = 2;
	private static final int IDLE_SOUND_CHANCE = 700;
	private static final int BEE_POISON_DURATION = 25;
	private static final int OPEN_COLOR = 0xFC7812;
	private static final int CLOSED_COLOR = 0x5F5F5F;

	private final boolean open;

	@SideOnly(Side.CLIENT)
	private IIcon emissiveIcon;

	public BlockEyeblossom(boolean open) {
		this.open = open;
		setNames(open ? "open_eyeblossom" : "closed_eyeblossom");
		setTickRandomly(true);
	}

	private static Block getBlock(boolean open) {
		return (open ? ModBlocks.OPEN_EYEBLOSSOM : ModBlocks.CLOSED_EYEBLOSSOM).get();
	}

	/**
	 * The random ticks have the same method, but they play the longer sound. They can not be told apart from the ticks that were scheduled by
	 * another flower, so {@link #changeWithNeighbors} plays the short sound for all of them but the first one.
	 */
	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		super.updateTick(world, x, y, z, random);
		if (world.isRemote || world.getBlock(x, y, z) != this || world.provider.hasNoSky || world.provider.isHellWorld || world.isDaytime() != open) {
			return;
		}
		boolean causedByNeighbor = changeWithNeighbors(world, x, y, z, random);
		String sound = (open ? ":block.eyeblossom.close" : ":block.eyeblossom.open") + (causedByNeighbor ? "" : "_long");
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + sound, 1.0F, 1.0F);
	}

	/**
	 * @return true if a flower nearby has already changed
	 */
	private boolean changeWithNeighbors(World world, int x, int y, int z, Random random) {
		Block newBlock = getBlock(!open);
		world.setBlock(x, y, z, newBlock);
		world.addBlockEvent(x, y, z, newBlock, 0, 0);
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x, y, z, null, this);

		boolean neighborChanged = false;
		for (int offX = -RANGE; offX <= RANGE; offX++) {
			for (int offY = -VERTICAL_RANGE; offY <= VERTICAL_RANGE; offY++) {
				for (int offZ = -RANGE; offZ <= RANGE; offZ++) {
					if ((offX | offY | offZ) == 0 || !world.blockExists(x + offX, y + offY, z + offZ)) {
						continue;
					}
					Block neighbor = world.getBlock(x + offX, y + offY, z + offZ);
					if (neighbor == this) {
						double distance = Math.sqrt(offX * offX + offY * offY + offZ * offZ);
						world.scheduleBlockUpdate(x + offX, y + offY, z + offZ, this, MathHelper.getRandomIntegerInRange(random, (int) (distance * 5), (int) (distance * 10)));
					} else if (neighbor == newBlock) {
						neighborChanged = true;
					}
				}
			}
		}
		return neighborChanged;
	}

	/**
	 * Shows the particle that rises from a flower that has just changed into this one.
	 */
	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
		if (world.isRemote) {
			CustomParticles.spawnEyeblossomTrail(world, x + 0.5D, y + 0.5D, z + 0.5D, open ? OPEN_COLOR : CLOSED_COLOR);
		}
		return true;
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && world.difficultySetting != EnumDifficulty.PEACEFUL && entity instanceof EntityBee bee && !bee.isPotionActive(Potion.poison)) {
			bee.addPotionEffect(new PotionEffect(Potion.poison.id, BEE_POISON_DURATION));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (open && random.nextInt(IDLE_SOUND_CHANCE) == 0 && world.getBlock(x, y - 1, z) == ModBlocks.PALE_MOSS_BLOCK.get()) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.eyeblossom.idle", 1.0F, 1.0F, false);
		}
	}

	@Override
	public int getRenderType() {
		return open ? RenderIDs.QUAD_MODEL_2D_ITEM : super.getRenderType();
	}

	@Override
	public PlantOffset getModelOffset() {
		return PlantOffset.HORIZONTAL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return PlantModels.EMISSIVE_CROSS;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icon == 1 ? emissiveIcon : blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		if (open) {
			emissiveIcon = reg.registerIcon(getTextureName() + "_emissive");
		}
	}
}
