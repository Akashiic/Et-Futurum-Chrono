package ganymedes01.etfuturum.client.gui.modern;

import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL20;

/**
 * Blurs the screen like newer versions: every pixel becomes the average of the ones next to it, three times in both directions.
 */
final class BlurShader {

	private static final int PASSES = 3;
	private static final String CODE = "#version 120\n"
			+ "uniform sampler2D image;\n"
			+ "uniform vec2 direction;\n"
			+ "uniform float radius;\n"
			+ "void main() {\n"
			//Between two pixels, which takes both of them at once. The last one is alone.
			+ "	vec3 color = texture2D(image, gl_TexCoord[0].st + direction * radius).rgb / 2.0;\n"
			+ "	for (float distance = 0.5 - radius; distance <= radius; distance += 2.0) {\n"
			+ "		color += texture2D(image, gl_TexCoord[0].st + direction * distance).rgb;\n"
			+ "	}\n"
			+ "	gl_FragColor = vec4(color / (radius + 0.5), 1.0);\n"
			+ "}\n";

	private static boolean isCompiled;
	/** 0 if the graphics card can't do it */
	private static int program;
	private static int direction;
	private static int radius;
	private static Framebuffer other;

	private BlurShader() {
	}

	private static void compile() {
		isCompiled = true;
		if (!OpenGlHelper.shadersSupported || !OpenGlHelper.isFramebufferEnabled() || !OpenGlHelper.openGL21) {
			return;
		}
		int shader = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
		GL20.glShaderSource(shader, CODE);
		GL20.glCompileShader(shader);
		if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
			Logger.warn("Could not compile the blur of the menus: " + GL20.glGetShaderInfoLog(shader, 1000));
			GL20.glDeleteShader(shader);
			return;
		}
		int linked = GL20.glCreateProgram();
		GL20.glAttachShader(linked, shader);
		GL20.glLinkProgram(linked);
		GL20.glDeleteShader(shader);
		if (GL20.glGetProgrami(linked, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
			Logger.warn("Could not link the blur of the menus: " + GL20.glGetProgramInfoLog(linked, 1000));
			GL20.glDeleteProgram(linked);
			return;
		}
		program = linked;
		direction = GL20.glGetUniformLocation(program, "direction");
		radius = GL20.glGetUniformLocation(program, "radius");
	}

	/**
	 * Without the shader the menus are only darkened.
	 *
	 * @param screen What to blur
	 * @param pixels How far
	 * @param width  Of the screen, in the size of the GUI
	 */
	static void blur(Framebuffer screen, int pixels, int width, int height) {
		if (!isCompiled) {
			compile();
		}
		if (program == 0 || pixels == 0) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		if (other == null) {
			other = new Framebuffer(mc.displayWidth, mc.displayHeight, false);
			other.setFramebufferFilter(GL11.GL_LINEAR);
		} else if (other.framebufferWidth != mc.displayWidth || other.framebufferHeight != mc.displayHeight) {
			other.createBindFramebuffer(mc.displayWidth, mc.displayHeight);
			other.setFramebufferFilter(GL11.GL_LINEAR);
		}
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		//The framebuffers do not have a useful alpha, so it is not changed
		GL11.glColorMask(true, true, true, false);
		int filter = screen.framebufferFilter;
		screen.setFramebufferFilter(GL11.GL_LINEAR);
		GL20.glUseProgram(program);
		GL20.glUniform1f(radius, pixels);
		for (int i = 0; i < PASSES; i++) {
			GL20.glUniform2f(direction, 1F / screen.framebufferTextureWidth, 0F);
			copy(screen, other, width, height);
			GL20.glUniform2f(direction, 0F, 1F / other.framebufferTextureHeight);
			copy(other, screen, width, height);
		}
		GL20.glUseProgram(0);
		screen.setFramebufferFilter(filter);
		screen.bindFramebuffer(true);
		GL11.glColorMask(true, true, true, true);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
	}

	private static void copy(Framebuffer source, Framebuffer target, int width, int height) {
		target.bindFramebuffer(true);
		source.bindFramebufferTexture();
		//Otherwise the borders are mixed with black
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
		double maxU = (double) source.framebufferWidth / source.framebufferTextureWidth;
		double maxV = (double) source.framebufferHeight / source.framebufferTextureHeight;
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(0, height, 0, 0, 0);
		tessellator.addVertexWithUV(width, height, 0, maxU, 0);
		tessellator.addVertexWithUV(width, 0, 0, maxU, maxV);
		tessellator.addVertexWithUV(0, 0, 0, 0, maxV);
		tessellator.draw();
		source.unbindFramebufferTexture();
	}
}
