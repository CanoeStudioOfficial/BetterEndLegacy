package mod.beethoven92.betterendforge.common.init;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class ModCreativeTabs {
	public static final CreativeTabs BLOCKS = new CreativeTabs("betterendforge.blocks") {
		@Override
		public ItemStack createIcon() {
			return new ItemStack(ModBlocks.FLAVOLITE.bricks);
		}
	};

	public static final CreativeTabs ITEMS = new CreativeTabs("betterendforge.items") {
		@Override
		public ItemStack createIcon() {
			return new ItemStack(ModItems.AETERNIUM_INGOT);
		}
	};

	public static final CreativeTabs NATURE = new CreativeTabs("betterendforge.nature") {
		@Override
		public ItemStack createIcon() {
			return new ItemStack(ModBlocks.LUMECORN_SEED);
		}
	};

	// Kept as the default tab used during early registration; items are sorted into the three tabs afterwards.
	public static final CreativeTabs CREATIVE_TAB = BLOCKS;
}
