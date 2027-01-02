// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.client;

import com.SaintAlfonzo.solraspberrypie.logic.Drinks;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The Liquid Diet Log (7), laid out like the Food Dictionary on Apple Pie's book: an overview (how many drinks of the
 * tag solraspberrypie:drinks were had, the last one, a count per drink type), the drinks had (the last 256, latest first)
 * and the drinks not had yet. Every count takes only drinks of the tag; one that left it stays listed. History only. Drink types are read from the item tags ({@link DrinkPages#type}); without
 * such tags the counts are left out. The book is as wide as the Diet Log ({@code [dietLog] extraWidth}).
 */
public class LiquidDietLogScreen extends Screen {
	/** Apple Pie's own texture, by reference: Raspberry Pie needs Apple Pie anyway. */
	private static final ResourceLocation BOOK = new ResourceLocation("solapplepie", "textures/gui/food_book.png");
	private static final Rectangle BOOK_PART = new Rectangle(0, 0, DietLogPages.BOOK_W, DietLogPages.BOOK_H);
	/** The paper's free width in the unstretched book, and the grid. */
	private static final int PAPER_W = 114, MAX_COLS = 8, ROWS = 6, STEP = 18, GRID_Y = 37;
	/** Size of the counts behind the drink types: smaller than the names, which get the room. */
	private static final float COUNT_SCALE = 0.75F;
	private static final int BLACK = 0x000000, SOFT = 0x555555, GREEN = 0x1E6B2A, LINE = 0x40000000;

	private record TypeCount(String name, int had, int all) {}

	private int left, top, extra, cols, page;
	private List<ItemStack> tasted = List.of();
	private int had, all;
	private List<TypeCount> types = List.of();
	private List<DrinkPages.Grid<ItemStack>> grids = List.of();
	private FlipButton back, forward;

	public LiquidDietLogScreen() {
		super(Component.translatable("item.solraspberrypie.liquid_diet_log"));
	}

	public static void open() {
		Minecraft.getInstance().setScreen(new LiquidDietLogScreen());
	}

	@Override
	protected void init() {
		extra = Math.max(0, Math.min(DietLogPages.extraWidth(), width - DietLogPages.BOOK_W - 8));
		left = (width - DietLogPages.BOOK_W - extra) / 2;
		top = (height - DietLogPages.BOOK_H) / 2;
		cols = Math.min(MAX_COLS, (PAPER_W + extra) / STEP);
		collect();
		back = addRenderableWidget(new FlipButton(width / 2 - 25 - FlipButton.W - extra / 2, top + 152, -1));
		forward = addRenderableWidget(new FlipButton(width / 2 + 25 + extra / 2, top + 152, 1));
		addRenderableWidget(new Button(width / 2 - 28, height / 2 + 98, 56, 20, Component.translatable("gui.done"), b -> onClose()));
		show(Math.min(page, grids.size()));
	}

	/** The lists of all pages, read once when the book opens. */
	private void collect() {
		List<Item> drunk = new ArrayList<>();
		if (ClientState.state != null) {
			for (ResourceLocation id : ClientState.state.drinks) {
				Item item = ForgeRegistries.ITEMS.getValue(id);
				if (item != null && item != Items.AIR) drunk.add(item);
			}
		}
		var tags = ForgeRegistries.ITEMS.tags();
		List<Item> known = tags == null ? List.of() : tags.getTag(Drinks.TAG).stream()
				.sorted(Comparator.<Item, String>comparing(i -> String.valueOf(ForgeRegistries.ITEMS.getKey(i).getNamespace()))
						.thenComparing(i -> stack(i).getHoverName().getString()))
				.toList();
		List<Item> missing = DrinkPages.missing(known, drunk);
		all = known.size();
		had = all - missing.size();
		tasted = drunk.stream().map(LiquidDietLogScreen::stack).toList();
		grids = DrinkPages.grids(tasted, missing.stream().map(LiquidDietLogScreen::stack).toList(), cols * ROWS);

		Set<Item> knownSet = new HashSet<>(known), drunkSet = new HashSet<>(drunk);
		Map<String, Set<Item>> byType = new TreeMap<>();
		if (tags != null) {
			tags.stream().forEach(tag -> {
				String type = DrinkPages.type(tag.getKey().location().getPath());
				if (type != null) tag.stream().filter(knownSet::contains).forEach(i -> byType.computeIfAbsent(type, k -> new HashSet<>()).add(i));
			});
		}
		types = byType.entrySet().stream().map(e -> new TypeCount(typeName(e.getKey()),
						(int) e.getValue().stream().filter(drunkSet::contains).count(), e.getValue().size()))
				.sorted(Comparator.comparing(TypeCount::name)).toList();
	}

	private static String typeName(String type) {
		String key = "solraspberrypie.liquid.type." + type;
		return I18n.exists(key) ? I18n.get(key) : DrinkPages.plainName(type);
	}

	/** The log remembers items, so the one entry of all potions gets a name of its own. */
	private static ItemStack stack(Item item) {
		ItemStack stack = new ItemStack(item);
		if (item == Items.POTION) {
			stack.setHoverName(Component.translatable("solraspberrypie.liquid.any_potion").withStyle(s -> s.withItalic(false)));
			stack.hideTooltipPart(ItemStack.TooltipPart.ADDITIONAL);
		}
		return stack;
	}

	private void show(int target) {
		page = target;
		back.visible = page > 0;
		forward.visible = page < grids.size();
	}

	/** Pauses the game in single player, like the Diet Log (plan_diet_books_r2.md A5). */
	@Override
	public boolean isPauseScreen() {
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double delta) {
		int target = page + (delta < 0 ? 1 : -1);
		if (delta == 0 || target < 0 || target > grids.size()) return super.mouseScrolled(x, y, delta);
		show(target);
		if (minecraft != null) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
		return true;
	}

	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partial) {
		renderBackground(pose);
		DietLogPages.drawBook(pose, BOOK, left, top, BOOK_PART, extra);
		ItemStack hovered = page == 0 ? drawOverview(pose, mouseX, mouseY) : drawGrid(pose, grids.get(page - 1), mouseX, mouseY);
		centered(pose, Component.literal(String.valueOf(page + 1)), top + 156, BLACK);
		super.render(pose, mouseX, mouseY, partial);
		if (hovered != null) renderTooltip(pose, hovered, mouseX, mouseY);
	}

	private void centered(PoseStack pose, Component text, int y, int color) {
		font.draw(pose, text, width / 2F - font.width(text) / 2F, y, color);
	}

	private void header(PoseStack pose, Component text) {
		centered(pose, text, top + 17, BLACK);
		int w = (DietLogPages.BOOK_W + extra) / 4;
		fill(pose, width / 2 - w, top + 30, width / 2 + w, top + 31, LINE);
	}

	/** Returns the drink under the mouse, or null. */
	private ItemStack drawOverview(PoseStack pose, int mouseX, int mouseY) {
		header(pose, title);
		int paper = PAPER_W + extra, x0 = width / 2 - paper / 2 + 4, w = paper - 8;
		centered(pose, Component.translatable("solraspberrypie.liquid.tasted_of", had, all), top + 37, SOFT);
		ItemStack hovered = null;
		int y = top + 49;
		if (tasted.isEmpty()) {
			centered(pose, Component.translatable("solraspberrypie.liquid.empty"), y + 4, SOFT);
		} else {
			ItemStack last = tasted.get(0);
			Component label = Component.translatable("solraspberrypie.liquid.last", last.getHoverName());
			int textW = Math.min(w - 19, font.width(label)), x = width / 2 - (textW + 19) / 2;
			itemRenderer.renderAndDecorateItem(last, x, y);
			DietLogPages.drawFitted(pose, font, label, x + 19, y + 4, textW, SOFT);
			if (over(mouseX, mouseY, x, y)) hovered = last;
		}
		if (types.isEmpty()) return hovered;
		y += 21;
		int typeCols = types.size() > 7 ? 2 : 1, rows = (types.size() + typeCols - 1) / typeCols;
		int colW = w / typeCols, rowH = Math.min(11, Math.max(6, (top + 150 - y) / rows));
		for (int i = 0; i < types.size(); i++) {
			TypeCount t = types.get(i);
			int x = x0 + (i / rows) * colW, ty = y + (i % rows) * rowH, tw = colW - (typeCols > 1 ? 6 : 0);
			String count = t.had + "/" + t.all;
			int countW = Mth.ceil(font.width(count) * COUNT_SCALE), color = t.had >= t.all ? GREEN : SOFT;
			DietLogPages.drawFitted(pose, font, Component.literal(t.name), x, ty, tw - countW - 3, color);
			DietLogPages.drawFitted(pose, font, Component.literal(count), x + tw - countW, ty, countW, color);
		}
		return hovered;
	}

	private ItemStack drawGrid(PoseStack pose, DrinkPages.Grid<ItemStack> grid, int mouseX, int mouseY) {
		header(pose, Component.translatable(grid.tasted() ? "solraspberrypie.liquid.tasted" : "solraspberrypie.liquid.missing",
				grid.tasted() ? had : all - had));
		ItemStack hovered = null;
		int x0 = width / 2 - cols * STEP / 2 + 1;
		for (int i = 0; i < grid.items().size(); i++) {
			int x = x0 + (i % cols) * STEP, y = top + GRID_Y + (i / cols) * STEP;
			itemRenderer.renderAndDecorateItem(grid.items().get(i), x, y);
			if (over(mouseX, mouseY, x, y)) hovered = grid.items().get(i);
		}
		return hovered;
	}

	private static boolean over(int mouseX, int mouseY, int x, int y) {
		return mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;
	}

	/** Apple Pie's page arrows (its button class is not public). */
	private final class FlipButton extends Button {
		static final int W = 23, H = 13;
		private final int direction;

		FlipButton(int x, int y, int direction) {
			super(x, y, W, H, Component.empty(), b -> show(page + direction));
			this.direction = direction;
		}

		@Override
		public void renderButton(PoseStack pose, int mouseX, int mouseY, float partial) {
			RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
			RenderSystem.setShaderTexture(0, BOOK);
			blit(pose, x, y, isHoveredOrFocused() ? W : 0, direction > 0 ? 192 : 205, W, H);
		}

		@Override
		public void playDownSound(SoundManager sounds) {
			sounds.play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
		}
	}
}
