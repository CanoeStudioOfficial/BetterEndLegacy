package mod.beethoven92.betterendforge.common.integration;

import com.canoestudio.retrofuturecore.boat.BoatItems;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.block.material.WoodenMaterial;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModBoats;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.event.RegistryEvent;

/**
 * RetroFutureCore 的船/箱船 API。仅在检测到 RetroFuture 时通过 {@link RetroFutureBridge} 加载。
 */
public final class RetroFutureBoatContent
{
	public static final BoatItems BOATS = new BoatItems(BetterEnd.MOD_ID)
			.wood("dragon_tree", false, () -> planks(ModBlocks.DRAGON_TREE), () -> true)
			.wood("end_lotus", true, () -> planks(ModBlocks.END_LOTUS), () -> true)
			.wood("helix_tree", false, () -> planks(ModBlocks.HELIX_TREE), () -> true)
			.wood("jellyshroom", false, () -> planks(ModBlocks.JELLYSHROOM), () -> true)
			.wood("lacugrove", false, () -> planks(ModBlocks.LACUGROVE), () -> true)
			.wood("lucernia", false, () -> planks(ModBlocks.LUCERNIA), () -> true)
			.wood("mossy_glowshroom", false, () -> planks(ModBlocks.MOSSY_GLOWSHROOM), () -> true)
			.wood("pythadendron", false, () -> planks(ModBlocks.PYTHADENDRON), () -> true)
			.wood("tenanea", false, () -> planks(ModBlocks.TENANEA), () -> true)
			.wood("umbrella_tree", false, () -> planks(ModBlocks.UMBRELLA_TREE), () -> true);

	private RetroFutureBoatContent()
	{
	}

	private static ItemStack planks(WoodenMaterial material)
	{
		return new ItemStack(material.planks);
	}

	public static void registerBoats(RegistryEvent.Register<Item> event)
	{
		BOATS.registerItems(event.getRegistry(), ModBoats::item, true);
	}

	public static void registerRecipes(RegistryEvent.Register<IRecipe> event)
	{
		BOATS.registerRecipes(event.getRegistry());
	}
}
