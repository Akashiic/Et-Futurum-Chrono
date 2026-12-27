package ganymedes01.etfuturum.compat.backhand.shim.client.hooks;

/**
 * Angelica asks for this when it leaves out the main hand while shaders are used.
 */
public final class ItemRendererHooks {

	private ItemRendererHooks() {
	}

	/**
	 * Does nothing, as OffhandRenderer draws the off hand whether or not the main hand has been drawn.
	 */
	public static void renderOffhandReturn(float partialTicks) {
	}
}
