package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelSulfurCube;
import ganymedes01.etfuturum.entities.EntitySulfurCube;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class SulfurCubeRenderer extends RenderLiving {

	private static final ResourceLocation SHELL = getTexture("outer");
	private static final ResourceLocation CORE = getTexture("inner");
	private static final ResourceLocation SMALL_SHELL = getTexture("outer_small");
	private static final ResourceLocation SMALL_CORE = getTexture("inner_small");

	private final ModelSulfurCube adultModel = new ModelSulfurCube(false);
	private final ModelSulfurCube babyModel = new ModelSulfurCube(true);
	private final RenderBlocks blocks = new RenderBlocks();

	private float partialTicks;

	public SulfurCubeRenderer() {
		super(null, 0.5F);
		mainModel = adultModel;
	}

	private static ResourceLocation getTexture(String name) {
		return new ResourceLocation("textures/entity/sulfur_cube_" + name + ".png");
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = entity.isChild() ? babyModel : adultModel;
		shadowSize = entity.isChild() ? 0.25F : 0.5F;
		this.partialTicks = partialTicks;
		super.doRender(entity, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
		EntitySulfurCube cube = (EntitySulfurCube) entity;
		if (!cube.hasBlock()) {
			float squish = (cube.prevSquish + (cube.squish - cube.prevSquish) * partialTicks) / (cube.isChild() ? 1.5F : 2);
			float width = 1 / (squish + 1);
			GL11.glScalef(width, 1 / width, width);
		}
		float fuse = cube.getFuse() - partialTicks + 1;
		if (cube.isPrimed() && fuse < 10) {
			float progress = 1 - Math.max(fuse, 0) / 10;
			float scale = 1 + progress * progress * progress * progress * 0.3F;
			GL11.glScalef(scale, scale, scale);
		}
		GL11.glTranslatef(0, cube.isChild() ? 1.184F : 0.924F, 0);
	}

	@Override
	protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float ticks, float yaw, float pitch, float scale) {
		EntitySulfurCube cube = (EntitySulfurCube) entity;
		ModelSulfurCube model = (ModelSulfurCube) mainModel;
		ItemStack content = cube.getBlock();
		if (content != null) {
			renderBlock(cube, Block.getBlockFromItem(content.getItem()), content.getItem().getMetadata(content.getItemDamage()));
		}
		OpenGLHelper.enableBlend();
		OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		if (content == null && !cube.isInvisible()) {
			bindTexture(cube.isChild() ? SMALL_CORE : CORE);
			model.renderCore(scale);
		}
		model.onlyShell = true;
		super.renderModel(entity, limbSwing, limbSwingAmount, ticks, yaw, pitch, scale);
		model.onlyShell = false;
		OpenGLHelper.disableBlend();
	}

	private void renderBlock(EntitySulfurCube cube, Block block, int meta) {
		GL11.glPushMatrix();
		GL11.glRotatef(180, 1, 0, 0);
		if (cube.isChild()) {
			GL11.glScalef(0.5F, 0.5F, 0.5F);
		}
		GL11.glTranslatef(0, -0.018F, 0);
		bindTexture(TextureMap.locationBlocksTexture);
		blocks.renderBlockAsItem(block, meta, 1);
		float fuse = cube.getFuse() - partialTicks + 1;
		if (cube.isPrimed() && (int) (fuse / 5) % 2 == 0) {
			GL11.glDisable(GL11.GL_TEXTURE_2D);
			GL11.glDisable(GL11.GL_LIGHTING);
			OpenGLHelper.enableBlend();
			OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_DST_ALPHA);
			GL11.glColor4f(1, 1, 1, 0.8F);
			GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
			GL11.glPolygonOffset(-3, -3);
			blocks.renderBlockAsItem(block, meta, 1);
			GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
			OpenGLHelper.disableBlend();
			GL11.glEnable(GL11.GL_LIGHTING);
			GL11.glEnable(GL11.GL_TEXTURE_2D);
		}
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return ((EntitySulfurCube) entity).isChild() ? SMALL_SHELL : SHELL;
	}
}
