package mod.beethoven92.betterendforge.common.world.generator;

import java.awt.Point;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.biome.BetterEndBiome;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/**
 * 26.3 版 {@code org.betterx.betterend.world.generator.TerrainGenerator} 的 1.12.2 移植。
 * <p>
 * 现代 BetterEnd 不再依赖原版末地噪声岛，而是用三层 SDF 岛屿（大/中/小）计算连续的岛屿密度场，
 * 由 {@link ChunkGeneratorBetterEnd} 在区块生成时采样并插值成实际地形；同时用同一套密度场为
 * 群系选择提供陆/空岛屿判断（{@link #isLand(int, int, int)}），以及为结构放置提供真实地表高度
 * （{@link #getSurfaceHeight(int, int, int, int, int, int)}）。
 * <p>
 * 1.12.2 没有 1.18+ 的 DensityFunction 体系，因此这里直接暴露按列填充密度数组的
 * {@link #fillTerrainDensity(double[], int, int, int, int, int)}，其采样与插值方式与 26.3 的
 * IslandTerrainDensityFunction 一致（8x4x8 单元格角点采样 + 三线性插值）。
 */
public class TerrainGenerator
{
	private static final Map<Point, TerrainBoolCache> TERRAIN_BOOL_CACHE_MAP = Maps.newHashMap();
	private static final ReentrantLock LOCKER = new ReentrantLock();
	private static final Point POS = new Point();

	public static final double SCALE_XZ = 8.0;
	public static final double SCALE_Y = 4.0;
	public static final int NOISE_HEIGHT = 128;

	private static final float FADE_OUT_DISTANCE = 27.0F;

	private static final float[] COEF;
	private static final Point[] OFFS;

	private static IslandLayer largeIslands;
	private static IslandLayer mediumIslands;
	private static IslandLayer smallIslands;
	private static OpenSimplexNoise noise1;
	private static OpenSimplexNoise noise2;
	private static World world;
	public static long noiseSeed;

	static
	{
		float sum = 0;
		List<Float> coef = Lists.newArrayList();
		List<Point> pos = Lists.newArrayList();
		for (int x = -3; x <= 3; x++)
		{
			for (int z = -3; z <= 3; z++)
			{
				float dist = ModMathHelper.length(x, z) / 3.0F;
				if (dist <= 1)
				{
					sum += dist;
					coef.add(dist);
					pos.add(new Point(x, z));
				}
			}
		}
		OFFS = pos.toArray(new Point[0]);
		COEF = new float[coef.size()];
		for (int i = 0; i < COEF.length; i++)
		{
			COEF[i] = coef.get(i) / sum;
		}
	}

	public static void initNoise(long seed, World worldIn)
	{
		LOCKER.lock();
		try
		{
			if (!GeneratorOptions.useNewGenerator()
					|| GeneratorOptions.bigOptions == null
					|| GeneratorOptions.mediumOptions == null
					|| GeneratorOptions.smallOptions == null)
			{
				disableTerrainGenerator();
				return;
			}
			if (largeIslands != null && noise1 != null && noiseSeed == seed && world == worldIn)
			{
				return;
			}

			Random random = new Random(seed);
			largeIslands = new IslandLayer(random.nextInt(), GeneratorOptions.bigOptions);
			mediumIslands = new IslandLayer(random.nextInt(), GeneratorOptions.mediumOptions);
			smallIslands = new IslandLayer(random.nextInt(), GeneratorOptions.smallOptions);
			noise1 = new OpenSimplexNoise(random.nextInt());
			noise2 = new OpenSimplexNoise(random.nextInt());
			noiseSeed = seed;
			world = worldIn;
			ModBiomes.initRegistry(null);
			EndCaveBiomeDecider.init(seed);
			TERRAIN_BOOL_CACHE_MAP.clear();
		}
		finally
		{
			LOCKER.unlock();
		}
	}

	public static void disableTerrainGenerator()
	{
		LOCKER.lock();
		try
		{
			noiseSeed = 0;
			world = null;
			largeIslands = null;
			mediumIslands = null;
			smallIslands = null;
			noise1 = null;
			noise2 = null;
			TERRAIN_BOOL_CACHE_MAP.clear();
		}
		finally
		{
			LOCKER.unlock();
		}
	}

	public static boolean isInitialized()
	{
		return largeIslands != null && mediumIslands != null && smallIslands != null && noise1 != null && noise2 != null;
	}

	public static void fillTerrainDensity(double[] buffer, int posX, int posZ, int scaleXZ, int scaleY, int maxHeight)
	{
		LOCKER.lock();
		try
		{
			if (!isInitialized())
			{
				Arrays.fill(buffer, -1.0);
				return;
			}
			computeColumnDensity(buffer, posX, posZ, scaleXZ, scaleY, maxHeight);
		}
		finally
		{
			LOCKER.unlock();
		}
	}

	private static void computeColumnDensity(double[] buffer, int posX, int posZ, int scaleXZ, int scaleY, int maxHeight)
	{
		final float fadeOutStart = maxHeight - (FADE_OUT_DISTANCE + 1);

		int x = posX / scaleXZ;
		int z = posZ / scaleXZ;
		double distortion1 = noise1.eval(x * 0.1, z * 0.1) * 20 + noise2.eval(
				x * 0.2,
				z * 0.2
		) * 10 + noise1.eval(x * 0.4, z * 0.4) * 5;
		double distortion2 = noise2.eval(x * 0.1, z * 0.1) * 20 + noise1.eval(
				x * 0.2,
				z * 0.2
		) * 10 + noise2.eval(x * 0.4, z * 0.4) * 5;
		double px = (double) x * scaleXZ + distortion1;
		double pz = (double) z * scaleXZ + distortion2;

		// 先读取群系平均高度，再更新岛屿层位置：读取群系时会走群系层，群系层会调用 isLand，
		// 而 isLand 也会移动岛屿层位置；若放在更新之后会破坏本次列计算的岛屿位置。
		float height = getAverageDepth(x << 1, z << 1) * 0.5F;

		largeIslands.clearCache();
		mediumIslands.clearCache();
		smallIslands.clearCache();
		largeIslands.updatePositions(px, pz, maxHeight);
		mediumIslands.updatePositions(px, pz, maxHeight);
		smallIslands.updatePositions(px, pz, maxHeight);

		for (int y = 0; y < buffer.length; y++)
		{
			double py = (double) y * scaleY;
			float dist = largeIslands.getDensity(px, py, pz, height);
			dist = dist > 1 ? dist : ModMathHelper.max(dist, mediumIslands.getDensity(px, py, pz, height));
			dist = dist > 1 ? dist : ModMathHelper.max(dist, smallIslands.getDensity(px, py, pz, height));
			if (dist > -0.5F)
			{
				dist += (float) (noise1.eval(px * 0.01, py * 0.01, pz * 0.01) * 0.02 + 0.02);
				dist += (float) (noise2.eval(px * 0.05, py * 0.05, pz * 0.05) * 0.01 + 0.01);
				dist += (float) (noise1.eval(px * 0.1, py * 0.1, pz * 0.1) * 0.005 + 0.005);
			}

			if (py >= maxHeight)
			{
				dist = -1;
			}
			else if (py > fadeOutStart)
			{
				float t = (float) ((py - fadeOutStart) / FADE_OUT_DISTANCE);
				dist = dist + (-1 - dist) * t;
			}
			buffer[y] = dist;
		}
	}

	public static int getSurfaceHeight(int blockX, int blockZ, int scaleXZ, int scaleY, int maxHeight, int noiseMinY)
	{
		LOCKER.lock();
		try
		{
			if (!isInitialized())
			{
				return noiseMinY;
			}
			final int alignedX = Math.floorDiv(blockX, scaleXZ) * scaleXZ;
			final int alignedZ = Math.floorDiv(blockZ, scaleXZ) * scaleXZ;
			final double[] buffer = new double[Math.max(1, maxHeight / scaleY + 1)];
			computeColumnDensity(buffer, alignedX, alignedZ, scaleXZ, scaleY, maxHeight);
			for (int y = buffer.length - 1; y >= 0; y--)
			{
				if (buffer[y] > 0)
				{
					return noiseMinY + y * scaleY;
				}
			}
			return noiseMinY;
		}
		finally
		{
			LOCKER.unlock();
		}
	}

	private static float getAverageDepth(int x, int z)
	{
		if (world == null)
		{
			return 0;
		}
		BetterEndBiome biome = getBiomeData(x, z);
		if (biome != null && biome.getTerrainHeight() < 0.1F)
		{
			return 0F;
		}
		float depth = 0F;
		for (int i = 0; i < OFFS.length; i++)
		{
			int px = x + OFFS[i].x;
			int pz = z + OFFS[i].y;
			biome = getBiomeData(px, pz);
			depth += biome == null ? 0 : (biome.getTerrainHeight() * COEF[i]);
		}
		return depth;
	}

	private static BetterEndBiome getBiomeData(int quartX, int quartZ)
	{
		if (world == null)
		{
			return null;
		}
		Biome biome = world.getBiome(new BlockPos(quartX * 4, 64, quartZ * 4));
		return ModBiomes.getFromBiome(biome);
	}

	public static boolean isLand(int x, int z, int maxHeight)
	{
		int sectionX = TerrainBoolCache.scaleCoordinate(x);
		int sectionZ = TerrainBoolCache.scaleCoordinate(z);
		final int stepY = (int) Math.ceil(maxHeight / SCALE_Y);
		LOCKER.lock();
		try
		{
			if (!isInitialized())
			{
				return false;
			}
			POS.setLocation(sectionX, sectionZ);

			TerrainBoolCache section = TERRAIN_BOOL_CACHE_MAP.get(POS);
			if (section == null)
			{
				if (TERRAIN_BOOL_CACHE_MAP.size() > 64)
				{
					TERRAIN_BOOL_CACHE_MAP.clear();
				}
				section = new TerrainBoolCache();
				TERRAIN_BOOL_CACHE_MAP.put(new Point(POS.x, POS.y), section);
			}
			byte value = section.getData(x, z);
			if (value > 0)
			{
				return value > 1;
			}

			double px = (x >> 1) + 0.5;
			double pz = (z >> 1) + 0.5;

			double distortion1 = noise1.eval(px * 0.1, pz * 0.1) * 20 + noise2.eval(px * 0.2, pz * 0.2) * 10 + noise1.eval(
					px * 0.4,
					pz * 0.4
			) * 5;
			double distortion2 = noise2.eval(px * 0.1, pz * 0.1) * 20 + noise1.eval(px * 0.2, pz * 0.2) * 10 + noise2.eval(
					px * 0.4,
					pz * 0.4
			) * 5;
			px = px * SCALE_XZ + distortion1;
			pz = pz * SCALE_XZ + distortion2;

			largeIslands.updatePositions(px, pz, maxHeight);
			mediumIslands.updatePositions(px, pz, maxHeight);
			smallIslands.updatePositions(px, pz, maxHeight);

			boolean result = false;
			for (int y = 0; y < stepY; y++)
			{
				double py = (double) y * SCALE_Y;
				float dist = largeIslands.getDensity(px, py, pz);
				dist = dist > 1 ? dist : ModMathHelper.max(dist, mediumIslands.getDensity(px, py, pz));
				dist = dist > 1 ? dist : ModMathHelper.max(dist, smallIslands.getDensity(px, py, pz));
				if (dist > -0.5F)
				{
					dist += (float) (noise1.eval(px * 0.01, py * 0.01, pz * 0.01) * 0.02 + 0.02);
					dist += (float) (noise2.eval(px * 0.05, py * 0.05, pz * 0.05) * 0.01 + 0.01);
					dist += (float) (noise1.eval(px * 0.1, py * 0.1, pz * 0.1) * 0.005 + 0.005);
				}
				if (dist > -0.01)
				{
					result = true;
					break;
				}
			}

			section.setData(x, z, (byte) (result ? 2 : 1));
			return result;
		}
		finally
		{
			LOCKER.unlock();
		}
	}
}
