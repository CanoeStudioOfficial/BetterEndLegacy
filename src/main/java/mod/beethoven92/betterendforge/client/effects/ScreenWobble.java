package mod.beethoven92.betterendforge.client.effects;

import net.minecraft.util.math.MathHelper;

final class ScreenWobble {
	private static final float DECAY = 14.0F;
	private static final float MAX_ROLL = 4.5F;
	private static final float MAX_PITCH = 2.5F;

	private ScreenWobble() {
	}

	static float[] at(float elapsed) {
		if (elapsed < 0.0F) {
			return null;
		}
		float amplitude = MathHelper.clamp((float) Math.exp(-elapsed / DECAY), 0.0F, 1.0F);
		if (amplitude <= 0.001F) {
			return null;
		}
		return new float[] {
				MathHelper.sin(elapsed * 0.55F) * amplitude * MAX_ROLL,
				MathHelper.sin(elapsed * 0.37F + 1.1F) * amplitude * MAX_PITCH
		};
	}
}
