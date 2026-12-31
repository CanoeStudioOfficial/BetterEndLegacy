package mod.beethoven92.betterendforge.common.world.generator;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.world.biome.BetterEndBiome;
import net.minecraft.init.Biomes;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.layer.GenLayer;

/**
 * 现代 BetterEnd 的末地群系层（1.12.2 GenLayer 版本）。
 * <p>
 * 对应 26.3 中 WoVer End 群系源 + {@code EndLandBiomeDecider} 的职责：
 * <ul>
 *   <li>用 {@link TerrainGenerator#isLand(int, int, int)} 决定当前四分之一坐标（quart）是陆地还是虚空岛屿；</li>
 *   <li>陆地列从 {@link ModBiomes#LAND_BIOMES} 选择，虚空列从 {@link ModBiomes#VOID_BIOMES} 选择；</li>
 *   <li>按 {@link GeneratorOptions#getBiomeSizeLand()} / {@link GeneratorOptions#getBiomeSizeVoid()} 划分群系区域，
 *       并基于世界种子 + 区域坐标确定性采样权重树；</li>
 *   <li>保留原版中央末地岛的 {@link Biomes#SKY}（与 26.3 的 END_CENTER 对应）。</li>
 * </ul>
 * 第一层使用 quart 坐标（区块生成时使用），第二层使用方块坐标（{@code getBiomes} 采样时使用）。
 */
public class GenLayerBetterEndBiomes extends GenLayer
{
	private static final long CENTER_RADIUS_CHUNKS_SQ = 2048L;

	private final long worldSeed;
	private final boolean blockCoordinates;
	private final Map<Long, Integer> cache = new HashMap<Long, Integer>();
	private final int skyId;

	public GenLayerBetterEndBiomes(long seed, boolean blockCoordinates)
	{
		super(seed);
		this.worldSeed = seed;
		this.blockCoordinates = blockCoordinates;
		this.skyId = Biome.getIdForBiome(Biomes.SKY);
	}

	@Override
	public int[] getInts(int areaX, int areaZ, int areaWidth, int areaHeight)
	{
		int[] result = new int[areaWidth * areaHeight];
		for (int z = 0; z < areaHeight; z++)
		{
			int wz = areaZ + z;
			int qz = blockCoordinates ? Math.floorDiv(wz, 4) : wz;
			for (int x = 0; x < areaWidth; x++)
			{
				int wx = areaX + x;
				int qx = blockCoordinates ? Math.floorDiv(wx, 4) : wx;
				result[z * areaWidth + x] = getBiomeId(qx, qz);
			}
		}
		return result;
	}

	public static boolean isCenterIsland(int quarterX, int quarterZ)
	{
		int chunkX = quarterX >> 2;
		int chunkZ = quarterZ >> 2;
		return (long) chunkX * chunkX + (long) chunkZ * chunkZ <= CENTER_RADIUS_CHUNKS_SQ;
	}

	private int getBiomeId(int qx, int qz)
	{
		long key = ((long) qx << 32) ^ (qz & 0xFFFFFFFFL);
		Integer cached = cache.get(key);
		if (cached != null)
		{
			return cached;
		}

		int id;
		if (!TerrainGenerator.isInitialized())
		{
			id = skyId;
		}
		else
		{
			if (isCenterIsland(qx, qz))
			{
				// 中央主岛保持原版末地群系（26.3: IS_END_CENTER）。
				id = skyId;
			}
			else
			{
				boolean land = TerrainGenerator.isLand(qx, qz, TerrainGenerator.NOISE_HEIGHT);
				int size = land ? GeneratorOptions.getBiomeSizeLand() : GeneratorOptions.getBiomeSizeVoid();
				int quartSize = Math.max(1, size >> 2);
				int cellX = Math.floorDiv(qx, quartSize);
				int cellZ = Math.floorDiv(qz, quartSize);

				int hash = (int) worldSeed ^ (cellX * 374761393) ^ (cellZ * 668265263) ^ (land ? 0x51ED270B : 0x2F7A96E1);
				hash = (hash ^ (hash >> 13)) * 1274126177;
				hash ^= hash >> 16;
				Random random = new Random(hash);

				BiomePicker picker = land ? ModBiomes.LAND_BIOMES : ModBiomes.VOID_BIOMES;
				BetterEndBiome biome = picker.getBiome(random);
				if (biome == null)
				{
					biome = land ? ModBiomes.END_LAND : ModBiomes.END_VOID;
				}
				BetterEndBiome sub = biome.getSubBiome(random);
				if (sub != null)
				{
					biome = sub;
				}
				Biome actual = biome.getActualBiome() != null ? biome.getActualBiome() : biome.getBiome();
				id = actual != null ? Biome.getIdForBiome(actual) : skyId;
				if (id < 0)
				{
					id = skyId;
				}
			}
		}

		if (cache.size() > 8192)
		{
			cache.clear();
		}
		cache.put(key, id);
		return id;
	}
}
