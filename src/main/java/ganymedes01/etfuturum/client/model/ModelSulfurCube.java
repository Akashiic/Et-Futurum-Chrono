package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/**
 * The shell of a sulfur cube with its core. Their centers are at the origin.
 */
public class ModelSulfurCube extends ModelBase {

	private final ModelRenderer shell;
	private final ModelRenderer core;
	/**
	 * The red color of hurt mobs has to cover both.
	 */
	public boolean onlyShell;

	public ModelSulfurCube(boolean small) {
		textureWidth = textureHeight = small ? 64 : 128;
		int size = small ? 10 : 18;
		shell = createCube(size, 0);
		core = createCube(size - 2, size * 2);
	}

	private ModelRenderer createCube(int size, int v) {
		ModelRenderer cube = new ModelRenderer(this, 0, v);
		cube.addBox(-size / 2F, -size / 2F, -size / 2F, size, size, size);
		return cube;
	}

	@Override
	public void render(Entity entity, float limbSwing, float limbSwingAmount, float ticks, float yaw, float pitch, float scale) {
		if (!onlyShell) {
			core.render(scale);
		}
		shell.render(scale);
	}

	public void renderCore(float scale) {
		core.render(scale);
	}
}
