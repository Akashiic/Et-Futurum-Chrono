package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.blocks.BlockMobHead;
import ganymedes01.etfuturum.client.model.ModelMobHead;
import ganymedes01.etfuturum.tileentities.TileEntityMobHead;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Renders the heads in the world, as items and as helmets.
 */
public class TileEntityMobHeadRenderer extends TileEntitySpecialRenderer implements IItemRenderer {

	private static final ResourceLocation DRAGON_TEXTURE = new ResourceLocation("textures/entity/enderdragon/dragon.png");
	private static final ResourceLocation PIGLIN_TEXTURE = new ResourceLocation("textures/entity/piglin_head.png");
	private static final int HELMET_SLOT = 4;
	private static final float HELMET_SCALE = 1.9F;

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
		render(block.isDragon(), head.getAnimation(partialTicks));
		GL11.glPopMatrix();
	}

	/**
	 * The origin is the middle of the lower side, and it looks to the north.
	 */
	private void render(boolean isDragon, float animation) {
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

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type != ItemRenderType.FIRST_PERSON_MAP;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return true;
	}

	private static boolean isHelmet(ItemRenderType type, ItemStack stack, Object... data) {
		return type == ItemRenderType.EQUIPPED && data.length > 1 && data[1] instanceof EntityLivingBase entity && entity.getEquipmentInSlot(HELMET_SLOT) == stack && entity.getHeldItem() != stack;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		boolean isDragon = ((BlockMobHead) Block.getBlockFromItem(stack.getItem())).isDragon();
		GL11.glPushMatrix();
		if (isHelmet(type, stack, data)) {
			GL11.glTranslatef(0.5F, 0.5F, 0.5F);
			GL11.glScalef(HELMET_SCALE, HELMET_SCALE, HELMET_SCALE);
			GL11.glRotatef(-90, 0, 1, 0);
			GL11.glTranslatef(0, -0.21F, 0);
		} else {
			if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
				GL11.glTranslatef(0.5F, 0.25F, 0.5F);
			} else {
				GL11.glTranslatef(0, isDragon ? -0.25F : -0.375F, 0);
			}
			if (isDragon) {
				GL11.glTranslatef(0, 0, 0.2F);
				GL11.glScalef(0.7F, 0.7F, 0.7F);
			} else if (type == ItemRenderType.INVENTORY) {
				GL11.glScalef(1.4F, 1.4F, 1.4F);
			}
		}
		render(isDragon, 0);
		GL11.glPopMatrix();
	}
}
