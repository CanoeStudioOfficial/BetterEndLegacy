package mod.beethoven92.betterendforge.common.integration;

import net.minecraftforge.fml.common.Loader;

/**
 * RetroFuture 软依赖检测。
 * <p>
 * RetroFuture 提供的高版本回移内容（长矛、悬挂告示牌、书架、锻造模板、船、硫磺尖刺等）
 * 在缺少 RetroFuture 时需要整体跳过；同时 RetroFutureCore 的含水/模拟 3D 群系 API
 * 也需要降级为无 RetroFuture 时的 vanilla 行为。
 */
public final class RetroCompat
{
	public static final String MOD_ID = "retrofuturecore";

	private static final boolean LOADED = Loader.isModLoaded(MOD_ID) || Loader.isModLoaded("retrofuture");

	private RetroCompat()
	{
	}

	public static boolean isLoaded()
	{
		return LOADED;
	}
}
