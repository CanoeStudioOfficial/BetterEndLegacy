package mod.beethoven92.betterendforge.client.gui;

import mod.beethoven92.betterendforge.client.ClientOptions;
import mod.beethoven92.betterendforge.common.world.generator.GeneratorOptions;
import mod.beethoven92.betterendforge.config.Configs;
import mod.beethoven92.betterendforge.config.jsons.JsonPathConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GuiBetterEndConfig extends GuiScreen {
	private static final int OPTIONS_PER_PAGE = 8;
	private final GuiScreen parentScreen;
	private final List<Option> options = new ArrayList<>();
	private int page = 0;

	private interface Option {
		String getLabel();
		String getValue();
		void toggle();
	}

	private static class BooleanOption implements Option {
		private final String label;
		private final JsonPathConfig config;
		private final String category;
		private final String key;
		private final boolean root;
		private final Runnable onChange;

		BooleanOption(String label, JsonPathConfig config, String category, String key, boolean root, Runnable onChange) {
			this.label = label;
			this.config = config;
			this.category = category;
			this.key = key;
			this.root = root;
			this.onChange = onChange;
		}

		private boolean get() {
			return root ? config.getBooleanRoot(key, false) : config.getBoolean(category, key, false);
		}

		@Override
		public String getLabel() {
			return label;
		}

		@Override
		public String getValue() {
			return get() ? "ON" : "OFF";
		}

		@Override
		public void toggle() {
			boolean value = !get();
			if (root) {
				config.setBooleanRoot(key, value);
			} else {
				config.setBoolean(category, key, value);
			}
			if (onChange != null) {
				onChange.run();
			}
		}
	}

	private static class IntOption implements Option {
		private final String label;
		private final JsonPathConfig config;
		private final String category;
		private final String key;
		private final int[] values;
		private final Runnable onChange;

		IntOption(String label, JsonPathConfig config, String category, String key, int[] values, Runnable onChange) {
			this.label = label;
			this.config = config;
			this.category = category;
			this.key = key;
			this.values = values;
			this.onChange = onChange;
		}

		private int get() {
			return config.getInt(category, key, values[0]);
		}

		@Override
		public String getLabel() {
			return label;
		}

		@Override
		public String getValue() {
			return Integer.toString(get());
		}

		@Override
		public void toggle() {
			int current = get();
			int next = values[0];
			for (int i = 0; i < values.length; i++) {
				if (values[i] == current) {
					next = values[(i + 1) % values.length];
					break;
				}
			}
			config.setInt(category, key, next);
			if (onChange != null) {
				onChange.run();
			}
		}
	}

	private static class ClientBooleanOption implements Option {
		private final String label;
		private final String key;
		private final java.util.function.Consumer<Boolean> setter;
		private final java.util.function.BooleanSupplier getter;

		ClientBooleanOption(String label, String key, java.util.function.BooleanSupplier getter, java.util.function.Consumer<Boolean> setter) {
			this.label = label;
			this.key = key;
			this.getter = getter;
			this.setter = setter;
		}

		@Override
		public String getLabel() {
			return label;
		}

		@Override
		public String getValue() {
			return getter.getAsBoolean() ? "ON" : "OFF";
		}

		@Override
		public void toggle() {
			boolean value = !getter.getAsBoolean();
			Configs.CLIENT_CONFIG.setBooleanRoot(key, value);
			setter.accept(value);
			Configs.CLIENT_CONFIG.saveChanges();
		}
	}

	public GuiBetterEndConfig(GuiScreen parentScreen) {
		this.parentScreen = parentScreen;
		buildOptions();
	}

	private void buildOptions() {
		JsonPathConfig gen = Configs.GENERATOR_CONFIG;
		Runnable reloadGenerator = new Runnable() {
			@Override
			public void run() {
				Configs.GENERATOR_CONFIG.saveChanges();
				GeneratorOptions.init();
			}
		};

		options.add(new BooleanOption("Dragon fights", gen, "", "hasDragonFights", true, reloadGenerator));
		options.add(new BooleanOption("Vanilla End integration", gen, "customGenerator", "vanillaEndIntegration", false, reloadGenerator));
		options.add(new BooleanOption("New End generator", gen, "customGenerator", "newGenerator", false, reloadGenerator));
		options.add(new BooleanOption("Central island", gen, "customGenerator", "generateCentralIsland", false, reloadGenerator));
		options.add(new BooleanOption("No ring void", gen, "customGenerator", "noRingVoid", false, reloadGenerator));
		options.add(new BooleanOption("Outer leaves", gen, "customGenerator", "generateOuterLeaves", false, reloadGenerator));
		options.add(new BooleanOption("Obsidian pillars", gen, "spikes", "hasPillars", false, reloadGenerator));
		options.add(new BooleanOption("Obsidian platform", gen, "", "generateObsidianPlatform", true, reloadGenerator));
		options.add(new BooleanOption("Vanilla End portal", gen, "portal", "hasPortal", false, reloadGenerator));
		options.add(new BooleanOption("Custom chorus plant", gen, "chorusPlant", "changeChorusPlant", false, reloadGenerator));
		options.add(new BooleanOption("Remove vanilla chorus", gen, "chorusPlant", "removeChorusFromVanillaBiomes", false, reloadGenerator));
		options.add(new BooleanOption("Change spawn", gen, "spawn", "changeSpawn", false, reloadGenerator));
		options.add(new BooleanOption("Swap overworld with End", gen, "", "swapOverworldToEnd", true, reloadGenerator));
		options.add(new BooleanOption("Give guide book", gen, "", "giveGuideBook", true, reloadGenerator));
		options.add(new BooleanOption("Reduce enderman spawn", gen, "", "reduceEndermanSpawn", true, reloadGenerator));

		options.add(new IntOption("Biome size land", gen, "biomeMap", "biomeSizeLand", new int[] { 64, 128, 256, 512, 1024 }, reloadGenerator));
		options.add(new IntOption("Biome size void", gen, "biomeMap", "biomeSizeVoid", new int[] { 64, 128, 256, 512, 1024 }, reloadGenerator));
		options.add(new IntOption("Biome size caves", gen, "biomeMap", "biomeSizeCaves", new int[] { 16, 32, 64, 128 }, reloadGenerator));
		options.add(new IntOption("Void ring size", gen, "customGenerator", "voidRingSize", new int[] { 500, 750, 1000, 1500, 2000 }, reloadGenerator));
		options.add(new IntOption("End city fail chance", gen, "customGenerator", "endCityFailChance", new int[] { 0, 1, 2, 3, 4, 5 }, reloadGenerator));

		options.add(new ClientBooleanOption("Custom sky", "customSky", ClientOptions::isCustomSky, ClientOptions::setCustomSky));
		options.add(new ClientBooleanOption("Fog density", "useFogDensity", ClientOptions::useFogDensity, ClientOptions::setUseFogDensity));
		options.add(new ClientBooleanOption("Blend biome music", "blendBiomeMusic", ClientOptions::blendBiomeMusic, ClientOptions::setBlendBiomeMusic));
		options.add(new ClientBooleanOption("Sulfur water color", "sulfurWaterColor", ClientOptions::useSulfurWaterColor, ClientOptions::setSulfurWaterColor));
	}

	@Override
	public void initGui() {
		buttonList.clear();
		int centerX = width / 2;
		int top = Math.max(32, height / 2 - 100);
		int start = page * OPTIONS_PER_PAGE;
		int end = Math.min(start + OPTIONS_PER_PAGE, options.size());
		for (int i = start; i < end; i++) {
			Option option = options.get(i);
			buttonList.add(new GuiButton(10 + (i - start), centerX - 130, top + (i - start) * 22, 260, 20, option.getLabel() + ": " + option.getValue()));
		}
		int maxPage = Math.max(0, (options.size() - 1) / OPTIONS_PER_PAGE);
		if (maxPage > 0) {
			GuiButton prev = new GuiButton(1, centerX - 130, top + OPTIONS_PER_PAGE * 22 + 4, 50, 20, "<");
			GuiButton next = new GuiButton(2, centerX + 80, top + OPTIONS_PER_PAGE * 22 + 4, 50, 20, ">");
			prev.enabled = page > 0;
			next.enabled = page < maxPage;
			buttonList.add(prev);
			buttonList.add(next);
		}
		buttonList.add(new GuiButton(0, centerX - 50, top + OPTIONS_PER_PAGE * 22 + 28, 100, 20, "Done"));
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		if (button.id == 0) {
			Configs.GENERATOR_CONFIG.saveChanges();
			Configs.CLIENT_CONFIG.saveChanges();
			mc.displayGuiScreen(parentScreen);
			return;
		}
		if (button.id == 1) {
			if (page > 0) {
				page--;
				initGui();
			}
			return;
		}
		if (button.id == 2) {
			int maxPage = Math.max(0, (options.size() - 1) / OPTIONS_PER_PAGE);
			if (page < maxPage) {
				page++;
				initGui();
			}
			return;
		}
		if (button.id >= 10 && button.id < 10 + OPTIONS_PER_PAGE) {
			int index = page * OPTIONS_PER_PAGE + (button.id - 10);
			if (index >= 0 && index < options.size()) {
				options.get(index).toggle();
				initGui();
			}
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		drawCenteredString(fontRenderer, "BetterEnd Configuration", width / 2, 12, 0xFFFFFF);
		super.drawScreen(mouseX, mouseY, partialTicks);
		drawCenteredString(fontRenderer, "Some world generation changes apply to new worlds or reloads.", width / 2, height - 18, 0xA0A0A0);
	}
}
