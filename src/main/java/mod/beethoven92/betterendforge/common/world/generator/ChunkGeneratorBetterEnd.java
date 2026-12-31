package mod.beethoven92.betterendforge.common.world.generator;

import mod.beethoven92.betterendforge.common.integration.UndergroundBiomesCompat;

import git.jbredwards.nether_api.mod.common.world.biome.BiomeProviderTheEnd;
import git.jbredwards.nether_api.mod.common.world.gen.ChunkGeneratorTheEnd;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

/**
 * 26.3 现代 BetterEnd 岛屿地形在 1.12.2 的区块生成器。
 * <p>
 * 继承 Nether API 的 {@link ChunkGeneratorTheEnd} 以保留结构生成、末地城、结构方块等既有能力，
 * 但 {@link #setBlocksInPrimer(int, int, ChunkPrimer)} 不再调用原版 {@code ChunkGeneratorEnd}
 * 的固定噪声岛，而是使用 {@link TerrainGenerator} 的三层 SDF 岛屿密度场：
 * 以 8x4x8 单元格角点采样（与 26.3 的 IslandTerrainDensityFunction 一致），再对每个方块做三线性插值。
 */
public class ChunkGeneratorBetterEnd extends ChunkGeneratorTheEnd
{
	private static final IBlockState END_STONE = Blocks.END_STONE.getDefaultState();
	private final World worldRef;

	public ChunkGeneratorBetterEnd(World world, boolean mapFeatures, BiomeProviderTheEnd biomeProvider, BlockPos spawnPoint)
	{
		super(world, mapFeatures, biomeProvider, spawnPoint);
		this.worldRef = world;
		TerrainGenerator.initNoise(world.getSeed(), world);
	}

	@Override
	public void setBlocksInPrimer(int chunkX, int chunkZ, ChunkPrimer primer)
	{
		if (!GeneratorOptions.useNewGenerator() || !TerrainGenerator.isInitialized())
		{
			super.setBlocksInPrimer(chunkX, chunkZ, primer);
			return;
		}
		generateIslandTerrain(chunkX, chunkZ, primer);

		// 用 RetroFutureCore 的模拟 3D 群系，在区块生成时写入整块洞穴群系垂直区间（未安装时自动跳过）。
		if (UndergroundBiomesCompat.isAvailable())
		{
			int[] spans = EndCaveBiomeDecider.buildSpans(worldRef, chunkX, chunkZ);
			UndergroundBiomesCompat.generated(worldRef, chunkX, chunkZ, spans);
		}
	}

	private static void generateIslandTerrain(int chunkX, int chunkZ, ChunkPrimer primer)
	{
		final int scaleXZ = (int) TerrainGenerator.SCALE_XZ;
		final int scaleY = (int) TerrainGenerator.SCALE_Y;
		final int maxHeight = TerrainGenerator.NOISE_HEIGHT;
		final int layers = maxHeight / scaleY + 1;
		final int chunkBlockX = chunkX << 4;
		final int chunkBlockZ = chunkZ << 4;
		final int cellX0 = Math.floorDiv(chunkBlockX, scaleXZ);
		final int cellZ0 = Math.floorDiv(chunkBlockZ, scaleXZ);

		final double[][][] columns = new double[3][3][];
		for (int cx = 0; cx < 3; cx++)
		{
			for (int cz = 0; cz < 3; cz++)
			{
				double[] buffer = new double[layers];
				TerrainGenerator.fillTerrainDensity(buffer, (cellX0 + cx) * scaleXZ, (cellZ0 + cz) * scaleXZ, scaleXZ, scaleY, maxHeight);
				columns[cx][cz] = buffer;
			}
		}

		for (int x = 0; x < 16; x++)
		{
			int worldX = chunkBlockX + x;
			int cellX = Math.floorDiv(worldX, scaleXZ);
			int relX = cellX - cellX0;
			if (relX < 0 || relX > 1)
			{
				relX = Math.max(0, Math.min(1, relX));
			}
			double tx = (worldX - cellX * scaleXZ) / (double) scaleXZ;

			for (int z = 0; z < 16; z++)
			{
				int worldZ = chunkBlockZ + z;
				int cellZ = Math.floorDiv(worldZ, scaleXZ);
				int relZ = cellZ - cellZ0;
				if (relZ < 0 || relZ > 1)
				{
					relZ = Math.max(0, Math.min(1, relZ));
				}
				double tz = (worldZ - cellZ * scaleXZ) / (double) scaleXZ;

				double[] c00 = columns[relX][relZ];
				double[] c10 = columns[relX + 1][relZ];
				double[] c01 = columns[relX][relZ + 1];
				double[] c11 = columns[relX + 1][relZ + 1];

				for (int y = 0; y < maxHeight; y++)
				{
					int layer = y / scaleY;
					double ty = (y - layer * scaleY) / (double) scaleY;
					int layer1 = Math.min(layer + 1, layers - 1);

					double d00 = lerp(tx, c00[layer], c10[layer]);
					double d10 = lerp(tx, c01[layer], c11[layer]);
					double d0 = lerp(tz, d00, d10);

					double d001 = lerp(tx, c00[layer1], c10[layer1]);
					double d101 = lerp(tx, c01[layer1], c11[layer1]);
					double d1 = lerp(tz, d001, d101);

					if (lerp(ty, d0, d1) > 0)
					{
						primer.setBlockState(x, y, z, END_STONE);
					}
				}
			}
		}
	}

	private static double lerp(double t, double a, double b)
	{
		return a + (b - a) * t;
	}
}
