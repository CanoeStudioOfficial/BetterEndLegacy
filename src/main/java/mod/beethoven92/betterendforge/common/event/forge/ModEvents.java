package mod.beethoven92.betterendforge.common.event.forge;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModAttributes;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AbstractAttributeMap;
import net.minecraftforge.event.entity.EntityEvent.EntityConstructing;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = BetterEnd.MOD_ID)
public class ModEvents {

	@SubscribeEvent
	public static void onEntityConstructing(EntityConstructing event) {
		if (event.getEntity() instanceof EntityLivingBase) {
			registerBlindnessResistance((EntityLivingBase) event.getEntity());
		}
	}

	@SubscribeEvent
	public static void onLivingUpdate(LivingUpdateEvent event) {
		registerBlindnessResistance(event.getEntityLiving());
	}

	private static void registerBlindnessResistance(EntityLivingBase entity) {
		AbstractAttributeMap map = entity.getAttributeMap();
		if (map.getAttributeInstance(ModAttributes.BLINDNESS_RESISTANCE) == null) {
			map.registerAttribute(ModAttributes.BLINDNESS_RESISTANCE);
		}
	}
}
