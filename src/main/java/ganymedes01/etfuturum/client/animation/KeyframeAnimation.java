package ganymedes01.etfuturum.client.animation;

import ganymedes01.etfuturum.entities.AnimationTimer;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * An animation made of key frames, like the ones newer versions use. They are read from the text files in assets/etfuturum/animations.
 */
public class KeyframeAnimation {

	private static final float RADIANS = (float) Math.PI / 180F;

	private final float length;
	private final boolean loop;
	private final List<Channel> channels = new ArrayList<>();

	private KeyframeAnimation(float length, boolean loop) {
		this.length = length;
		this.loop = loop;
	}

	/**
	 * Reads all animations of a mob.
	 */
	public static Map<String, KeyframeAnimation> load(String mob) {
		String path = "/assets/etfuturum/animations/" + mob + ".txt";
		Map<String, KeyframeAnimation> animations = new HashMap<>();
		try (InputStream stream = KeyframeAnimation.class.getResourceAsStream(path)) {
			if (stream == null) {
				throw new IllegalStateException("Missing animation file " + path);
			}
			KeyframeAnimation current = null;
			for (String line : IOUtils.readLines(stream, StandardCharsets.UTF_8)) {
				if (line.isEmpty()) {
					current = null;
				} else if (!line.startsWith("#")) {
					String[] words = line.split(" ");
					if (current == null) {
						current = new KeyframeAnimation(Float.parseFloat(words[1]), words.length > 2);
						animations.put(words[0], current);
					} else {
						current.channels.add(new Channel(words));
					}
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException("Could not read animation file " + path, e);
		}
		return animations;
	}

	public void apply(AnimatedPart root, AnimationTimer timer, float ticks) {
		if (timer.isStarted()) {
			apply(root, timer.getSeconds(ticks), 1);
		}
	}

	/**
	 * Plays along with the steps of the mob.
	 */
	public void applyWalk(AnimatedPart root, float limbSwing, float limbSwingAmount, float speed, float strength) {
		apply(root, limbSwing * 0.05F * speed, Math.min(limbSwingAmount * strength, 1));
	}

	/**
	 * Plays forever, for mobs that never start it.
	 */
	public void applyLooping(AnimatedPart root, float age) {
		apply(root, age * 0.05F, 1);
	}

	public void applyStatic(AnimatedPart root) {
		apply(root, 0, 1);
	}

	private void apply(AnimatedPart root, float seconds, float strength) {
		float time = loop ? seconds % length : seconds;
		for (Channel channel : channels) {
			channel.apply(root, time, strength);
		}
	}

	private static class Channel {

		private final String part;
		private final String target;
		private final float[] times;
		private final float[][] values;
		private final boolean[] smooth;

		private Channel(String[] words) {
			part = words[0];
			target = words[1];
			int count = words.length - 2;
			times = new float[count];
			values = new float[count][3];
			smooth = new boolean[count];
			for (int i = 0; i < count; i++) {
				String frame = words[i + 2];
				smooth[i] = frame.endsWith("~");
				String[] numbers = (smooth[i] ? frame.substring(0, frame.length() - 1) : frame).split("[:,]");
				times[i] = Float.parseFloat(numbers[0]);
				for (int axis = 0; axis < 3; axis++) {
					values[i][axis] = convert(Float.parseFloat(numbers[axis + 1]), axis);
				}
			}
		}

		private float convert(float value, int axis) {
			return switch (target) {
				case "position" -> axis == 1 ? -value : value;
				case "rotation" -> value * RADIANS;
				case "scale" -> value - 1;
				default -> throw new IllegalArgumentException("Unknown animation target " + target);
			};
		}

		private void apply(AnimatedPart root, float time, float strength) {
			int next = 0;
			while (next < times.length && time > times[next]) {
				next++;
			}
			int prev = Math.max(0, next - 1);
			next = Math.min(times.length - 1, prev + 1);
			float progress = next == prev ? 0 : Math.max(0, Math.min(1, (time - times[prev]) / (times[next] - times[prev])));
			float x = get(0, prev, next, progress) * strength;
			float y = get(1, prev, next, progress) * strength;
			float z = get(2, prev, next, progress) * strength;
			AnimatedPart moved = root.get(part);
			switch (target) {
				case "position" -> {
					moved.rotationPointX += x;
					moved.rotationPointY += y;
					moved.rotationPointZ += z;
				}
				case "rotation" -> {
					moved.rotateAngleX += x;
					moved.rotateAngleY += y;
					moved.rotateAngleZ += z;
				}
				default -> {
					moved.scaleX += x;
					moved.scaleY += y;
					moved.scaleZ += z;
				}
			}
		}

		private float get(int axis, int prev, int next, float progress) {
			float start = values[prev][axis];
			float end = values[next][axis];
			if (!smooth[next]) {
				return start + (end - start) * progress;
			}
			float before = values[Math.max(0, prev - 1)][axis];
			float after = values[Math.min(times.length - 1, next + 1)][axis];
			return 0.5F * (2 * start + (end - before) * progress + (2 * before - 5 * start + 4 * end - after) * progress * progress
					+ (3 * start - before - 3 * end + after) * progress * progress * progress);
		}
	}
}
