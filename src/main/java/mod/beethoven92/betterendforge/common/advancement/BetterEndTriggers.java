package mod.beethoven92.betterendforge.common.advancement;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.ICriterionTrigger;
import net.minecraft.advancements.PlayerAdvancements;
import net.minecraft.advancements.critereon.AbstractCriterionInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

import java.util.Map;
import java.util.Set;

public final class BetterEndTriggers {
	public static final SimpleTrigger PORTAL_ON = CriteriaTriggers.register(new SimpleTrigger("portal_on"));
	public static final SimpleTrigger PORTAL_TRAVEL = CriteriaTriggers.register(new SimpleTrigger("portal_travel"));
	public static final SimpleTrigger INFUSION_FINISHED = CriteriaTriggers.register(new SimpleTrigger("infusion_finished"));

	private BetterEndTriggers() {
	}

	public static void register() {
		// Class initialization registers the triggers.
	}

	public static class SimpleTrigger implements ICriterionTrigger<SimpleTrigger.Instance> {
		private final ResourceLocation id;
		private final Map<PlayerAdvancements, Listeners> listeners = Maps.newHashMap();

		public SimpleTrigger(String path) {
			this.id = new ResourceLocation("betterendforge", path);
		}

		@Override
		public ResourceLocation getId() {
			return id;
		}

		@Override
		public void addListener(PlayerAdvancements playerAdvancementsIn, ICriterionTrigger.Listener<SimpleTrigger.Instance> listener) {
			Listeners triggerListeners = listeners.get(playerAdvancementsIn);
			if (triggerListeners == null) {
				triggerListeners = new Listeners(playerAdvancementsIn);
				listeners.put(playerAdvancementsIn, triggerListeners);
			}
			triggerListeners.add(listener);
		}

		@Override
		public void removeListener(PlayerAdvancements playerAdvancementsIn, ICriterionTrigger.Listener<SimpleTrigger.Instance> listener) {
			Listeners triggerListeners = listeners.get(playerAdvancementsIn);
			if (triggerListeners != null) {
				triggerListeners.remove(listener);
				if (triggerListeners.isEmpty()) {
					listeners.remove(playerAdvancementsIn);
				}
			}
		}

		@Override
		public void removeAllListeners(PlayerAdvancements playerAdvancementsIn) {
			listeners.remove(playerAdvancementsIn);
		}

		@Override
		public SimpleTrigger.Instance deserializeInstance(JsonObject json, JsonDeserializationContext context) {
			return new SimpleTrigger.Instance(id);
		}

		public void trigger(EntityPlayerMP player) {
			Listeners triggerListeners = listeners.get(player.getAdvancements());
			if (triggerListeners != null) {
				triggerListeners.trigger();
			}
		}

		public static class Instance extends AbstractCriterionInstance {
			public Instance(ResourceLocation id) {
				super(id);
			}
		}

		static class Listeners {
			private final PlayerAdvancements playerAdvancements;
			private final Set<ICriterionTrigger.Listener<SimpleTrigger.Instance>> listeners = Sets.newHashSet();

			public Listeners(PlayerAdvancements playerAdvancementsIn) {
				this.playerAdvancements = playerAdvancementsIn;
			}

			public boolean isEmpty() {
				return listeners.isEmpty();
			}

			public void add(ICriterionTrigger.Listener<SimpleTrigger.Instance> listener) {
				listeners.add(listener);
			}

			public void remove(ICriterionTrigger.Listener<SimpleTrigger.Instance> listener) {
				listeners.remove(listener);
			}

			public void trigger() {
				for (ICriterionTrigger.Listener<SimpleTrigger.Instance> listener : Lists.newArrayList(listeners)) {
					listener.grantCriterion(playerAdvancements);
				}
			}
		}
	}
}
