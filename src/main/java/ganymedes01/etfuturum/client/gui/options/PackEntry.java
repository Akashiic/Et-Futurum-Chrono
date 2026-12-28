package ganymedes01.etfuturum.client.gui.options;

import ganymedes01.etfuturum.client.ModernBlockTexturesResourcePack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * What the screen shows about a resource pack.
 */
final class PackEntry {

	private static final ResourceLocation UNKNOWN_ICON = new ResourceLocation("textures/gui/modern/unknown_pack.png");
	private static final int FORMAT = 1;

	/** Null for the textures of the game */
	final ResourcePackRepository.Entry pack;
	final String name;
	final String description;
	/** The end of the keys of the texts that say why it may not work. Null when it was made for this version */
	final String problem;
	private DynamicTexture icon;
	private ResourceLocation iconName;

	PackEntry(ResourcePackRepository.Entry pack) {
		this.pack = pack;
		if (pack == null) {
			name = I18n.format("resourcePack.vanilla.name");
			description = I18n.format("pack.nameAndSource", I18n.format("resourcePack.vanilla.description"), I18n.format("pack.source.builtin"));
			problem = null;
		} else {
			name = pack.getResourcePackName();
			description = pack.getTexturePackDescription();
			problem = findProblem(pack.getResourcePack());
		}
	}

	private static String findProblem(IResourcePack pack) {
		try {
			PackMetadataSection metadata = (PackMetadataSection) pack.getPackMetadata(Minecraft.getMinecraft().getResourcePackRepository().rprMetadataSerializer, "pack");
			if (metadata != null) {
				return metadata.getPackFormat() == FORMAT ? null : metadata.getPackFormat() > FORMAT ? "new" : "old";
			}
		} catch (IOException | RuntimeException e) {
			//Its description already says that something is wrong
		}
		return "unknown";
	}

	boolean contains(String filter) {
		return name.toLowerCase(Locale.ROOT).contains(filter) || EnumChatFormatting.getTextWithoutFormattingCodes(description).toLowerCase(Locale.ROOT).contains(filter);
	}

	ResourceLocation getIcon() {
		if (iconName == null) {
			BufferedImage image = readIcon();
			if (image == null) {
				iconName = UNKNOWN_ICON;
			} else {
				icon = new DynamicTexture(image);
				iconName = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("etfuturum_pack_icon", icon);
			}
		}
		return iconName;
	}

	private BufferedImage readIcon() {
		try {
			if (pack != null) {
				return pack.getResourcePack().getPackImage();
			}
			try (InputStream stream = ModernBlockTexturesResourcePack.openModernIcon()) {
				return ImageIO.read(stream);
			}
		} catch (IOException | RuntimeException e) {
			return null;
		}
	}

	void deleteIcon() {
		if (icon != null) {
			icon.deleteGlTexture();
			icon = null;
		}
		iconName = null;
	}
}
