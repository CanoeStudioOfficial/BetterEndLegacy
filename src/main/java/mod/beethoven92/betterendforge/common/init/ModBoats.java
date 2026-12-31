package mod.beethoven92.betterendforge.common.init;

import java.util.ArrayList;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.integration.RetroCompat;
import mod.beethoven92.betterendforge.common.integration.RetroFutureBridge;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;

/**
 * Boats and chest boats of every Better End wood, built on RetroFutureCore's boat API.
 * 未安装 RetroFuture 时整组跳过注册（对应高版本箱船/自定义船 API）。
 */
@Mod.EventBusSubscriber(modid = BetterEnd.MOD_ID)
public class ModBoats
{
	public static final ArrayList<Item> ITEMS = new ArrayList<>();

	private ModBoats()
	{
	}

	public static Item item(IForgeRegistry<Item> registry, String name, Item item)
	{
		item.setRegistryName(BetterEnd.MOD_ID, name);
		item.setTranslationKey(BetterEnd.MOD_ID + "." + name);
		item.setCreativeTab(ModCreativeTabs.CREATIVE_TAB);
		registry.register(item);
		ITEMS.add(item);
		return item;
	}

	@SubscribeEvent
	public static void registerBoats(RegistryEvent.Register<Item> evt)
	{
		if (RetroCompat.isLoaded())
		{
			RetroFutureBridge.registerBoats(evt);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void registerBoatRecipes(RegistryEvent.Register<IRecipe> evt)
	{
		if (RetroCompat.isLoaded())
		{
			RetroFutureBridge.registerBoatRecipes(evt);
		}
	}

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void registerBoatModels(ModelRegistryEvent event)
	{
		for (Item item : ITEMS)
		{
			ModelResourceLocation loc = new ModelResourceLocation(item.getRegistryName(), "inventory");
			ModelLoader.setCustomModelResourceLocation(item, 0, loc);
		}
	}
}
