package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.blocks.BlockCopperChest;
import ganymedes01.etfuturum.blocks.IDegradableStages;
import ganymedes01.etfuturum.client.model.ModelCopperChest;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.tileentities.TileEntityCopperChest;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Renders the chests in the world and as items.
 */
public class TileEntityCopperChestRenderer extends TileEntitySpecialRenderer implements IItemRenderer {

	private static final int SINGLE = 0;
	private static final int LEFT = 1;
	private static final int RIGHT = 2;
	private static final int WEST = 3;
	private static final int EAST = 1;
	private static final int SOUTH = 2;
	private static final int STAGES = 4;
	private static final String[] TEXTURE_SUFFIXES = {"", "_left", "_right"};
	private static final ResourceLocation[][] TEXTURES = createTextures();

	private final ModelCopperChest[] models = {ModelCopperChest.single(), ModelCopperChest.left(), ModelCopperChest.right()};

	private static ResourceLocation[][] createTextures() {
		ResourceLocation[][] textures = new ResourceLocation[STAGES][TEXTURE_SUFFIXES.length];
		for (int stage = 0; stage < STAGES; stage++) {
			for (int type = 0; type < TEXTURE_SUFFIXES.length; type++) {
				textures[stage][type] = new ResourceLocation("textures/entity/copper_chest/" + IDegradableStages.getTextureName(stage, "copper") + TEXTURE_SUFFIXES[type] + ".png");
			}
		}
		return textures;
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile.getBlockType() instanceof BlockCopperChest chest)) {
			return;
		}
		int facing = BlockCopperChest.getFacing(tile.getBlockMetadata());
		int type = SINGLE;
		ForgeDirection connection = BlockCopperChest.getConnection(tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
		if (connection == HorizontalFacing.getDirection(facing + 1)) {
			type = LEFT;
		} else if (connection == HorizontalFacing.getDirection(facing + 3)) {
			type = RIGHT;
		}
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		render(chest.getStage(), type, facing, ((TileEntityCopperChest) tile).getOpenness(partialTicks));
		GL11.glPopMatrix();
	}

	private void render(int stage, int type, int facing, float openness) {
		bindTexture(TEXTURES[stage % STAGES][type]);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glTranslatef(0.5F, 0, 0.5F);
		GL11.glRotatef((SOUTH - facing) * 90, 0, 1, 0);
		GL11.glTranslatef(-0.5F, 0, -0.5F);
		models[type].render(openness);
	}

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type != ItemRenderType.FIRST_PERSON_MAP;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return true;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		GL11.glPushMatrix();
		if (type == ItemRenderType.ENTITY || type == ItemRenderType.INVENTORY) {
			GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		}
		int facing = type == ItemRenderType.INVENTORY ? EAST : SOUTH;
		if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			facing = type == ItemRenderType.EQUIPPED_FIRST_PERSON && ConfigFunctions.enableModernFirstPersonHand ? WEST : EAST;
		}
		render(((BlockCopperChest) Block.getBlockFromItem(stack.getItem())).getStage(), SINGLE, facing, 0);
		GL11.glPopMatrix();
	}
}
