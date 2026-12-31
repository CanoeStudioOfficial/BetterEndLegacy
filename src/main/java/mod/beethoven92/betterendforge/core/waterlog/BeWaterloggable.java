package mod.beethoven92.betterendforge.core.waterlog;

/**
 * BetterEnd 的含水方块标记接口。
 * <p>
 * 源码中不再直接 implements RetroFutureCore 的 {@code Waterloggable}，避免在没有安装
 * RetroFuture 时类加载直接抛出 {@code NoClassDefFoundError}。
 * {@code BetterEndTransformer} 会在检测到 RetroFutureCore 存在时，为该标记接口的实现类
 * 动态补上 RetroFuture 的 {@code Waterloggable}（以及 Fluidlogged API 桥接接口）。
 */
public interface BeWaterloggable
{
}
