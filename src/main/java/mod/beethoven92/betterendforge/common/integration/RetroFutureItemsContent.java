package mod.beethoven92.betterendforge.common.integration;

import com.canoestudio.retrofuturetrickytrials.spear.SpearTier;

import mod.beethoven92.betterendforge.common.init.ModCreativeTabs;
import mod.beethoven92.betterendforge.common.init.ModItems;
import mod.beethoven92.betterendforge.common.item.ModItemTier;
import mod.beethoven92.betterendforge.common.item.SmithingTemplateItem;
import mod.beethoven92.betterendforge.common.item.SpearItem;
import net.minecraft.item.Item;

/**
 * 高版本（1.20+ / RetroFuture）物品：长矛、长矛尖、锻造模板。
 * 仅在检测到 RetroFuture 时由 {@link RetroFutureBridge} 通过反射加载。
 */
public final class RetroFutureItemsContent
{
	private RetroFutureItemsContent()
	{
	}

	public static void register()
	{
		ModItems.THALLASIUM_SPEAR = ModItems.registerItem("thallasium_spear", () -> new SpearItem(
				SpearTier.IRON,
				() -> ModItems.THALLASIUM_FORGED_PLATE,
				ModItemTier.THALLASIUM.getMaxUses(),
				ModItemTier.THALLASIUM.getEnchantability()
		).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.TERMINITE_SPEAR = ModItems.registerItem("terminite_spear", () -> new SpearItem(
				SpearTier.DIAMOND,
				() -> ModItems.TERMINITE_FORGED_PLATE,
				ModItemTier.TERMINITE.getMaxUses(),
				ModItemTier.TERMINITE.getEnchantability()
		).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.AETERNIUM_SPEAR = ModItems.registerItem("aeternium_spear", () -> new SpearItem(
				SpearTier.NETHERITE,
				() -> ModItems.AETERNIUM_FORGED_PLATE,
				ModItemTier.AETERNIUM.getMaxUses(),
				ModItemTier.AETERNIUM.getEnchantability()
		).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));

		ModItems.LEATHER_HANDLE_ATTACHMENT_SMITHING_TEMPLATE = ModItems.registerItem(
				"leather_handle_attachment_smithing_template",
				() -> new SmithingTemplateItem("leather_handle_attachment").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.TOOL_ASSEMBLY_SMITHING_TEMPLATE = ModItems.registerItem(
				"tool_assembly_smithing_template",
				() -> new SmithingTemplateItem("tool_assembly").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE = ModItems.registerItem(
				"handle_attachment_smithing_template",
				() -> new SmithingTemplateItem("handle_attachment").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.PLATE_UPGRADE_SMITHING_TEMPLATE = ModItems.registerItem(
				"plate_upgrade_smithing_template",
				() -> new SmithingTemplateItem("plate_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.THALLASIUM_UPGRADE_SMITHING_TEMPLATE = ModItems.registerItem(
				"thallasium_upgrade_smithing_template",
				() -> new SmithingTemplateItem("thallasium_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.TERMINITE_UPGRADE_SMITHING_TEMPLATE = ModItems.registerItem(
				"terminite_upgrade_smithing_template",
				() -> new SmithingTemplateItem("terminite_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.AETERNIUM_UPGRADE_SMITHING_TEMPLATE = ModItems.registerItem(
				"aeternium_upgrade_smithing_template",
				() -> new SmithingTemplateItem("aeternium_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.NETHERITE_UPGRADE_SMITHING_TEMPLATE = ModItems.registerItem(
				"netherite_upgrade_smithing_template",
				() -> new SmithingTemplateItem("netherite_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));

		ModItems.AETERNIUM_SPEAR_TIP = ModItems.registerItem("aeternium_spear_tip",
				() -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.THALLASIUM_SPEAR_TIP = ModItems.registerItem("thallasium_spear_tip",
				() -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		ModItems.TERMINITE_SPEAR_TIP = ModItems.registerItem("terminite_spear_tip",
				() -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	}
}
