package ganymedes01.etfuturum.client.renderer.entity;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.entities.EntityGlowItemFrame;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraftforge.client.event.RenderItemInFrameEvent;
import net.minecraftforge.client.event.TextureStitchEvent;

public class GlowItemFrameRenderer extends RenderItemFrame {

	private static final float FULL_LIGHT = 240;

	/**
	 * Vanilla asks for its own background here.
	 */
	@Override
	public void updateIcons(IIconRegister register) {
		super.updateIcons(name -> register.registerIcon("glow_itemframe_background"));
	}

	/**
	 * The renderers of mods are only added to the others after the last time those are asked for icons.
	 */
	@SubscribeEvent
	public void onTextureStitch(TextureStitchEvent.Pre event) {
		if (event.map.getTextureType() == 0) {
			updateIcons(event.map);
		}
	}

	@Override
	public void doRender(EntityItemFrame frame, double x, double y, double z, float yaw, float partialTicks) {
		float blockLight = OpenGlHelper.lastBrightnessX;
		float skyLight = OpenGlHelper.lastBrightnessY;
		super.doRender(frame, x, y, z, yaw, partialTicks);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, blockLight, skyLight);
	}

	/**
	 * Comes between the frame and what is in it. Other mods may draw the item instead of vanilla, which then is bright too.
	 */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onRenderItem(RenderItemInFrameEvent event) {
		if (event.entityItemFrame instanceof EntityGlowItemFrame) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, FULL_LIGHT, FULL_LIGHT);
		}
	}
}
