package ganymedes01.etfuturum.client.renderer.item;

import com.mojang.authlib.GameProfile;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityFancySkullRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraftforge.common.util.Constants;
import org.lwjgl.opengl.GL11;

public class ItemSkullRenderer extends ItemDisplayRenderer {

	static final Display SLOT = new Display(30, 45, 0, 0, 3, 0, 1);
	static final Display GROUND = new Display(0, 0, 0, 0, 3, 0, 0.5F);
	static final Display FRAME = new Display(0, 180, 0, 0, 4, 0, 1);
	static final Display THIRD_PERSON = new Display(45, 45, 0, 0, 3, 0, 0.5F);
	static final Display FIRST_PERSON = new Display(0, 0, 0, 0, 0, 0, 1);

	static final Display SHELF = new Display(0, 0, 0, 0, 8, 0, 2);

	private static final int STANDING = 1;

	public ItemSkullRenderer() {
		super(SLOT, GROUND, FRAME, THIRD_PERSON, FIRST_PERSON);
	}

	@Override
	protected Display getShelfDisplay() {
		return SHELF;
	}

	@Override
	protected void renderModel(ItemStack stack) {
		boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
		TileEntityFancySkullRenderer.instance.renderSkull(0, 0, 0, STANDING, 180, stack.getItemDamage(), getGameProfile(stack));
		if (cull) {
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}

	private static GameProfile getGameProfile(ItemStack stack) {
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt == null) {
			return null;
		} else if (nbt.hasKey("SkullOwner", Constants.NBT.TAG_COMPOUND)) {
			return NBTUtil.func_152459_a/*readGameProfileFromNBT*/(nbt.getCompoundTag("SkullOwner"));
		} else if (nbt.hasKey("SkullOwner", Constants.NBT.TAG_STRING)) {
			return new GameProfile(null, nbt.getString("SkullOwner"));
		}
		return null;
	}
}
