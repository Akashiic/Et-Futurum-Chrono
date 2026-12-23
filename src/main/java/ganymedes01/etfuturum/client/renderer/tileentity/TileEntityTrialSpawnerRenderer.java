package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.tileentities.TileEntityTrialSpawner;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

/**
 * Shows the mob that is spawned, turning around in the block.
 */
public class TileEntityTrialSpawnerRenderer extends TileEntitySpecialRenderer {

	private static final float SIZE = 0.53125F;
	private static final float CENTER = 0.4F;
	private static final float SPIN_SPEED = 10;
	private static final float TILT = -30;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		TileEntityTrialSpawner spawner = (TileEntityTrialSpawner) tile;
		Entity entity = spawner.getDisplayEntity();
		if (entity == null) {
			return;
		}
		float scale = SIZE / Math.max(1, Math.max(entity.width, entity.height));
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + CENTER, z + 0.5D);
		GL11.glRotatef(spawner.getSpin(partialTicks) * SPIN_SPEED, 0, 1, 0);
		GL11.glTranslatef(0, -0.2F, 0);
		GL11.glRotatef(TILT, 1, 0, 0);
		GL11.glScalef(scale, scale, scale);
		entity.setWorld(tile.getWorldObj());
		entity.setLocationAndAngles(tile.xCoord + 0.5D, tile.yCoord, tile.zCoord + 0.5D, 0, 0);
		RenderManager.instance.renderEntityWithPosYaw(entity, 0, 0, 0, 0, partialTicks);
		GL11.glPopMatrix();
	}
}
