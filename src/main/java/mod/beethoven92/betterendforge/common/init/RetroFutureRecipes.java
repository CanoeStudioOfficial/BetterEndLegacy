package mod.beethoven92.betterendforge.common.init;

import com.canoestudio.retrofuturecore.tweak.RecipeTweaks;
import com.canoestudio.retrofuturecore.tweak.TweakRecipe;

import mod.beethoven92.betterendforge.common.block.material.StoneMaterial;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;

/**
 * Registers the extra stonecutter/blast furnace cuts that 26.3 adds on top of
 * the recipes RetroFuture derives automatically from crafting and furnace recipes.
 */
public final class RetroFutureRecipes
{
	private RetroFutureRecipes()
	{
	}

	public static void register()
	{
		for (StoneMaterial material : StoneMaterial.getMaterials())
		{
			addStonecutter(material.stone, material.polished);
			addStonecutter(material.stone, material.tiles);
			addStonecutter(material.stone, material.pillar);
		}
		addBlasting(Blocks.END_BRICKS, new ItemStack(ModBlocks.END_STONE_BRICK_CRACKED));
	}

	private static void addStonecutter(Block input, Block output)
	{
		RecipeTweaks.STONECUTTER_RECIPES.add(new TweakRecipe(
				Ingredient.fromStacks(new ItemStack(input)),
				new ItemStack(output),
				null,
				0.0F));
	}

	private static void addBlasting(Block input, ItemStack output)
	{
		RecipeTweaks.BLAST_FURNACE_RECIPES.add(new TweakRecipe(
				Ingredient.fromStacks(new ItemStack(input)),
				output,
				null,
				0.0F));
	}
}
