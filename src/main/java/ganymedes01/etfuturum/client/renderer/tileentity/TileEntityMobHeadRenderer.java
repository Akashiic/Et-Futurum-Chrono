package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.blocks.BlockMobHead;
import ganymedes01.etfuturum.client.model.ModelMobHead;
import ganymedes01.etfuturum.tileentities.TileEntityMobHead;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Renders the heads in the world. ItemMobHeadRenderer has the items.
 */
public class TileEntityMobHeadRenderer extends TileEntitySpecialRenderer {

	private static final ResourceLocation DRAGON_TEXTURE = new ResourceLocation("textures/entity/enderdragon/dragon.png");
	private static final ResourceLocation PIGLIN_TEXTURE = new ResourceLocation("textures/entity/piglin_head.png");

	private final ModelMobHead dragon = new ModelMobHead.Dragon();
	private final ModelMobHead piglin = new ModelMobHead.Piglin();

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile.getBlockType() instanceof BlockMobHead block)) {
			return;
		}
		TileEntityMobHead head = (TileEntityMobHead) tile;
		GL11.glPushMatrix();
		int facing = BlockMobHead.getWallFacing(tile.getBlockMetadata());
		if (facing < 0) {
			GL11.glTranslated(x + 0.5D, y, z + 0.5D);
			GL11.glRotatef(-22.5F * head.getRotation(), 0, 1, 0);
		} else {
			GL11.glTranslated(x + 0.5D, y + 0.25D, z + 0.5D);
			GL11.glRotatef(-90 * facing, 0, 1, 0);
			GL11.glTranslatef(0, 0, 0.25F);
		}
		renderHead(block.isDragon(), head.getAnimation(partialTicks));
		GL11.glPopMatrix();
	}

	/**
	 * The origin is the middle of the lower side, and it looks to the north.
	 */
	public void renderHead(boolean isDragon, float animation) {
		bindTexture(isDragon ? DRAGON_TEXTURE : PIGLIN_TEXTURE);
		GL11.glPushMatrix();
		GL11.glScalef(-1, -1, 1);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_CULL_FACE);
		(isDragon ? dragon : piglin).render(animation);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}
}
