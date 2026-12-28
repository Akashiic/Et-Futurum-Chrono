package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelShulker;
import ganymedes01.etfuturum.entities.EntityShulker;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class ShulkerRenderer extends RenderLiving {

	public static final ResourceLocation[] SHULKER_ENDERGOLEM_TEXTURES = new ResourceLocation[]{
			new ResourceLocation("textures/entity/shulker/shulker.png"),
			new ResourceLocation("textures/entity/shulker/shulker_white.png"), new ResourceLocation("textures/entity/shulker/shulker_orange.png"),
			new ResourceLocation("textures/entity/shulker/shulker_magenta.png"), new ResourceLocation("textures/entity/shulker/shulker_light_blue.png"),
			new ResourceLocation("textures/entity/shulker/shulker_yellow.png"), new ResourceLocation("textures/entity/shulker/shulker_lime.png"),
			new ResourceLocation("textures/entity/shulker/shulker_pink.png"), new ResourceLocation("textures/entity/shulker/shulker_gray.png"),
			new ResourceLocation("textures/entity/shulker/shulker_light_gray.png"), new ResourceLocation("textures/entity/shulker/shulker_cyan.png"),
			new ResourceLocation("textures/entity/shulker/shulker_purple.png"), new ResourceLocation("textures/entity/shulker/shulker_blue.png"),
			new ResourceLocation("textures/entity/shulker/shulker_brown.png"), new ResourceLocation("textures/entity/shulker/shulker_green.png"),
			new ResourceLocation("textures/entity/shulker/shulker_red.png"), new ResourceLocation("textures/entity/shulker/shulker_black.png"),

			new ResourceLocation("ironshulkerbox:textures/model/vanilla/shulker_iron.png"),
			new ResourceLocation("ironshulkerbox:textures/model/white/shulker_white_iron.png"), new ResourceLocation("ironshulkerbox:textures/model/orange/shulker_orange_iron.png"),
			new ResourceLocation("ironshulkerbox:textures/model/magenta/shulker_magenta_iron.png"), new ResourceLocation("ironshulkerbox:textures/model/light_blue/shulker_light_blue_iron.png"),
			new ResourceLocation("ironshulkerbox:textures/model/yellow/shulker_yellow_iron.png"), new ResourceLocation("ironshulkerbox:textures/model/lime/shulker_lime_iron.png"),
			new ResourceLocation("ironshulkerbox:textures/model/pink/shulker_pink_iron.png"), new ResourceLocation("ironshulkerbox:textures/model/gray/shulker_gray_iron.png"),
			new ResourceLocation("ironshulkerbox:textures/model/light_gray/shulker_light_gray_iron.png"), new ResourceLocation("ironshulkerbox:textures/model/cyan/shulker_cyan_iron.png"),
			new ResourceLocation("ironshulkerbox:textures/model/purple/shulker_purple_iron.png"), new ResourceLocation("ironshulkerbox:textures/model/blue/shulker_blue_iron.png"),
			new ResourceLocation("ironshulkerbox:textures/model/brown/shulker_brown_iron.png"), new ResourceLocation("ironshulkerbox:textures/model/green/shulker_green_iron.png"),
			new ResourceLocation("ironshulkerbox:textures/model/red/shulker_red_iron.png"), new ResourceLocation("ironshulkerbox:textures/model/black/shulker_black_iron.png"),

			new ResourceLocation("ironshulkerbox:textures/model/vanilla/shulker_gold.png"),
			new ResourceLocation("ironshulkerbox:textures/model/white/shulker_white_gold.png"), new ResourceLocation("ironshulkerbox:textures/model/orange/shulker_orange_gold.png"),
			new ResourceLocation("ironshulkerbox:textures/model/magenta/shulker_magenta_gold.png"), new ResourceLocation("ironshulkerbox:textures/model/light_blue/shulker_light_blue_gold.png"),
			new ResourceLocation("ironshulkerbox:textures/model/yellow/shulker_yellow_gold.png"), new ResourceLocation("ironshulkerbox:textures/model/lime/shulker_lime_gold.png"),
			new ResourceLocation("ironshulkerbox:textures/model/pink/shulker_pink_gold.png"), new ResourceLocation("ironshulkerbox:textures/model/gray/shulker_gray_gold.png"),
			new ResourceLocation("ironshulkerbox:textures/model/light_gray/shulker_light_gray_gold.png"), new ResourceLocation("ironshulkerbox:textures/model/cyan/shulker_cyan_gold.png"),
			new ResourceLocation("ironshulkerbox:textures/model/purple/shulker_purple_gold.png"), new ResourceLocation("ironshulkerbox:textures/model/blue/shulker_blue_gold.png"),
			new ResourceLocation("ironshulkerbox:textures/model/brown/shulker_brown_gold.png"), new ResourceLocation("ironshulkerbox:textures/model/green/shulker_green_gold.png"),
			new ResourceLocation("ironshulkerbox:textures/model/red/shulker_red_gold.png"), new ResourceLocation("ironshulkerbox:textures/model/black/shulker_black_gold.png"),

			new ResourceLocation("ironshulkerbox:textures/model/vanilla/shulker_diamond.png"),
			new ResourceLocation("ironshulkerbox:textures/model/white/shulker_white_diamond.png"), new ResourceLocation("ironshulkerbox:textures/model/orange/shulker_orange_diamond.png"),
			new ResourceLocation("ironshulkerbox:textures/model/magenta/shulker_magenta_diamond.png"), new ResourceLocation("ironshulkerbox:textures/model/light_blue/shulker_light_blue_diamond.png"),
			new ResourceLocation("ironshulkerbox:textures/model/yellow/shulker_yellow_diamond.png"), new ResourceLocation("ironshulkerbox:textures/model/lime/shulker_lime_diamond.png"),
			new ResourceLocation("ironshulkerbox:textures/model/pink/shulker_pink_diamond.png"), new ResourceLocation("ironshulkerbox:textures/model/gray/shulker_gray_diamond.png"),
			new ResourceLocation("ironshulkerbox:textures/model/light_gray/shulker_light_gray_diamond.png"), new ResourceLocation("ironshulkerbox:textures/model/cyan/shulker_cyan_diamond.png"),
			new ResourceLocation("ironshulkerbox:textures/model/purple/shulker_purple_diamond.png"), new ResourceLocation("ironshulkerbox:textures/model/blue/shulker_blue_diamond.png"),
			new ResourceLocation("ironshulkerbox:textures/model/brown/shulker_brown_diamond.png"), new ResourceLocation("ironshulkerbox:textures/model/green/shulker_green_diamond.png"),
			new ResourceLocation("ironshulkerbox:textures/model/red/shulker_red_diamond.png"), new ResourceLocation("ironshulkerbox:textures/model/black/shulker_black_diamond.png"),

			new ResourceLocation("ironshulkerbox:textures/model/vanilla/shulker_copper.png"),
			new ResourceLocation("ironshulkerbox:textures/model/white/shulker_white_copper.png"), new ResourceLocation("ironshulkerbox:textures/model/orange/shulker_orange_copper.png"),
			new ResourceLocation("ironshulkerbox:textures/model/magenta/shulker_magenta_copper.png"), new ResourceLocation("ironshulkerbox:textures/model/light_blue/shulker_light_blue_copper.png"),
			new ResourceLocation("ironshulkerbox:textures/model/yellow/shulker_yellow_copper.png"), new ResourceLocation("ironshulkerbox:textures/model/lime/shulker_lime_copper.png"),
			new ResourceLocation("ironshulkerbox:textures/model/pink/shulker_pink_copper.png"), new ResourceLocation("ironshulkerbox:textures/model/gray/shulker_gray_copper.png"),
			new ResourceLocation("ironshulkerbox:textures/model/light_gray/shulker_light_gray_copper.png"), new ResourceLocation("ironshulkerbox:textures/model/cyan/shulker_cyan_copper.png"),
			new ResourceLocation("ironshulkerbox:textures/model/purple/shulker_purple_copper.png"), new ResourceLocation("ironshulkerbox:textures/model/blue/shulker_blue_copper.png"),
			new ResourceLocation("ironshulkerbox:textures/model/brown/shulker_brown_copper.png"), new ResourceLocation("ironshulkerbox:textures/model/green/shulker_green_copper.png"),
			new ResourceLocation("ironshulkerbox:textures/model/red/shulker_red_copper.png"), new ResourceLocation("ironshulkerbox:textures/model/black/shulker_black_copper.png"),

			new ResourceLocation("ironshulkerbox:textures/model/vanilla/shulker_silver.png"),
			new ResourceLocation("ironshulkerbox:textures/model/white/shulker_white_silver.png"), new ResourceLocation("ironshulkerbox:textures/model/orange/shulker_orange_silver.png"),
			new ResourceLocation("ironshulkerbox:textures/model/magenta/shulker_magenta_silver.png"), new ResourceLocation("ironshulkerbox:textures/model/light_blue/shulker_light_blue_silver.png"),
			new ResourceLocation("ironshulkerbox:textures/model/yellow/shulker_yellow_silver.png"), new ResourceLocation("ironshulkerbox:textures/model/lime/shulker_lime_silver.png"),
			new ResourceLocation("ironshulkerbox:textures/model/pink/shulker_pink_silver.png"), new ResourceLocation("ironshulkerbox:textures/model/gray/shulker_gray_silver.png"),
			new ResourceLocation("ironshulkerbox:textures/model/light_gray/shulker_light_gray_silver.png"), new ResourceLocation("ironshulkerbox:textures/model/cyan/shulker_cyan_silver.png"),
			new ResourceLocation("ironshulkerbox:textures/model/purple/shulker_purple_silver.png"), new ResourceLocation("ironshulkerbox:textures/model/blue/shulker_blue_silver.png"),
			new ResourceLocation("ironshulkerbox:textures/model/brown/shulker_brown_silver.png"), new ResourceLocation("ironshulkerbox:textures/model/green/shulker_green_silver.png"),
			new ResourceLocation("ironshulkerbox:textures/model/red/shulker_red_silver.png"), new ResourceLocation("ironshulkerbox:textures/model/black/shulker_black_silver.png"),

			new ResourceLocation("ironshulkerbox:textures/model/vanilla/shulker_crystal.png"),
			new ResourceLocation("ironshulkerbox:textures/model/white/shulker_white_crystal.png"), new ResourceLocation("ironshulkerbox:textures/model/orange/shulker_orange_crystal.png"),
			new ResourceLocation("ironshulkerbox:textures/model/magenta/shulker_magenta_crystal.png"), new ResourceLocation("ironshulkerbox:textures/model/light_blue/shulker_light_blue_crystal.png"),
			new ResourceLocation("ironshulkerbox:textures/model/yellow/shulker_yellow_crystal.png"), new ResourceLocation("ironshulkerbox:textures/model/lime/shulker_lime_crystal.png"),
			new ResourceLocation("ironshulkerbox:textures/model/pink/shulker_pink_crystal.png"), new ResourceLocation("ironshulkerbox:textures/model/gray/shulker_gray_crystal.png"),
			new ResourceLocation("ironshulkerbox:textures/model/light_gray/shulker_light_gray_crystal.png"), new ResourceLocation("ironshulkerbox:textures/model/cyan/shulker_cyan_crystal.png"),
			new ResourceLocation("ironshulkerbox:textures/model/purple/shulker_purple_crystal.png"), new ResourceLocation("ironshulkerbox:textures/model/blue/shulker_blue_crystal.png"),
			new ResourceLocation("ironshulkerbox:textures/model/brown/shulker_brown_crystal.png"), new ResourceLocation("ironshulkerbox:textures/model/green/shulker_green_crystal.png"),
			new ResourceLocation("ironshulkerbox:textures/model/red/shulker_red_crystal.png"), new ResourceLocation("ironshulkerbox:textures/model/black/shulker_black_crystal.png"),

			new ResourceLocation("ironshulkerbox:textures/model/vanilla/shulker_obsidian.png"),
			new ResourceLocation("ironshulkerbox:textures/model/white/shulker_white_obsidian.png"), new ResourceLocation("ironshulkerbox:textures/model/orange/shulker_orange_obsidian.png"),
			new ResourceLocation("ironshulkerbox:textures/model/magenta/shulker_magenta_obsidian.png"), new ResourceLocation("ironshulkerbox:textures/model/light_blue/shulker_light_blue_obsidian.png"),
			new ResourceLocation("ironshulkerbox:textures/model/yellow/shulker_yellow_obsidian.png"), new ResourceLocation("ironshulkerbox:textures/model/lime/shulker_lime_obsidian.png"),
			new ResourceLocation("ironshulkerbox:textures/model/pink/shulker_pink_obsidian.png"), new ResourceLocation("ironshulkerbox:textures/model/gray/shulker_gray_obsidian.png"),
			new ResourceLocation("ironshulkerbox:textures/model/light_gray/shulker_light_gray_obsidian.png"), new ResourceLocation("ironshulkerbox:textures/model/cyan/shulker_cyan_obsidian.png"),
			new ResourceLocation("ironshulkerbox:textures/model/purple/shulker_purple_obsidian.png"), new ResourceLocation("ironshulkerbox:textures/model/blue/shulker_blue_obsidian.png"),
			new ResourceLocation("ironshulkerbox:textures/model/brown/shulker_brown_obsidian.png"), new ResourceLocation("ironshulkerbox:textures/model/green/shulker_green_obsidian.png"),
			new ResourceLocation("ironshulkerbox:textures/model/red/shulker_red_obsidian.png"), new ResourceLocation("ironshulkerbox:textures/model/black/shulker_black_obsidian.png")};

	public ShulkerRenderer() {
		super(new ModelShulker(), 0);
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		Vec3 offset = ((EntityShulker) entity).getRenderOffset(partialTicks);
		if (offset != null) {
			x += offset.xCoord;
			y += offset.yCoord;
			z += offset.zCoord;
		}
		super.doRender(entity, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		super.rotateCorpse(entity, age, yaw, partialTicks);
		GL11.glTranslatef(0, 0.5F, 0);
		switch (((EntityShulker) entity).getAttachedSide()) {
			case UP:
				GL11.glRotatef(180, 1, 0, 0);
				break;
			case NORTH:
				GL11.glRotatef(90, 1, 0, 0);
				break;
			case SOUTH:
				GL11.glRotatef(90, 1, 0, 0);
				GL11.glRotatef(180, 0, 0, 1);
				break;
			case WEST:
				GL11.glRotatef(90, 1, 0, 0);
				GL11.glRotatef(-90, 0, 0, 1);
				break;
			case EAST:
				GL11.glRotatef(90, 1, 0, 0);
				GL11.glRotatef(90, 0, 0, 1);
				break;
			default:
		}
		GL11.glTranslatef(0, -0.5F, 0);
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
		GL11.glScalef(0.999F, 0.999F, 0.999F);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		byte color = ((EntityShulker) entity).getColor();
		return SHULKER_ENDERGOLEM_TEXTURES[color == 16 ? 0 : color + 1];
	}
}
