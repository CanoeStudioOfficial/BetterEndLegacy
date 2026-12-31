package mod.beethoven92.betterendforge.common.integration;

import java.lang.reflect.Method;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * RetroFutureCore 含水 API（{@code com.canoestudio.retrofuturecore.waterlog.Waterlogging}）的软适配。
 * <p>
 * 安装 RetroFuture 时通过反射调用真实实现；没有 RetroFuture 时安全降级：
 * 含水查询回退到原版水方块判断，含水写入/放置回退到普通 {@code setBlockState}。
 */
public final class WaterlogCompat
{
	private static final Method M_IS_AVAILABLE;
	private static final Method M_HAS_WATER;
	private static final Method M_CAN_HOLD_WATER;
	private static final Method M_SET_WATER;
	private static final Method M_PLACE_WITH_WATER;
	private static final Method M_PLACE_KEEPING_WATER;

	static
	{
		Method isAvailable = null;
		Method hasWater = null;
		Method canHoldWater = null;
		Method setWater = null;
		Method placeWithWater = null;
		Method placeKeepingWater = null;
		if (RetroCompat.isLoaded())
		{
			try
			{
				Class<?> cls = Class.forName("com.canoestudio.retrofuturecore.waterlog.Waterlogging");
				isAvailable = cls.getMethod("isAvailable");
				hasWater = cls.getMethod("hasWater", IBlockAccess.class, BlockPos.class);
				canHoldWater = cls.getMethod("canHoldWater", IBlockState.class, World.class, BlockPos.class);
				setWater = cls.getMethod("setWater", World.class, BlockPos.class, boolean.class, int.class);
				placeWithWater = cls.getMethod("placeWithWater", World.class, BlockPos.class, IBlockState.class, int.class);
				placeKeepingWater = cls.getMethod("placeKeepingWater", World.class, BlockPos.class, IBlockState.class, int.class);
			}
			catch (Throwable throwable)
			{
				isAvailable = null;
				hasWater = null;
				canHoldWater = null;
				setWater = null;
				placeWithWater = null;
				placeKeepingWater = null;
			}
		}
		M_IS_AVAILABLE = isAvailable;
		M_HAS_WATER = hasWater;
		M_CAN_HOLD_WATER = canHoldWater;
		M_SET_WATER = setWater;
		M_PLACE_WITH_WATER = placeWithWater;
		M_PLACE_KEEPING_WATER = placeKeepingWater;
	}

	private WaterlogCompat()
	{
	}

	public static boolean isAvailable()
	{
		if (M_IS_AVAILABLE == null)
		{
			return false;
		}
		try
		{
			return (Boolean) M_IS_AVAILABLE.invoke(null);
		}
		catch (Throwable throwable)
		{
			return false;
		}
	}

	public static boolean hasWater(IBlockAccess world, BlockPos pos)
	{
		if (M_HAS_WATER != null)
		{
			try
			{
				return (Boolean) M_HAS_WATER.invoke(null, world, pos);
			}
			catch (Throwable throwable)
			{
				// fallback to vanilla water check below
			}
		}
		return world != null && world.getBlockState(pos).getMaterial() == Material.WATER;
	}

	public static boolean canHoldWater(IBlockState state, World world, BlockPos pos)
	{
		if (M_CAN_HOLD_WATER == null)
		{
			return false;
		}
		try
		{
			return (Boolean) M_CAN_HOLD_WATER.invoke(null, state, world, pos);
		}
		catch (Throwable throwable)
		{
			return false;
		}
	}

	public static boolean setWater(World world, BlockPos pos, boolean water, int flags)
	{
		if (M_SET_WATER == null || world == null || world.isRemote)
		{
			return false;
		}
		try
		{
			return (Boolean) M_SET_WATER.invoke(null, world, pos, water, flags);
		}
		catch (Throwable throwable)
		{
			return false;
		}
	}

	public static boolean placeWithWater(World world, BlockPos pos, IBlockState state, int flags)
	{
		if (M_PLACE_WITH_WATER != null)
		{
			try
			{
				return (Boolean) M_PLACE_WITH_WATER.invoke(null, world, pos, state, flags);
			}
			catch (Throwable throwable)
			{
				// fall through to plain placement
			}
		}
		return world.setBlockState(pos, state, flags);
	}

	public static boolean placeKeepingWater(World world, BlockPos pos, IBlockState state, int flags)
	{
		if (M_PLACE_KEEPING_WATER != null)
		{
			try
			{
				return (Boolean) M_PLACE_KEEPING_WATER.invoke(null, world, pos, state, flags);
			}
			catch (Throwable throwable)
			{
				// fall through to plain placement
			}
		}
		return world.setBlockState(pos, state, flags);
	}
}
