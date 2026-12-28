package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBreakable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Cracks when something walks on it until it breaks. The first two bits of the metadata are how cracked it is, the third one is set for a moment after each step.
 */
public class BlockBrittleIce extends BlockBreakable {

	private static final int MAX_AGE = 3;
	private static final int COOLDOWN = 4;
	private static final int COOLDOWN_TICKS = 24;

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockBrittleIce() {
		super("brittle_ice", Material.ice, false);
		this.slipperiness = 0.98F;
		this.setHardness(0.5F);
		this.setLightOpacity(3);
		this.setHarvestLevel("pickaxe", 0);
		Utils.setBlockSound(this, ModSounds.soundBrittleIce);
		this.setBlockName(Utils.getUnlocalisedName("brittle_ice"));
		this.setBlockTextureName("brittle_ice");
		this.setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	/**
	 * Has to be called on the server in each tick in which the entity stands on the block.
	 */
	public void onSteppedOn(World world, int x, int y, int z, EntityLivingBase entity) {
		if (!(entity instanceof EntityPlayer) && !world.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			return;
		}
		if ((world.getBlockMetadata(x, y, z) & COOLDOWN) != 0 || entity instanceof EntityPlayer && !world.canMineBlock((EntityPlayer) entity, x, y, z)) {
			return;
		}
		if (crack(world, x, y, z)) {
			for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
				int neighborX = x + direction.offsetX;
				int neighborY = y + direction.offsetY;
				int neighborZ = z + direction.offsetZ;
				if (world.getBlock(neighborX, neighborY, neighborZ) == this) {
					crack(world, neighborX, neighborY, neighborZ);
				}
			}
		}
	}

	/**
	 * @return true if the block broke
	 */
	private boolean crack(World world, int x, int y, int z) {
		int age = world.getBlockMetadata(x, y, z) & MAX_AGE;
		if (age == MAX_AGE) {
			world.func_147480_a/*destroyBlock*/(x, y, z, false);
			return true;
		}
		world.setBlockMetadataWithNotify(x, y, z, age + 1 | COOLDOWN, 2);
		world.scheduleBlockUpdate(x, y, z, this, COOLDOWN_TICKS);
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MODERN_ASSET_VER + ":block.brittle_ice.crack", 1.0F, 1.0F);
		if (age == 0 && world instanceof WorldServer) {
			((WorldServer) world).func_147487_a/*spawnParticle*/("blockcrack_" + Block.getIdFromBlock(this) + "_0", x + 0.5D, y + 1.0D, z + 0.5D, 20, 0.25D, 0.0D, 0.25D, 0.05D);
		}
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x, y, z, null, this);
		return false;
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		int meta = world.getBlockMetadata(x, y, z);
		if ((meta & COOLDOWN) != 0) {
			world.setBlockMetadataWithNotify(x, y, z, meta & MAX_AGE, 4);
		}
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public int quantityDropped(Random random) {
		return 0;
	}

	@Override
	protected boolean canSilkHarvest() {
		return true;
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z) {
		return Item.getItemFromBlock(this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderBlockPass() {
		return 1;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return icons[meta & MAX_AGE];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[MAX_AGE + 1];
		for (int i = 0; i < icons.length; i++) {
			icons[i] = reg.registerIcon(getTextureName() + "_" + i);
		}
		blockIcon = icons[0];
	}

	@Override
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}
}
