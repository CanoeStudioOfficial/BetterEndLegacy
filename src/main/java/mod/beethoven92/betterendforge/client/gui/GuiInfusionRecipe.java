package mod.beethoven92.betterendforge.client.gui;

import mod.beethoven92.betterendforge.common.recipes.InfusionRecipe;
import mod.beethoven92.betterendforge.data.InfusionRecipes;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class GuiInfusionRecipe extends GuiScreen {
	private static final int PANEL_WIDTH = 330;
	private static final int PANEL_HEIGHT = 194;
	private static final int MARGIN = 8;
	private static final int HEADER_HEIGHT = 20;
	private static final int LIST_WIDTH = 118;
	private static final int ROW_HEIGHT = 20;
	private static final int ROWS_PER_PAGE = 6;
	private static final int RING_RADIUS = 52;
	private static final int SLOT_SIZE = 18;
	private static final ResourceLocation COMPASS = new ResourceLocation("betterendforge", "textures/gui/infusion.png");

	private final List<InfusionRecipe> recipes = new ArrayList<>();
	private InfusionRecipe selected;
	private int listPage;
	private int leftPos;
	private int topPos;
	private final List<SlotInfo> slots = new ArrayList<>();

	private static class SlotInfo {
		final int x;
		final int y;
		final ItemStack stack;

		SlotInfo(int x, int y, ItemStack stack) {
			this.x = x;
			this.y = y;
			this.stack = stack;
		}
	}

	public GuiInfusionRecipe() {
		List<InfusionRecipe> all = InfusionRecipes.getRecipes();
		if (all != null) {
			recipes.addAll(all);
			Collections.sort(recipes, new Comparator<InfusionRecipe>() {
				@Override
				public int compare(InfusionRecipe a, InfusionRecipe b) {
					String na = a.output == null ? "" : a.output.getDisplayName();
					String nb = b.output == null ? "" : b.output.getDisplayName();
					return na.compareToIgnoreCase(nb);
				}
			});
			if (!recipes.isEmpty()) {
				selected = recipes.get(0);
			}
		}
	}

	@Override
	public void initGui() {
		buttonList.clear();
		leftPos = (width - PANEL_WIDTH) / 2;
		topPos = (height - PANEL_HEIGHT) / 2;
		slots.clear();

		buttonList.add(new GuiButton(0, leftPos + PANEL_WIDTH - 24, topPos + 4, 18, 16, "x"));

		int start = listPage * ROWS_PER_PAGE;
		int end = Math.min(start + ROWS_PER_PAGE, recipes.size());
		for (int i = start; i < end; i++) {
			InfusionRecipe recipe = recipes.get(i);
			String name = recipe.output == null ? "?" : recipe.output.getDisplayName();
			if (name.length() > 16) {
				name = name.substring(0, 15) + ".";
			}
			GuiButton button = new GuiButton(10 + (i - start), leftPos + MARGIN, topPos + HEADER_HEIGHT + (i - start) * ROW_HEIGHT, LIST_WIDTH, 18, name);
			button.enabled = recipe != selected;
			buttonList.add(button);
		}

		int maxPage = Math.max(0, (recipes.size() - 1) / ROWS_PER_PAGE);
		if (maxPage > 0) {
			GuiButton prev = new GuiButton(1, leftPos + MARGIN, topPos + PANEL_HEIGHT - 22, 24, 18, "<");
			GuiButton next = new GuiButton(2, leftPos + MARGIN + LIST_WIDTH - 24, topPos + PANEL_HEIGHT - 22, 24, 18, ">");
			prev.enabled = listPage > 0;
			next.enabled = listPage < maxPage;
			buttonList.add(prev);
			buttonList.add(next);
		}
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		if (button.id == 0) {
			mc.displayGuiScreen(null);
			return;
		}
		if (button.id == 1) {
			if (listPage > 0) {
				listPage--;
				initGui();
			}
			return;
		}
		if (button.id == 2) {
			int maxPage = Math.max(0, (recipes.size() - 1) / ROWS_PER_PAGE);
			if (listPage < maxPage) {
				listPage++;
				initGui();
			}
			return;
		}
		if (button.id >= 10 && button.id < 10 + ROWS_PER_PAGE) {
			int index = listPage * ROWS_PER_PAGE + (button.id - 10);
			if (index >= 0 && index < recipes.size()) {
				selected = recipes.get(index);
				initGui();
			}
		}
	}

	private int ringCenterX() {
		return leftPos + MARGIN + LIST_WIDTH + MARGIN + RING_RADIUS + SLOT_SIZE / 2;
	}

	private int ringCenterY() {
		return topPos + HEADER_HEIGHT + RING_RADIUS + SLOT_SIZE / 2;
	}

	private static int catalystX(int centerX, int index) {
		return centerX + (int) Math.round(RING_RADIUS * Math.sin(index * Math.PI / 4.0D));
	}

	private static int catalystY(int centerY, int index) {
		return centerY - (int) Math.round(RING_RADIUS * Math.cos(index * Math.PI / 4.0D));
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		int right = leftPos + PANEL_WIDTH;
		int bottom = topPos + PANEL_HEIGHT;
		drawRect(leftPos - 4, topPos - 4, right + 4, bottom + 4, 0xFF5A2A1C);
		drawRect(leftPos - 3, topPos - 3, right + 3, bottom + 3, 0xFF7F3C28);
		drawRect(leftPos, topPos, right, bottom, 0xFFFFF9EC);
		int gutter = leftPos + MARGIN + LIST_WIDTH + MARGIN / 2;
		drawRect(gutter - 1, topPos + 2, gutter + 1, bottom - 2, 0xFFEFE2C4);
		drawString(fontRenderer, I18n.format("tile.betterendforge.infusion_pedestal.name"), leftPos + MARGIN, topPos + 6, 0xFF404040);

		super.drawScreen(mouseX, mouseY, partialTicks);

		if (selected == null) {
			drawString(fontRenderer, I18n.format("gui.betterendforge.infusion.no_recipes"), gutter + 10, topPos + HEADER_HEIGHT + 6, 0xFF8A7A5C);
			return;
		}

		int centerX = ringCenterX();
		int centerY = ringCenterY();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		mc.getTextureManager().bindTexture(COMPASS);
		drawTexturedModalRect(centerX - 42, centerY - 42, 0, 0, 84, 84);

		RenderHelper.enableGUIStandardItemLighting();
		drawSlot(centerX - 9, centerY - 9, firstStack(selected.input));
		for (int i = 0; i < 8; i++) {
			drawSlot(catalystX(centerX, i) - 9, catalystY(centerY, i) - 9, firstStack(selected.catalysts[i]));
		}
		drawSlot(centerX + 70, centerY - 9, selected.output);
		RenderHelper.disableStandardItemLighting();

		drawString(fontRenderer, selected.output == null ? "?" : selected.output.getDisplayName(), centerX + 60, centerY + 18, 0xFF404040);

		for (SlotInfo slot : slots) {
			if (mouseX >= slot.x && mouseX < slot.x + 16 && mouseY >= slot.y && mouseY < slot.y + 16 && !slot.stack.isEmpty()) {
				drawHoveringText(getItemToolTip(slot.stack), mouseX, mouseY);
				break;
			}
		}
	}

	private ItemStack firstStack(Ingredient ingredient) {
		if (ingredient == null || ingredient == Ingredient.EMPTY) {
			return ItemStack.EMPTY;
		}
		ItemStack[] stacks = ingredient.getMatchingStacks();
		return stacks != null && stacks.length > 0 ? stacks[0] : ItemStack.EMPTY;
	}

	private void drawSlot(int x, int y, ItemStack stack) {
		drawRect(x, y, x + 16, y + 16, 0xFF8B8B8B);
		drawRect(x + 1, y + 1, x + 15, y + 15, 0xFF373737);
		drawRect(x + 2, y + 2, x + 14, y + 14, 0xFF8B8B8B);
		if (stack != null && !stack.isEmpty()) {
			mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
			mc.getRenderItem().renderItemOverlayIntoGUI(fontRenderer, stack, x, y, null);
			slots.add(new SlotInfo(x, y, stack));
		}
	}
}
