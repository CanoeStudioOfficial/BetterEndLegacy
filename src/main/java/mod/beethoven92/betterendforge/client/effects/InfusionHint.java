package mod.beethoven92.betterendforge.client.effects;

import mod.beethoven92.betterendforge.common.particles.EndParticles;
import mod.beethoven92.betterendforge.common.rituals.InfusionRitual;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class InfusionHint {
	private static final int DURATION = 160;
	private static final int FADE_IN = 8;
	private static final int FADE_OUT = 30;
	private static final double MAX_DISTANCE_SQ = 48 * 48;
	private static final float SUBTLE_ALPHA = 0.45F;
	private static final int FLASH_PULSE_INTERVAL = 10;
	private static final int FLASH_PULSES = 4;

	private static BlockPos pedestalPos;
	private static long startTime;
	private static boolean subtle;
	private static BlockPos flashPos;
	private static long flashStart;

	private InfusionHint() {
	}

	public static void trigger(World world, BlockPos pos) {
		start(world, pos, false);
	}

	public static void triggerSubtle(World world, BlockPos pos) {
		start(world, pos, true);
	}

	private static void start(World world, BlockPos pos, boolean quiet) {
		if (world == null || pos == null) {
			return;
		}
		pedestalPos = pos.toImmutable();
		startTime = world.getTotalWorldTime();
		subtle = quiet;
	}

	public static void clear() {
		pedestalPos = null;
		flashPos = null;
	}

	public static void dismiss(World world) {
		if (pedestalPos == null || world == null) {
			return;
		}
		long elapsed = world.getTotalWorldTime() - startTime;
		long intoFade = DURATION - FADE_OUT;
		if (elapsed < intoFade) {
			startTime = world.getTotalWorldTime() - intoFade;
		}
	}

	public static BlockPos activePedestal() {
		return pedestalPos;
	}

	public static boolean isActiveAt(BlockPos pos) {
		return pedestalPos != null && pedestalPos.equals(pos);
	}

	private static float age(float partialTicks) {
		if (pedestalPos == null) {
			return -1.0F;
		}
		Minecraft mc = Minecraft.getMinecraft();
		World world = mc.world;
		EntityPlayerSP player = mc.player;
		if (world == null || player == null) {
			clear();
			return -1.0F;
		}
		if (player.getDistanceSq(pedestalPos) > MAX_DISTANCE_SQ) {
			clear();
			return -1.0F;
		}
		float elapsed = world.getTotalWorldTime() - startTime + partialTicks;
		if (elapsed < 0.0F || elapsed > DURATION) {
			clear();
			return -1.0F;
		}
		return elapsed;
	}

	public static float[] outline(float partialTicks) {
		float elapsed = age(partialTicks);
		if (elapsed < 0.0F) {
			return null;
		}
		float fade;
		if (elapsed < FADE_IN) {
			fade = elapsed / FADE_IN;
		} else if (elapsed > DURATION - FADE_OUT) {
			fade = (DURATION - elapsed) / FADE_OUT;
		} else {
			fade = 1.0F;
		}
		if (subtle) {
			fade *= SUBTLE_ALPHA;
		}
		return new float[] { fade, 0.65F + 0.35F * (float) Math.sin(elapsed / 4.0F) };
	}

	public static float[] wobble(float partialTicks) {
		if (subtle) {
			return null;
		}
		return ScreenWobble.at(age(partialTicks));
	}

	public static void spawnMist(World world, BlockPos center) {
		if (subtle || world == null || !isActiveAt(center) || age(0.0F) < 0.0F) {
			return;
		}
		boolean[] present = InfusionRitual.socketsPresent(world, center);
		for (int i = 0; i < present.length; i++) {
			if (present[i] || world.rand.nextBoolean()) {
				continue;
			}
			BlockPos socket = InfusionRitual.socketPos(center, i);
			double x = socket.getX() + 0.25D + world.rand.nextDouble() * 0.5D;
			double y = socket.getY() + 1.0D + (world.rand.nextDouble() - 0.5D) * 0.35D;
			double z = socket.getZ() + 0.25D + world.rand.nextDouble() * 0.5D;
			double vx = (world.rand.nextDouble() - 0.5D) * 0.008D;
			double vz = (world.rand.nextDouble() - 0.5D) * 0.008D;
			if (i == 0) {
				EndParticles.infusionMistNorth(world, x, y, z, vx, 0.0D, vz);
			} else {
				EndParticles.infusionMist(world, x, y, z, vx, 0.0D, vz);
			}
		}
	}

	public static void burstAtSocket(World world, BlockPos socketPos, int index) {
		if (world == null || socketPos == null) {
			return;
		}
		int count = 14;
		for (int i = 0; i < count; i++) {
			double angle = i * Math.PI * 2.0D / count + world.rand.nextDouble() * 0.3D;
			double x = socketPos.getX() + 0.5D + Math.cos(angle) * 0.34D;
			double y = socketPos.getY() + 0.08D;
			double z = socketPos.getZ() + 0.5D + Math.sin(angle) * 0.34D;
			if (index == 0) {
				EndParticles.infusionMistNorth(world, x, y, z, 0.0D, 0.0D, 0.0D);
			} else {
				EndParticles.infusionMist(world, x, y, z, 0.0D, 0.0D, 0.0D);
			}
		}
	}

	public static void beginFlash(World world, BlockPos center) {
		if (world == null || center == null) {
			return;
		}
		flashPos = center.toImmutable();
		flashStart = world.getTotalWorldTime();
	}

	public static void tickFlash(World world) {
		if (world == null || flashPos == null) {
			return;
		}
		long elapsed = world.getTotalWorldTime() - flashStart;
		if (elapsed < 0 || elapsed > FLASH_PULSES * FLASH_PULSE_INTERVAL + 10) {
			flashPos = null;
			return;
		}
		if (elapsed % FLASH_PULSE_INTERVAL != 0) {
			return;
		}
		for (int i = 0; i < InfusionRitual.getMap().length; i++) {
			BlockPos socket = InfusionRitual.socketPos(flashPos, i);
			for (int j = 0; j < 3; j++) {
				double sx = socket.getX() + 0.5D + (world.rand.nextDouble() - 0.5D) * 0.3D;
				double sy = socket.getY() + 1.4D;
				double sz = socket.getZ() + 0.5D + (world.rand.nextDouble() - 0.5D) * 0.3D;
				world.spawnParticle(EnumParticleTypes.ENCHANTMENT_TABLE, sx, sy, sz,
						flashPos.getX() + 0.5D - sx, flashPos.getY() + 1.2D - sy, flashPos.getZ() + 0.5D - sz);
			}
		}
	}
}
