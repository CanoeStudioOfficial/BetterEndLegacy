package mod.beethoven92.betterendforge.common.world.generator;

import java.util.Arrays;
import java.util.Random;

import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.integration.RetroCompat;
import mod.beethoven92.betterendforge.common.integration.UndergroundBiomesCompat;
import mod.beethoven92.betterendforge.common.world.biome.BetterEndBiome;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/**
 * 26.3 版 {@code EndCaveBiomeDecider} 的 1.12.2 适配：利用 RetroFutureCore 的
 * {@link UndergroundBiomes} 模拟 1.18+ 的 3D 群系。
 * <p>
 * 1.12.2 原版每个水平列只有一个群系，{@code UndergroundBiomes} 允许我们按 (x, z, y) 区间记录
 * 地下群系，并由 RetroFutureCore 负责存档、同步客户端、F3/颜色/水体颜色读取。
 * <p>
 * 规则与 26.3 保持一致：
 * <ul>
 *   <li>只作用于洞穴承载的陆地列（非中央主岛、非虚空小岛、表面群系 {@code hasCaves()} 为 true）；</li>
 *   <li>仅在大尺度洞穴区域噪声超过阈值时启用；</li>
 *   <li>洞穴群系带顶部为 {@code caveBiomesTopY + jitterNoise * caveBiomesTopJitter}；</li>
 *   <li>洞穴群系从 {@link ModBiomes#CAVE_BIOMES} 按区域坐标确定性选择。</li>
 * </ul>
 * 在区块生成时一次性写入整块的所有 vertical spans，避免逐个洞穴方块调用 {@code set} 造成大量碎片区间。
 */
public final class EndCaveBiomeDecider
{
	private static final double CAVE_REGION_FREQ = 0.004;
	private static final double CAVE_REGION_THRESHOLD = 0.1;

	private static volatile long noisesSeed = Long.MIN_VALUE;
	private static volatile OpenSimplexNoise jitterNoise;
	private static volatile OpenSimplexNoise caveRegionNoise;

	private EndCaveBiomeDecider()
	{
	}

	public static void init(long seed)
	{
		ensureNoises(seed);
	}

	private static void ensureNoises(long seed)
	{
		if (noisesSeed == seed && jitterNoise != null && caveRegionNoise != null)
		{
			return;
		}
		synchronized (EndCaveBiomeDecider.class)
		{
			if (noisesSeed != seed || jitterNoise == null || caveRegionNoise == null)
			{
				jitterNoise = new OpenSimplexNoise(seed ^ 0xCA7E15L);
				caveRegionNoise = new OpenSimplexNoise(seed ^ 0x0CA5E9A7EL);
				noisesSeed = seed;
			}
		}
	}

	/**
	 * 为即将生成的区块构建 {@link UndergroundBiomes#generated(World, int, int, int[])} 需要的数据：
	 * 每 4 个 int 为 column(z &lt;&lt; 4 | x)、fromY、toYExclusive、biomeId。
	 */
	public static int[] buildSpans(World world, int chunkX, int chunkZ)
	{
		final int topSetting = GeneratorOptions.getCaveBiomesTopY();
		if (world == null || world.isRemote || topSetting <= 0 || !TerrainGenerator.isInitialized()
				|| !RetroCompat.isLoaded() || !UndergroundBiomesCompat.isAvailable())
		{
			return new int[0];
		}
		ensureNoises(TerrainGenerator.noiseSeed);

		final int maxHeight = TerrainGenerator.NOISE_HEIGHT;
		final int jitter = GeneratorOptions.getCaveBiomesTopJitter();
		final int chunkBlockX = chunkX << 4;
		final int chunkBlockZ = chunkZ << 4;
		int[] spans = new int[256 * 4];
		int count = 0;

		for (int lx = 0; lx < 16; lx++)
		{
			int wx = chunkBlockX + lx;
			int qx = Math.floorDiv(wx, 4);
			for (int lz = 0; lz < 16; lz++)
			{
				int wz = chunkBlockZ + lz;
				int qz = Math.floorDiv(wz, 4);

				if (GenLayerBetterEndBiomes.isCenterIsland(qx, qz))
				{
					continue;
				}
				if (!TerrainGenerator.isLand(qx, qz, maxHeight))
				{
					continue;
				}

				Biome surfaceBiome = world.getBiome(new BlockPos(wx, 64, wz));
				BetterEndBiome surface = ModBiomes.getFromBiome(surfaceBiome);
				if (surface == null || !surface.hasCaves() || isVoidBiome(surface))
				{
					continue;
				}

				if (caveRegionNoise.eval(wx * CAVE_REGION_FREQ, wz * CAVE_REGION_FREQ) <= CAVE_REGION_THRESHOLD)
				{
					continue;
				}

				double top = topSetting + jitterNoise.eval(wx * 0.03, wz * 0.03) * jitter;
				int toYExclusive = (int) Math.floor(top) + 1;
				if (toYExclusive <= 0)
				{
					continue;
				}
				if (toYExclusive > 256)
				{
					toYExclusive = 256;
				}

				int caveBiomeId = pickCaveBiomeId(wx, wz);
				if (caveBiomeId < 0)
				{
					continue;
				}

				spans[count++] = (lz << 4) | lx;
				spans[count++] = 0;
				spans[count++] = toYExclusive;
				spans[count++] = caveBiomeId;
			}
		}
		return Arrays.copyOf(spans, count);
	}

	private static boolean isVoidBiome(BetterEndBiome biome)
	{
		for (BetterEndBiome voidBiome : ModBiomes.VOID_BIOMES.getBiomes())
		{
			if (voidBiome == biome || voidBiome.getID().equals(biome.getID()))
			{
				return true;
			}
		}
		return false;
	}

	private static int pickCaveBiomeId(int blockX, int blockZ)
	{
		int quartSize = Math.max(1, GeneratorOptions.getBiomeSizeCaves());
		int cellX = Math.floorDiv(blockX, quartSize * 4);
		int cellZ = Math.floorDiv(blockZ, quartSize * 4);
		int hash = (int) TerrainGenerator.noiseSeed
				^ (cellX * 374761393)
				^ (cellZ * 668265263)
				^ 0xCA7E15;
		hash = (hash ^ (hash >> 13)) * 1274126177;
		hash ^= hash >> 16;
		Random random = new Random(hash);

		BetterEndBiome biome = ModBiomes.CAVE_BIOMES.getBiome(random);
		if (biome == null)
		{
			return -1;
		}
		BetterEndBiome sub = biome.getSubBiome(random);
		if (sub != null)
		{
			biome = sub;
		}
		Biome actual = biome.getActualBiome() != null ? biome.getActualBiome() : biome.getBiome();
		return actual == null ? -1 : Biome.getIdForBiome(actual);
	}
}
