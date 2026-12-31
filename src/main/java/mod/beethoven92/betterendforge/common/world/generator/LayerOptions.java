package mod.beethoven92.betterendforge.common.world.generator;

import mod.beethoven92.betterendforge.config.jsons.JsonConfig;
import net.minecraft.util.math.MathHelper;

/**
 * 26.3 版 {@code org.betterx.betterend.world.generator.LayerOptions} 的 1.12.2 移植。
 * <p>
 * 与旧版使用绝对 Y 值不同，现代实现把岛屿中心高度与高度变化保存为 0..1 的比例，
 * 在 {@link IslandLayer} 中乘以世界噪声高度（{@link TerrainGenerator#NOISE_HEIGHT}）后使用；
 * 同时新增了控制岛屿覆盖率的 {@link #coverage} 字段。
 */
public class LayerOptions
{
	public final float distance;
	public final float scale;
	public final float rawCoverage;
	public final float coverage;
	public final float averageHeight;
	public final float heightVariation;
	public final float minY;
	public final float maxY;
	public final long centerDist;
	public final boolean hasCentralIsland;

	public LayerOptions(float distance, float scale, float averageHeight, float heightVariation, boolean hasCentral)
	{
		this.distance = clampDistance(distance);
		this.scale = clampScale(scale);
		this.averageHeight = clampAverageHeight(averageHeight);
		this.heightVariation = clampVariation(heightVariation);
		this.rawCoverage = 0.5F;
		this.coverage = clampCoverage(this.rawCoverage);
		this.hasCentralIsland = hasCentral;

		this.minY = this.averageHeight - this.heightVariation;
		this.maxY = this.averageHeight + this.heightVariation;
		this.centerDist = MathHelper.floor(1000.0F / this.distance);
	}

	public LayerOptions(String name, JsonConfig config, float distance, float scale, float averageHeight, float heightVariation, boolean hasCentral)
	{
		this.distance = clampDistance(config.getFloat(name, "distance", distance));
		this.scale = clampScale(config.getFloat(name, "scale", scale));
		this.averageHeight = clampAverageHeight(config.getFloat(name, "averageHeight", averageHeight * 128.0F));
		this.heightVariation = clampVariation(config.getFloat(name, "heightVariation", heightVariation * 128.0F));
		this.rawCoverage = clampRawCoverage(config.getFloat(name, "coverage", 0.5F));
		this.coverage = clampCoverage(this.rawCoverage);
		this.hasCentralIsland = config.getBoolean(name, "hasCentralIsland", hasCentral);

		this.minY = this.averageHeight - this.heightVariation;
		this.maxY = this.averageHeight + this.heightVariation;
		this.centerDist = MathHelper.floor(1000.0F / this.distance);
	}

	private float clampDistance(float value)
	{
		return MathHelper.clamp(value, 1.0F, 8192.0F);
	}

	private float clampScale(float value)
	{
		return MathHelper.clamp(value, 0.1F, 1024.0F);
	}

	private float clampRawCoverage(float value)
	{
		return MathHelper.clamp(value, 0.0F, 1.0F);
	}

	private float clampCoverage(float value)
	{
		return 0.9999F - MathHelper.clamp(value, 0.0F, 1.0F) * 2.0F;
	}

	private float clampAverageHeight(float value)
	{
		// 兼容旧配置里 0..255 的绝对高度（例如默认 70），现代配置为 0..1 的比例（70 / 128）。
		if (value > 1.0F)
		{
			value /= 128.0F;
		}
		return MathHelper.clamp(value, 0.0F, 1.0F);
	}

	private float clampVariation(float value)
	{
		if (value > 1.0F)
		{
			value /= 128.0F;
		}
		return MathHelper.clamp(value, 0.0F, 1.0F);
	}
}
