// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.client.book.BookContentsBuilder;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.ClientBookRegistry;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.gui.GuiBookEntry;
import vazkii.patchouli.client.book.page.abstr.PageWithText;
import vazkii.patchouli.client.book.text.BookTextParser;
import vazkii.patchouli.client.book.text.TextLayouter;
import vazkii.patchouli.client.book.text.Word;
import vazkii.patchouli.common.base.PatchouliConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * One tip of the Book of Tips ({@code creativecompat:tip}, written by tools/gen_tip_book.py). The entry's shown tips share
 * pages: as many whole tips as fit, each with its bullet, so none runs over a page break. The first tip of a page draws them
 * all; the others answer that they are locked, which leaves them out of {@link BookEntry#getPages()}.
 *
 * <p>In the "Beside tooltips" chapter an item of the list may instead carry {@code beside}, {@code kind:id} of an item,
 * effect or enchantment: its text is then that thing's tooltip or description as the game gives it now, under the
 * feature's tips.
 *
 * <p>The game decides this and not the generator, since the flags hide some tips and key names have any length. It is done
 * once per load of the book, at the first look at the entry's pages.
 */
public final class TipPage extends PageWithText {
	private static final int FIRST_LINE = 12;	// below the heading
	// Patchouli's own page height lets the last line touch the border of the page
	private static final int BOTTOM = GuiBook.PAGE_HEIGHT - GuiBook.TEXT_LINE_HEIGHT;
	private static final String BULLET = "$(li)";

	// from the JSON, beside Patchouli's flag and text; the topic stands above the tips it covers, "" for none
	String title = "";
	String topic = "";
	// "item:ns:path", "effect:ns:path" or "enchantment:ns:path"; "" for a tip
	String beside = "";

	private static transient TipPage lastBuilt;
	private transient List<TipPage> tips;	// of the entry, all in one list
	private transient String tip;
	private transient boolean packed;
	private transient boolean leads;

	static void register() {
		ClientBookRegistry.INSTANCE.pageTypes.put(new ResourceLocation(CreativeCompat.NS, "tip"), TipPage.class);
	}

	@Override
	public void build(BookEntry entry, BookContentsBuilder builder, int pageNum) {
		super.build(entry, builder, pageNum);
		tips = lastBuilt != null && lastBuilt.entry == entry ? lastBuilt.tips : new ArrayList<>();
		tips.add(this);
		tip = beside.isEmpty() ? text.asString() : TipBeside.text(beside);
		lastBuilt = this;
	}

	@Override
	public boolean isPageUnlocked() {
		if (!packed) pack(new GuiBookEntry(book, entry));
		return leads;
	}

	private void pack(GuiBook gui) {
		TipPage page = null;
		String onPage = "";
		String topicNow = "";
		for (TipPage next : tips) {
			next.packed = true;
			String line = next.topic.isEmpty() || next.topic.equals(topicNow) ? next.tip : "$(br)" + next.heading() + next.tip;
			if (page != null && page.title.equals(next.title) && fits(gui, onPage + line)) {
				onPage += line;
			} else {
				page = next;
				page.leads = true;
				onPage = next.topic.isEmpty() ? next.tip : next.heading() + next.tip;
			}
			topicNow = next.topic;
			page.text = IVariable.wrap(onPage);
		}
	}

	private String heading() {
		return "$(l)" + topic + "$()";
	}

	/** Laid out as {@code BookTextRenderer} does it. */
	private boolean fits(GuiBook gui, String all) {
		int top = top(all);
		BookTextParser parser = new BookTextParser(gui, book, 0, top, GuiBook.PAGE_WIDTH, GuiBook.TEXT_LINE_HEIGHT,
				book.getFontStyle().withColor(TextColor.fromRgb(book.textColor)));
		TextLayouter layout = new TextLayouter(gui, 0, top, GuiBook.TEXT_LINE_HEIGHT, GuiBook.PAGE_WIDTH, PatchouliConfig.TextOverflowMode.OVERFLOW);
		layout.layout(Minecraft.getInstance().font, parser.parse(Component.literal(all)));
		int last = top;
		for (Word word : layout.getWords()) last = Math.max(last, word.y);
		return last + GuiBook.TEXT_LINE_HEIGHT <= BOTTOM;
	}

	/** A bullet starts a new line, so a text that begins with one starts a line higher. */
	private static int top(String all) {
		return all.startsWith(BULLET) ? FIRST_LINE - GuiBook.TEXT_LINE_HEIGHT : FIRST_LINE;
	}

	@Override
	public int getTextHeight() {
		return top(text.asString());
	}

	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		super.render(pose, mouseX, mouseY, partialTick);
		parent.drawCenteredStringNoShadow(pose, i18n(title), GuiBook.PAGE_WIDTH / 2, 0, book.headerColor);
	}
}
