package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.renderer.block.ModernBeds;
import net.minecraft.block.BlockBed;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/**
 * Both halves of a bed, with the textures of the block.
 */
public class Item3DBedRenderer extends ItemDisplayRenderer {

	private static final int BOTTOM = 0;
	private static final int TOP = 1;
	private static final int NORTH = 2;
	private static final int SOUTH = 3;
	private static final int WEST = 4;
	private static final int EAST = 5;

	/** The metadata of both halves of a bed that points to the north. */
	private static final int HEAD = 10;
	private static final int FOOT = 2;

	private static final double LEG = 0.1875D;
	private static final double MATTRESS_TOP = 0.5625D;

	private static final Display SHELF = new Display(90, 0, 0, 0, 7.5F, 2.5F, 0.9375F);

	private final BlockBed bed;

	public Item3DBedRenderer(BlockBed block) {
		super(new Display(30, 340, 0, 2, 3, 0, 0.5325F), new Display(0, 180, 0, 0, 1, 2, 0.25F), new Display(270, 180, 0, 0, 4, -2, 0.5F),
				new Display(30, 340, 0, 0, 3, -2, 0.23F), new Display(30, 340, 0, 0, 3, 0, 0.375F));
		bed = block;
	}

	@Override
	protected Display getShelfDisplay() {
		return SHELF;
	}

	@Override
	protected void renderModel(ItemStack stack) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		if (ModernBeds.renderItem(bed)) {
			return;
		}
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		addHalf(tessellator, HEAD);
		tessellator.setTranslation(0, 0, 1);
		addHalf(tessellator, FOOT);
		tessellator.setTranslation(0, 0, 0);
		tessellator.draw();
	}

	private void addHalf(Tessellator tessellator, int meta) {
		addBottom(tessellator, bed.getIcon(BOTTOM, meta), LEG, 0, 1, 0, 1);
		addTop(tessellator, bed.getIcon(TOP, meta));

		boolean isHead = meta == HEAD;
		double legStart = isHead ? 0 : 1 - LEG;
		double legEnd = legStart + LEG;
		IIcon west = bed.getIcon(WEST, meta);
		IIcon east = bed.getIcon(EAST, meta);
		IIcon end = bed.getIcon(isHead ? NORTH : SOUTH, meta);
		addSideOnX(tessellator, west, false, 0, 0, 1, MATTRESS_TOP);
		addSideOnX(tessellator, east, true, 1, 0, 1, MATTRESS_TOP);
		addSideOnZ(tessellator, end, !isHead, isHead, isHead ? 0 : 1, 0, 1, MATTRESS_TOP);

		//The textures have only the outer sides of the legs
		addSideOnX(tessellator, west, true, LEG, legStart, legEnd, LEG);
		addSideOnX(tessellator, east, false, 1 - LEG, legStart, legEnd, LEG);
		double innerZ = isHead ? LEG : 1 - LEG;
		addSideOnZ(tessellator, end, isHead, isHead, innerZ, 0, LEG, LEG);
		addSideOnZ(tessellator, end, isHead, isHead, innerZ, 1 - LEG, 1, LEG);
		addBottom(tessellator, bed.getIcon(BOTTOM, meta), 0, 0, LEG, legStart, legEnd);
		addBottom(tessellator, bed.getIcon(BOTTOM, meta), 0, 1 - LEG, 1, legStart, legEnd);
	}

	private static void addBottom(Tessellator tessellator, IIcon icon, double y, double minX, double maxX, double minZ, double maxZ) {
		tessellator.setNormal(0, -1, 0);
		tessellator.addVertexWithUV(minX, y, maxZ, getU(icon, minX), getV(icon, maxZ));
		tessellator.addVertexWithUV(minX, y, minZ, getU(icon, minX), getV(icon, minZ));
		tessellator.addVertexWithUV(maxX, y, minZ, getU(icon, maxX), getV(icon, minZ));
		tessellator.addVertexWithUV(maxX, y, maxZ, getU(icon, maxX), getV(icon, maxZ));
	}

	/**
	 * The texture points to the side.
	 */
	private static void addTop(Tessellator tessellator, IIcon icon) {
		tessellator.setNormal(0, 1, 0);
		tessellator.addVertexWithUV(1, MATTRESS_TOP, 1, icon.getMinU(), icon.getMinV());
		tessellator.addVertexWithUV(1, MATTRESS_TOP, 0, icon.getMaxU(), icon.getMinV());
		tessellator.addVertexWithUV(0, MATTRESS_TOP, 0, icon.getMaxU(), icon.getMaxV());
		tessellator.addVertexWithUV(0, MATTRESS_TOP, 1, icon.getMinU(), icon.getMaxV());
	}

	private static void addSideOnX(Tessellator tessellator, IIcon icon, boolean facesEast, double x, double minZ, double maxZ, double maxY) {
		tessellator.setNormal(facesEast ? 1 : -1, 0, 0);
		double start = facesEast ? maxZ : minZ;
		double end = facesEast ? minZ : maxZ;
		addSide(tessellator, icon, x, end, x, start, maxY, 1 - end, 1 - start);
	}

	private static void addSideOnZ(Tessellator tessellator, IIcon icon, boolean facesSouth, boolean isFlipped, double z, double minX, double maxX, double maxY) {
		tessellator.setNormal(0, 0, facesSouth ? 1 : -1);
		double start = facesSouth ? maxX : minX;
		double end = facesSouth ? minX : maxX;
		addSide(tessellator, icon, start, z, end, z, maxY, isFlipped ? 1 - start : start, isFlipped ? 1 - end : end);
	}

	private static void addSide(Tessellator tessellator, IIcon icon, double startX, double startZ, double endX, double endZ, double maxY, double startU, double endU) {
		tessellator.addVertexWithUV(startX, maxY, startZ, getU(icon, startU), getV(icon, 1 - maxY));
		tessellator.addVertexWithUV(endX, maxY, endZ, getU(icon, endU), getV(icon, 1 - maxY));
		tessellator.addVertexWithUV(endX, 0, endZ, getU(icon, endU), getV(icon, 1));
		tessellator.addVertexWithUV(startX, 0, startZ, getU(icon, startU), getV(icon, 1));
	}

	private static double getU(IIcon icon, double position) {
		return icon.getInterpolatedU(position * 16);
	}

	private static double getV(IIcon icon, double position) {
		return icon.getInterpolatedV(position * 16);
	}
}
