package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;

/**
 * Base for blocks that use a {@link ganymedes01.etfuturum.client.model.quad.QuadModel} and have a shape made of boxes.
 */
public abstract class BlockQuadModel extends BaseBlock implements IQuadModelBlock {

	protected static final float[][] FULL_CUBE = {{0, 0, 0, 16, 16, 16}};

	private final String[] textures;
	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	/**
	 * @param textures The textures for the numbers of the icons in the model. The first one is used for the particles.
	 */
	protected BlockQuadModel(Material material, String name, String... textures) {
		super(material);
		this.textures = textures;
		setNames(name);
	}

	/**
	 * @return The boxes the block is made of, in pixels
	 */
	protected abstract float[][] getBoxes(IBlockAccess world, int x, int y, int z);

	protected float[][] getCollisionBoxes(World world, int x, int y, int z) {
		return getBoxes(world, x, y, z);
	}

	/**
	 * @return What can be selected, if it is not the same as what entities collide with
	 */
	public float[][] getOutlineBoxes(IBlockAccess world, int x, int y, int z) {
		return getBoxes(world, x, y, z);
	}

	private void setBounds(float[] box) {
		setBlockBounds(box[0] / 16, box[1] / 16, box[2] / 16, box[3] / 16, box[4] / 16, box[5] / 16);
	}

	private static AxisAlignedBB getBox(float[] box, int x, int y, int z) {
		return AxisAlignedBB.getBoundingBox(x + box[0] / 16, y + box[1] / 16, z + box[2] / 16, x + box[3] / 16, y + box[4] / 16, z + box[5] / 16);
	}

	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list, Entity entity) {
		for (float[] box : getCollisionBoxes(world, x, y, z)) {
			AxisAlignedBB bounds = getBox(box, x, y, z);
			if (mask.intersectsWith(bounds)) {
				list.add(bounds);
			}
		}
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		AxisAlignedBB bounds = null;
		for (float[] box : getCollisionBoxes(world, x, y, z)) {
			bounds = bounds == null ? getBox(box, x, y, z) : bounds.func_111270_a/*union*/(getBox(box, x, y, z));
		}
		return bounds;
	}

	@Override
	public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 start, Vec3 end) {
		MovingObjectPosition closest = null;
		double closestDistance = 0;
		for (float[] box : getOutlineBoxes(world, x, y, z)) {
			MovingObjectPosition hit = getBox(box, x, y, z).calculateIntercept(start, end);
			if (hit != null) {
				double distance = hit.hitVec.squareDistanceTo(start);
				if (closest == null || distance < closestDistance) {
					closest = new MovingObjectPosition(x, y, z, hit.sideHit, hit.hitVec);
					closestDistance = distance;
				}
			}
		}
		return closest;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		float[] union = null;
		for (float[] box : getBoxes(world, x, y, z)) {
			if (union == null) {
				union = box.clone();
				continue;
			}
			for (int i = 0; i < 3; i++) {
				union[i] = Math.min(union[i], box[i]);
				union[i + 3] = Math.max(union[i + 3], box[i + 3]);
			}
		}
		if (union != null) {
			setBounds(union);
		}
	}

	/**
	 * Changes the metadata, and the light if it depends on it.
	 */
	protected static void setMetadataAndLight(World world, int x, int y, int z, int meta) {
		world.setBlockMetadataWithNotify(x, y, z, meta, 3);
		world.func_147451_t/*updateAllLightTypes*/(x, y, z);
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public int getRenderType() {
		return getItemModel() == null ? RenderIDs.QUAD_MODEL_2D_ITEM : RenderIDs.QUAD_MODEL;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return getItemModel() == null ? getTextureName() : null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icons[icon];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[textures.length];
		for (int i = 0; i < textures.length; i++) {
			icons[i] = reg.registerIcon(textures[i]);
		}
		blockIcon = icons[0];
	}
}
