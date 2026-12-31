package mod.beethoven92.betterendforge.common.integration;

import mod.beethoven92.betterendforge.common.tileentity.EndShelfTileEntity;
import net.minecraftforge.fml.client.registry.ClientRegistry;

/**
 * 仅客户端加载的 RetroFuture 方块实体渲染器，隔离服务端类加载。
 */
public final class RetroFutureClientContent
{
	private RetroFutureClientContent()
	{
	}

	public static void registerShelfRenderer()
	{
		ClientRegistry.bindTileEntitySpecialRenderer(
				EndShelfTileEntity.class,
				new com.canoestudio.retrofuturetrickytrials.shelf.client.RenderShelf());
	}
}
