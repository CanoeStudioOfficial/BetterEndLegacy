package mod.beethoven92.betterendforge.common.integration;

import java.lang.reflect.Method;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.block.material.WoodenMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.event.RegistryEvent;

/**
 * 通过反射调用 RetroFuture 专属内容类，确保未安装 RetroFuture 时不会触发这些类的加载/校验。
 */
public final class RetroFutureBridge
{
	private RetroFutureBridge()
	{
	}

	private static void invoke(String className, String methodName, Class<?>[] parameterTypes, Object... args)
	{
		if (!RetroCompat.isLoaded())
		{
			return;
		}
		try
		{
			Class<?> cls = Class.forName(className);
			Method method = cls.getMethod(methodName, parameterTypes);
			method.invoke(null, args);
		}
		catch (Throwable throwable)
		{
			BetterEnd.LOGGER.warn("Failed to invoke RetroFuture integration {}.{}", className, methodName, throwable);
		}
	}

	public static void registerRetroItems()
	{
		invoke("mod.beethoven92.betterendforge.common.integration.RetroFutureItemsContent", "register", new Class<?>[0]);
	}

	public static void registerWoodContent(WoodenMaterial material)
	{
		invoke("mod.beethoven92.betterendforge.common.integration.RetroFutureWoodContent", "register",
				new Class<?>[] { WoodenMaterial.class }, material);
	}

	public static void registerHighVersionTileEntities()
	{
		invoke("mod.beethoven92.betterendforge.common.integration.RetroFutureTileContent", "registerTileEntities", new Class<?>[0]);
	}

	public static void registerShelfRenderer()
	{
		invoke("mod.beethoven92.betterendforge.common.integration.RetroFutureClientContent", "registerShelfRenderer", new Class<?>[0]);
	}

	public static void registerBoats(RegistryEvent.Register<Item> event)
	{
		invoke("mod.beethoven92.betterendforge.common.integration.RetroFutureBoatContent", "registerBoats",
				new Class<?>[] { RegistryEvent.Register.class }, event);
	}

	public static void registerBoatRecipes(RegistryEvent.Register<IRecipe> event)
	{
		invoke("mod.beethoven92.betterendforge.common.integration.RetroFutureBoatContent", "registerRecipes",
				new Class<?>[] { RegistryEvent.Register.class }, event);
	}

	public static void registerSmithing()
	{
		invoke("mod.beethoven92.betterendforge.common.init.ModSmithing", "registerTransforms", new Class<?>[0]);
	}

	public static void registerArmorTrims()
	{
		invoke("mod.beethoven92.betterendforge.common.init.RetroFutureArmorCompat", "register", new Class<?>[0]);
	}

	public static void registerRetroRecipes()
	{
		invoke("mod.beethoven92.betterendforge.common.init.RetroFutureRecipes", "register", new Class<?>[0]);
	}
}
