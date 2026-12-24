package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import ganymedes01.etfuturum.core.utils.helpers.TextComponents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Shows a text:
 * <pre>
 * /summon etfuturum.text_display ~ ~ ~ {text:"Hello",line_width:200,background:1073741824,text_opacity:-1b,shadow:1b,see_through:0b,alignment:"center"}
 * </pre>
 * The text can also be a JSON text or, as in newer versions, a compound or list with the same content. default_background:1b uses the background of the
 * chat. {@link EntityDisplay} has the other options.
 */
public class EntityTextDisplay extends EntityDisplay {

	public enum Alignment {
		CENTER, LEFT, RIGHT;

		private static final Alignment[] VALUES = values();
	}

	private static final int DEFAULT_LINE_WIDTH = 200;
	private static final int DEFAULT_BACKGROUND = 0x40000000;
	private static final int FLAG_SHADOW = 1;
	private static final int FLAG_SEE_THROUGH = 2;
	private static final int FLAG_DEFAULT_BACKGROUND = 4;
	private static final int ALIGNMENT_SHIFT = 3;
	private static final int OPACITY_SHIFT = 8;

	private String text = TextComponents.EMPTY;
	private int lineWidth = DEFAULT_LINE_WIDTH;
	private int background = DEFAULT_BACKGROUND;
	private int opacity = 255;
	private int flags;

	private int previousBackground = DEFAULT_BACKGROUND;
	private int previousOpacity = 255;
	/** What a client made of the text, until it changes. */
	private Object layout;

	public EntityTextDisplay(World world) {
		super(world);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(WATCHER_CONTENT, TextComponents.EMPTY);
		dataWatcher.addObject(WATCHER_CONTENT_OPTIONS, new ChunkCoordinates());
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		String newText = TextComponents.read(nbt.getTag("text"));
		text = newText == null ? TextComponents.EMPTY : newText;
		lineWidth = NbtValues.getInt(nbt, "line_width", DEFAULT_LINE_WIDTH);
		background = NbtValues.getInt(nbt, "background", DEFAULT_BACKGROUND);
		opacity = NbtValues.getInt(nbt, "text_opacity", -1) & 255;
		flags = (NbtValues.getBoolean(nbt, "shadow") ? FLAG_SHADOW : 0) | (NbtValues.getBoolean(nbt, "see_through") ? FLAG_SEE_THROUGH : 0)
				| (NbtValues.getBoolean(nbt, "default_background") ? FLAG_DEFAULT_BACKGROUND : 0)
				| readEnum(nbt, "alignment", Alignment.VALUES, Alignment.CENTER).ordinal() << ALIGNMENT_SHIFT;
		dataWatcher.updateObject(WATCHER_CONTENT, text);
		syncInts(WATCHER_CONTENT_OPTIONS, lineWidth, background, flags | opacity << OPACITY_SHIFT);
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setString("text", text);
		nbt.setInteger("line_width", lineWidth);
		nbt.setInteger("background", background);
		nbt.setByte("text_opacity", (byte) opacity);
		nbt.setBoolean("shadow", hasShadow());
		nbt.setBoolean("see_through", isSeeThrough());
		nbt.setBoolean("default_background", hasDefaultBackground());
		nbt.setString("alignment", getName(getAlignment()));
	}

	@Override
	protected void keepContent(float progress) {
		previousBackground = getBackground(progress);
		previousOpacity = getOpacity(progress);
	}

	@Override
	protected void receiveContent(Object content, Object options) {
		ChunkCoordinates values = (ChunkCoordinates) options;
		if (!text.equals(content) || lineWidth != values.posX) {
			layout = null;
		}
		text = (String) content;
		lineWidth = values.posX;
		background = values.posY;
		flags = values.posZ & (1 << OPACITY_SHIFT) - 1;
		opacity = values.posZ >> OPACITY_SHIFT & 255;
	}

	/**
	 * @return JSON
	 */
	public String getText() {
		return text;
	}

	public int getLineWidth() {
		return lineWidth;
	}

	/**
	 * @return With alpha
	 */
	public int getBackground(float progress) {
		int color = 0;
		for (int shift = 0; shift < 32; shift += 8) {
			color |= interpolate(previousBackground >>> shift & 255, background >>> shift & 255, progress) << shift;
		}
		return color;
	}

	/**
	 * @return From 0 to 255
	 */
	public int getOpacity(float progress) {
		return interpolate(previousOpacity, opacity, progress);
	}

	private static int interpolate(int from, int to, float progress) {
		return from + MathHelper.floor_float((to - from) * progress);
	}

	public boolean hasShadow() {
		return (flags & FLAG_SHADOW) != 0;
	}

	public boolean isSeeThrough() {
		return (flags & FLAG_SEE_THROUGH) != 0;
	}

	public boolean hasDefaultBackground() {
		return (flags & FLAG_DEFAULT_BACKGROUND) != 0;
	}

	public Alignment getAlignment() {
		return Alignment.VALUES[Math.min(flags >> ALIGNMENT_SHIFT, Alignment.VALUES.length - 1)];
	}

	public Object getLayout() {
		return layout;
	}

	public void setLayout(Object layout) {
		this.layout = layout;
	}
}
