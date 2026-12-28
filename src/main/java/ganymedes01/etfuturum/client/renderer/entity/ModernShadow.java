package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.entities.EntityArmadillo;
import ganymedes01.etfuturum.entities.EntityCamel;
import ganymedes01.etfuturum.entities.EntityDolphin;
import ganymedes01.etfuturum.entities.EntityGoat;
import ganymedes01.etfuturum.entities.EntityHappyGhast;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.entities.EntitySulfurCube;
import ganymedes01.etfuturum.entities.EntityTurtle;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * The round shadow under entities as in the newer versions. It starts at the feet, also for the own player, who has none in
 * 1.7.10, and is on all full blocks, like glass and leaves.
 */
public final class ModernShadow {

	private static final float SLIME_RADIUS = 0.25F;
	private static final int MIN_LIGHT = 4;
	/** The position of the own player is that of its eyes, which puts its feet slightly into the ground. */
	private static final double TOLERANCE = 0.001D;
	private static final List<AxisAlignedBB> BOXES = new ArrayList<>();

	private ModernShadow() {
	}

	/**
	 * The texture of the shadow has to be bound.
	 *
	 * @param x        Where the entity is drawn
	 * @param radius   Of the renderer
	 * @param strength Less if it is far away
	 */
	public static void render(Entity entity, double x, double y, double z, float radius, float strength, float partialTicks) {
		World world = entity.worldObj;
		float size = getRadius(entity, radius);
		if (world == null || size <= 0) {
			return;
		}
		double toFeet = entity.ySize - entity.yOffset;
		double worldX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
		double worldY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks + toFeet;
		double worldZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
		int maxX = MathHelper.floor_double(worldX + size);
		int maxY = MathHelper.floor_double(worldY + TOLERANCE);
		int maxZ = MathHelper.floor_double(worldZ + size);
		int minY = MathHelper.floor_double(worldY - Math.min(strength * 2 - 1, size));

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDepthMask(false);
		//Weak ones would be gone
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
		GL11.glPolygonOffset(-1, -10);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setNormal(0, 1, 0);
		for (int blockX = MathHelper.floor_double(worldX - size); blockX <= maxX; blockX++) {
			for (int blockZ = MathHelper.floor_double(worldZ - size); blockZ <= maxZ; blockZ++) {
				for (int blockY = minY; blockY <= maxY; blockY++) {
					int light = world.getBlockLightValue(blockX, blockY, blockZ);
					if (light < MIN_LIGHT || !isFull(world, blockX, blockY - 1, blockZ)) {
						continue;
					}
					double alpha = (strength - (worldY - blockY) * 0.5D) * 0.5D * world.provider.lightBrightnessTable[light];
					if (alpha <= 0) {
						continue;
					}
					tessellator.setColorRGBA_F(1, 1, 1, (float) Math.min(1, alpha));
					double fromX = blockX - worldX;
					double fromZ = blockZ - worldZ;
					double top = y + toFeet + blockY - worldY;
					addVertex(tessellator, x, top, z, fromX, fromZ, size);
					addVertex(tessellator, x, top, z, fromX, fromZ + 1, size);
					addVertex(tessellator, x, top, z, fromX + 1, fromZ + 1, size);
					addVertex(tessellator, x, top, z, fromX + 1, fromZ, size);
				}
			}
		}
		tessellator.draw();
		GL11.glPolygonOffset(0, 0);
		GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
	}

	private static void addVertex(Tessellator tessellator, double x, double y, double z, double offsetX, double offsetZ, float radius) {
		tessellator.addVertexWithUV(x + offsetX, y, z + offsetZ, 0.5D - offsetX / 2 / radius, 0.5D - offsetZ / 2 / radius);
	}

	private static float getRadius(Entity entity, float radius) {
		if (!(entity instanceof EntityLiving living)) {
			return radius;
		}
		if (entity instanceof EntitySlime slime) {
			return radius == SLIME_RADIUS ? radius * slime.getSlimeSize() : radius;
		}
		radius *= living.getRenderSizeModifier();
		return living.isChild() ? radius * getBabyScale(entity) : radius;
	}

	private static float getBabyScale(Entity entity) {
		if (entity instanceof EntitySulfurCube) {
			return 1;
		}
		if (entity instanceof EntityCamel || entity instanceof EntityArmadillo) {
			return 0.6F;
		}
		if (entity instanceof EntityHappyGhast) {
			return 0.2375F;
		}
		if (entity instanceof EntityDolphin) {
			return 0.65F;
		}
		if (entity instanceof EntityGoat) {
			return 0.55F;
		}
		if (entity instanceof EntityStrider || entity instanceof EntityTurtle) {
			return 0.25F;
		}
		return 0.5F;
	}

	/**
	 * If something can stand everywhere on top of the block, and it has no holes.
	 */
	private static boolean isFull(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block.isOpaqueCube()) {
			return true;
		}
		if (block.getRenderType() == -1 || !block.getMaterial().isSolid()) {
			return false;
		}
		BOXES.clear();
		block.addCollisionBoxesToList(world, x, y, z, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1), BOXES, null);
		if (BOXES.size() != 1) {
			return false;
		}
		AxisAlignedBB box = BOXES.get(0);
		return box.minX <= x && box.minY <= y && box.minZ <= z && box.maxX >= x + 1 && box.maxY == y + 1 && box.maxZ >= z + 1;
	}
}
