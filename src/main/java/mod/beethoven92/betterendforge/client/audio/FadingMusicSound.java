package mod.beethoven92.betterendforge.client.audio;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class FadingMusicSound extends MovingSound {
	private float fadeVolume;
	private float targetVolume;
	private float step;

	public FadingMusicSound(SoundEvent sound, int fadeInTicks) {
		super(sound, SoundCategory.MUSIC);
		this.attenuationType = ISound.AttenuationType.NONE;
		this.repeat = false;
		this.xPosF = 0.0F;
		this.yPosF = 0.0F;
		this.zPosF = 0.0F;
		this.fadeVolume = 0.0F;
		this.targetVolume = 1.0F;
		this.step = 1.0F / Math.max(1, fadeInTicks);
		this.volume = 0.0F;
	}

	public void fadeOut(int ticks) {
		this.targetVolume = 0.0F;
		this.step = Math.max(this.fadeVolume, 0.0001F) / Math.max(1, ticks);
	}

	@Override
	public void update() {
		if (fadeVolume < targetVolume) {
			fadeVolume = Math.min(targetVolume, fadeVolume + step);
		} else if (fadeVolume > targetVolume) {
			fadeVolume = Math.max(targetVolume, fadeVolume - step);
		}
		volume = MathHelper.clamp(fadeVolume, 0.0F, 1.0F);
		if (targetVolume <= 0.0F && fadeVolume <= 0.0F) {
			donePlaying = true;
		}
	}
}
