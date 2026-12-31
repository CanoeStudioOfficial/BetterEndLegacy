package mod.beethoven92.betterendforge.common.integration;

import java.lang.reflect.Method;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/**
 * RetroFutureCore 模拟 3D 地下群系 API（{@code UndergroundBiomes}）的软适配。
 * <p>
 * 没有 RetroFuture 时 {@link #biomeAt} 回退到原版 2D {@code world.getBiome}，
 * {@link #at}/{@link #generated}/{@link #set} 均安全返回空操作。
 */
public final class UndergroundBiomesCompat
{
	private static final Method M_BIOME_AT;
	private static final Method M_AT;
	private static final Method M_SET;
	private static final Method M_GENERATED;

	static
	{
		Method biomeAt = null;
		Method at = null;
		Method set = null;
		Method generated = null;
		if (RetroCompat.isLoaded())
		{
			try
			{
				Class<?> cls = Class.forName("com.canoestudio.retrofuturecore.worldgen.UndergroundBiomes");
				biomeAt = cls.getMethod("biomeAt", World.class, BlockPos.class);
				at = cls.getMethod("at", World.class, BlockPos.class);
				set = cls.getMethod("set", World.class, int.class, int.class, int.class, int.class, Biome.class);
				generated = cls.getMethod("generated", World.class, int.class, int.class, int[].class);
			}
			catch (Throwable throwable)
			{
				biomeAt = null;
				at = null;
				set = null;
				generated = null;
			}
		}
		M_BIOME_AT = biomeAt;
		M_AT = at;
		M_SET = set;
		M_GENERATED = generated;
	}

	private UndergroundBiomesCompat()
	{
	}

	public static boolean isAvailable()
	{
		return M_BIOME_AT != null && M_GENERATED != null;
	}

	public static Biome biomeAt(World world, BlockPos pos)
	{
		if (M_BIOME_AT != null)
		{
			try
			{
				Biome biome = (Biome) M_BIOME_AT.invoke(null, world, pos);
				if (biome != null)
				{
					return biome;
				}
			}
			catch (Throwable throwable)
			{
				// fallback to 2D biome
			}
		}
		return world != null ? world.getBiome(pos) : null;
	}

	public static Biome at(World world, BlockPos pos)
	{
		if (M_AT == null)
		{
			return null;
		}
		try
		{
			return (Biome) M_AT.invoke(null, world, pos);
		}
		catch (Throwable throwable)
		{
			return null;
		}
	}

	public static void set(World world, int x, int z, int fromY, int toYExclusive, Biome biome)
	{
		if (M_SET == null || biome == null)
		{
			return;
		}
		try
		{
			M_SET.invoke(null, world, x, z, fromY, toYExclusive, biome);
		}
		catch (Throwable throwable)
		{
			// ignore
		}
	}

	public static void generated(World world, int chunkX, int chunkZ, int[] spans)
	{
		if (M_GENERATED == null || spans == null)
		{
			return;
		}
		try
		{
			M_GENERATED.invoke(null, world, chunkX, chunkZ, spans);
		}
		catch (Throwable throwable)
		{
			// ignore
		}
	}
}
