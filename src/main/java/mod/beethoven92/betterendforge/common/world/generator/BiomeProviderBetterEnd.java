package mod.beethoven92.betterendforge.common.world.generator;

import git.jbredwards.nether_api.api.event.NetherAPIInitBiomeGensEvent;
import git.jbredwards.nether_api.api.registry.INetherAPIRegistry;
import git.jbredwards.nether_api.mod.common.world.biome.BiomeProviderTheEnd;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraftforge.common.MinecraftForge;

/**
 * 26.3 现代末地群系源（WoverEndBiomeSource + EndLandBiomeDecider/EndCaveBiomeDecider）在 1.12.2 的适配。
 * <p>
 * 通过继承 Nether API 的 {@link BiomeProviderTheEnd} 保持既有群系注册/事件兼容，但把原来基于
 * {@code islandNoise} 与 Nether API 生硬混合的 {@code GenLayerEnd} 完全替换为
 * {@link GenLayerBetterEndBiomes}——群系现在由 {@link TerrainGenerator} 的真实岛屿密度场驱动。
 * 1.12.2 的原版区块只支持 2D 群系数组（每列一个群系），因此 26.3 的垂直洞穴群系带无法在群系层直接表达，
 * 洞穴内容仍由现有洞穴结构/特征放置。
 */
public class BiomeProviderBetterEnd extends BiomeProviderTheEnd
{
	public BiomeProviderBetterEnd(World world)
	{
		super(world);
		TerrainGenerator.initNoise(world.getSeed(), world);
	}

	@Override
	public GenLayer[] getBiomeGenerators(WorldType worldType, long seed, INetherAPIRegistry registry)
	{
		if (!GeneratorOptions.useNewGenerator())
		{
			return super.getBiomeGenerators(worldType, seed, registry);
		}
		return new GenLayer[] {
				new GenLayerBetterEndBiomes(seed, false),
				new GenLayerBetterEndBiomes(seed, true)
		};
	}

	@Override
	public GenLayer[] getModdedBiomeGenerators(WorldType worldType, long seed, GenLayer[] original)
	{
		NetherAPIInitBiomeGensEvent.End event = new NetherAPIInitBiomeGensEvent.End(worldType, seed, original);
		MinecraftForge.TERRAIN_GEN_BUS.post(event);
		return event.biomeGenerators;
	}
}
