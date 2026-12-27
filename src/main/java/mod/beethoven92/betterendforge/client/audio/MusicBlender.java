package mod.beethoven92.betterendforge.client.audio;

import git.jbredwards.nether_api.api.audio.IMusicType;
import git.jbredwards.nether_api.api.biome.IEndBiome;
import mod.beethoven92.betterendforge.client.ClientOptions;
import mod.beethoven92.betterendforge.common.world.biome.ExtendedBiome;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Port of the 26.3 music blending: when the player stands in a BetterEnd biome the
 * desired biome track is cross-faded in/out instead of being cut abruptly.
 */
@SideOnly(Side.CLIENT)
public final class MusicBlender {
	private static final int FADE_TICKS = 40;
	private static int nextDelay = 100;

	private MusicBlender() {
	}

	/**
	 * Called at the head of {@link MusicTicker#update()}.
	 *
	 * @return true when vanilla music ticking has to be cancelled for this tick.
	 */
	public static boolean tick(MusicTicker ticker) {
		if (!ClientOptions.blendBiomeMusic()) {
			return false;
		}
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.world == null || mc.player == null || mc.getSoundHandler() == null) {
			return false;
		}
		Biome biome = mc.world.getBiome(mc.player.getPosition());
		if (!(biome instanceof ExtendedBiome)) {
			return false;
		}

		MusicTicker.MusicType targetType = null;
		if (mc.player.isSpectator() || (mc.player.capabilities.isCreativeMode && mc.player.capabilities.allowFlying)) {
			targetType = MusicTicker.MusicType.CREATIVE;
		} else if (mc.ingameGUI != null && mc.ingameGUI.getBossOverlay().shouldPlayEndBossMusic()) {
			IMusicType boss = ((IEndBiome) biome).getBossMusicType();
			if (boss != null) {
				targetType = boss.getMusicType();
			}
		}
		if (targetType == null) {
			IMusicType musicType = ((IEndBiome) biome).getMusicType();
			if (musicType != null) {
				targetType = musicType.getMusicType();
			}
		}
		if (targetType == null) {
			targetType = MusicTicker.MusicType.END;
		}

		SoundEvent targetEvent = targetType.getMusicLocation();
		if (targetEvent == null) {
			return false;
		}

		ISound current = ticker.currentMusic;
		if (current != null && !mc.getSoundHandler().isSoundPlaying(current)) {
			ticker.currentMusic = null;
			current = null;
			nextDelay = MathHelper.getInt(mc.world.rand, targetType.getMinDelay(), targetType.getMaxDelay());
		}

		if (current != null) {
			if (!current.getSoundLocation().equals(targetEvent.getSoundName())) {
				if (current instanceof FadingMusicSound) {
					((FadingMusicSound) current).fadeOut(FADE_TICKS);
				} else {
					mc.getSoundHandler().stopSound(current);
				}
				start(mc, ticker, targetEvent);
			}
			return true;
		}

		if (nextDelay-- <= 0) {
			start(mc, ticker, targetEvent);
		}
		return true;
	}

	private static void start(Minecraft mc, MusicTicker ticker, SoundEvent event) {
		FadingMusicSound sound = new FadingMusicSound(event, FADE_TICKS);
		ticker.currentMusic = sound;
		mc.getSoundHandler().playSound(sound);
		nextDelay = Integer.MAX_VALUE;
	}
}
