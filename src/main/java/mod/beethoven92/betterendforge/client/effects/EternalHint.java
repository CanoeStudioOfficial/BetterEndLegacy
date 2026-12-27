package mod.beethoven92.betterendforge.client.effects;

import mod.beethoven92.betterendforge.common.block.RunedFlavoliteBlock;
import mod.beethoven92.betterendforge.common.rituals.EternalRitual;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public final class EternalHint {
	private static final int DURATION = 220;
	private static final int FADE_IN = 8;
	private static final int FADE_OUT = 40;
	private static final double MAX_DISTANCE_SQ = 64 * 64;

	private static BlockPos center;
	private static BlockPos source;
	private static EnumFacing.Axis axis;
	private static long startTime;

	private EternalHint() {
	}

	public static void trigger(World world, BlockPos pos) {
		if (world == null || pos == null) {
			return;
		}
		EternalRitual ritual = new EternalRitual(world, pos);
		if (ritual.getCenter() == null || ritual.getAxis() == null) {
			return;
		}
		center = ritual.getCenter().toImmutable();
		source = pos.toImmutable();
		axis = ritual.getAxis();
		startTime = world.getTotalWorldTime();
	}

	public static void clear() {
		center = null;
		source = null;
		axis = null;
	}

	public static BlockPos center() {
		return center;
	}

	public static BlockPos anchorPedestal() {
		return intensity(0.0F) > 0.0F ? source : null;
	}

	private static float age(float partialTicks) {
		if (center == null) {
			return -1.0F;
		}
		Minecraft mc = Minecraft.getMinecraft();
		World world = mc.world;
		EntityPlayerSP player = mc.player;
		if (world == null || player == null) {
			clear();
			return -1.0F;
		}
		if (player.getDistanceSq(center) > MAX_DISTANCE_SQ) {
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

	public static float intensity(float partialTicks) {
		float elapsed = age(partialTicks);
		if (elapsed < 0.0F) {
			return 0.0F;
		}
		if (elapsed < FADE_IN) {
			return elapsed / FADE_IN;
		}
		if (elapsed > DURATION - FADE_OUT) {
			return (DURATION - elapsed) / FADE_OUT;
		}
		return 1.0F;
	}

	public static float[] wobble(float partialTicks) {
		return ScreenWobble.at(age(partialTicks));
	}

	public static List<BlockPos> pedestalPositions() {
		List<BlockPos> positions = new ArrayList<>();
		if (center == null || axis == null) {
			return positions;
		}
		EnumFacing moveX = axis == EnumFacing.Axis.X ? EnumFacing.EAST : EnumFacing.SOUTH;
		EnumFacing moveY = axis == EnumFacing.Axis.X ? EnumFacing.NORTH : EnumFacing.EAST;
		for (Point point : EternalRitual.getPedestalOffsets()) {
			BlockPos pos = center;
			for (int i = 0; i < Math.abs(point.x); i++) {
				pos = pos.offset(point.x > 0 ? moveX : moveX.getOpposite());
			}
			for (int i = 0; i < Math.abs(point.y); i++) {
				pos = pos.offset(point.y > 0 ? moveY : moveY.getOpposite());
			}
			positions.add(pos);
		}
		return positions;
	}

	public static List<BlockPos> missingFrame(World world) {
		List<BlockPos> positions = new ArrayList<>();
		if (world == null || center == null || axis == null) {
			return positions;
		}
		BlockPos framePos = center.down();
		EnumFacing moveDir = axis == EnumFacing.Axis.X ? EnumFacing.NORTH : EnumFacing.EAST;
		for (Point point : EternalRitual.getFramePositions()) {
			for (int sign = -1; sign <= 1; sign += 2) {
				if (sign > 0 && point.x == 0) {
					continue;
				}
				BlockPos pos = framePos;
				for (int i = 0; i < Math.abs(point.x); i++) {
					pos = pos.offset(sign > 0 ? moveDir : moveDir.getOpposite());
				}
				pos = pos.up(point.y);
				if (!(world.getBlockState(pos).getBlock() instanceof RunedFlavoliteBlock)) {
					positions.add(pos);
				}
			}
		}
		return positions;
	}

	public static void tickParticles(World world) {
		if (world == null || intensity(0.0F) <= 0.0F || center == null) {
			return;
		}
		for (BlockPos pedestal : pedestalPositions()) {
			TileEntity tile = world.getTileEntity(pedestal);
			if (!(tile instanceof mod.beethoven92.betterendforge.common.tileentity.EternalPedestalTileEntity)) {
				continue;
			}
			for (int i = 0; i < 2; i++) {
				double sx = pedestal.getX() + 0.3D + world.rand.nextDouble() * 0.4D;
				double sy = pedestal.getY() + 1.3D + world.rand.nextDouble() * 0.3D;
				double sz = pedestal.getZ() + 0.3D + world.rand.nextDouble() * 0.4D;
				double dx = center.getX() + 0.5D - sx;
				double dy = center.getY() + 1.5D - sy;
				double dz = center.getZ() + 0.5D - sz;
				double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
				if (len > 0.001D) {
					world.spawnParticle(EnumParticleTypes.END_ROD, sx, sy, sz, dx / len * 0.08D, dy / len * 0.08D, dz / len * 0.08D);
				}
			}
		}
		for (BlockPos gap : missingFrame(world)) {
			if (world.rand.nextFloat() < 0.35F) {
				world.spawnParticle(EnumParticleTypes.DRIP_WATER,
						gap.getX() + world.rand.nextDouble(),
						gap.getY() + 0.95D,
						gap.getZ() + world.rand.nextDouble(),
						0.0D, -0.02D, 0.0D);
			}
		}
	}
}
