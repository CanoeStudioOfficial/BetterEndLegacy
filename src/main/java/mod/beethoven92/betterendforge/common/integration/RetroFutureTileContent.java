package mod.beethoven92.betterendforge.common.integration;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.tileentity.EndChiseledBookshelfTileEntity;
import mod.beethoven92.betterendforge.common.tileentity.EndHangingSignTileEntity;
import mod.beethoven92.betterendforge.common.tileentity.EndShelfTileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

/**
 * RetroFuture 依赖的高版本方块实体。仅在检测到 RetroFuture 时通过 {@link RetroFutureBridge} 加载。
 */
public final class RetroFutureTileContent
{
	private RetroFutureTileContent()
	{
	}

	public static void registerTileEntities()
	{
		GameRegistry.registerTileEntity(EndHangingSignTileEntity.class, new ResourceLocation(BetterEnd.MOD_ID, "hanging_sign"));
		GameRegistry.registerTileEntity(EndShelfTileEntity.class, new ResourceLocation(BetterEnd.MOD_ID, "shelf"));
		GameRegistry.registerTileEntity(EndChiseledBookshelfTileEntity.class, new ResourceLocation(BetterEnd.MOD_ID, "chiseled_bookshelf"));
	}
}
