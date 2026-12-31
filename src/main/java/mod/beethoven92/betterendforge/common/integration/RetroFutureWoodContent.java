package mod.beethoven92.betterendforge.common.integration;

import mod.beethoven92.betterendforge.common.block.EndChiseledBookshelfBlock;
import mod.beethoven92.betterendforge.common.block.EndShelfBlock;
import mod.beethoven92.betterendforge.common.block.HangingSignBlock;
import mod.beethoven92.betterendforge.common.block.HangingWallSignBlock;
import mod.beethoven92.betterendforge.common.block.material.WoodenMaterial;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModCreativeTabs;
import mod.beethoven92.betterendforge.common.init.ModItems;
import mod.beethoven92.betterendforge.common.item.HangingSignItem;
import mod.beethoven92.betterendforge.core.duck.BlockAccessor;
import net.minecraft.block.SoundType;
import net.minecraft.init.Blocks;

/**
 * 高版本木质内容：悬挂告示牌（1.20）、书架（1.21）、雕纹书架（1.20）。
 * 仅在检测到 RetroFuture 时通过 {@link RetroFutureBridge} 反射加载。
 */
public final class RetroFutureWoodContent
{
	private RetroFutureWoodContent()
	{
	}

	public static void register(WoodenMaterial material)
	{
		material.hanging_sign = ModBlocks.registerBlock(material.name + "_hanging_sign",
				() -> ((BlockAccessor) new HangingSignBlock().setHardness(1.0F)).invokeSetSoundType(SoundType.WOOD));
		material.hanging_wall_sign = ModBlocks.registerBlock(material.name + "_hanging_wall_sign",
				() -> ((BlockAccessor) new HangingWallSignBlock().setHardness(1.0F)).invokeSetSoundType(SoundType.WOOD));
		material.hanging_sign_item = new HangingSignItem(
				(HangingSignBlock) material.hanging_sign,
				(HangingWallSignBlock) material.hanging_wall_sign
		).setRegistryName(material.name + "_hanging_sign").setCreativeTab(ModCreativeTabs.CREATIVE_TAB);
		ModItems.ITEMS.add(material.hanging_sign_item);

		material.shelf_block = ModBlocks.registerBlockWithDefaultItem(material.name + "_shelf", () -> new EndShelfBlock());
		material.chiseled_bookshelf = ModBlocks.registerBlockWithDefaultItem(material.name + "_chiseled_bookshelf",
				() -> new EndChiseledBookshelfBlock());
		Blocks.FIRE.setFireInfo(material.shelf_block, 30, 20);
		Blocks.FIRE.setFireInfo(material.chiseled_bookshelf, 30, 20);
	}
}
