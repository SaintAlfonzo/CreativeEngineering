// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecommon.CommonClientConfig;
import com.SaintAlfonzo.creativecommon.loadingtips.ClientTipReader;
import com.SaintAlfonzo.creativecommon.loadingtips.LoadingTips;
import com.SaintAlfonzo.creativecommon.loadingtips.Tip;
import com.SaintAlfonzo.creativecompat.CreativeCompat;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import vazkii.patchouli.api.PatchouliAPI;
import vazkii.patchouli.client.book.BookCategory;
import vazkii.patchouli.client.book.BookContents;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.gui.GuiBookCategory;
import vazkii.patchouli.client.book.gui.GuiBookEntry;
import vazkii.patchouli.client.book.gui.GuiBookLanding;
import vazkii.patchouli.common.book.Book;
import vazkii.patchouli.common.book.BookRegistry;

import java.util.HashMap;
import java.util.Map;

/**
 * The Book of Tips (TODO tooltips #29): the loading screen tips as a Patchouli book. Its {@code book.json} is in this jar's
 * data; tools/gen_tip_book.py writes its pages into the pack's {@code kubejs/assets/creativecompat/patchouli_books/}.
 *
 * <p>Every tip ({@link TipPage}) names a Patchouli flag: {@code tip_on_<id>} in the tip's family, {@code tip_off_<id>} under Disabled tips.
 * Both come from the loading screens' own check ({@link Tip}), so a tip about the Nether is in neither before the first
 * visit. Patchouli reads flags only while it loads a book, so a change loads the book again. An open book shows the
 * contents of its own load; it is opened again at the same place after every load, Patchouli's own ({@code /reload},
 * F3+T) included.
 */
public final class TipBook {
	private static final ResourceLocation ID = new ResourceLocation(CreativeCompat.NS, "book_of_tips");
	private static final int CHECK_TICKS = 20;

	private static Map<String, Boolean> flags = Map.of();
	private static int ticks;

	private TipBook() {}

	public static void register() {
		TipPage.register();
		// before Patchouli's first load of the session, which follows the first advancement packet
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> updateFlags());
		MinecraftForge.EVENT_BUS.addListener(TipBook::onTick);
	}

	private static void onTick(TickEvent.ClientTickEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (event.phase != TickEvent.Phase.END || mc.player == null) return;
		Book book = BookRegistry.INSTANCE.books.get(ID);
		if (book == null) return;
		GuiBook open = mc.screen instanceof GuiBook gui && gui.book == book ? gui : null;
		if (++ticks % CHECK_TICKS == 0 && updateFlags() && BookRegistry.INSTANCE.isLoaded()) {
			GuiBook last = open != null ? open : book.getContents().currentGui;
			book.reloadContents(false);
			book.reloadLocks(true);
			if (last != null) reopen(book, last, open != null);
		} else if (open != null && book.getContents().currentGui != open) {
			// every open page enters itself in the contents it belongs to: these are newer
			reopen(book, open, true);
		}
	}

	/** Sets the flags from the config, the player's visits and operator level; false when none changed. */
	private static boolean updateFlags() {
		Tip.Reader reader = ClientTipReader.get();
		boolean showDisabled = CommonClientConfig.TIP_BOOK.showDisabled.get();
		Map<String, Boolean> now = new HashMap<>();
		for (Tip tip : LoadingTips.tips()) {
			now.put("tip_on_" + tip.id(), tip.shows(reader));
			now.put("tip_off_" + tip.id(), showDisabled && tip.switchedOff(reader));
		}
		if (now.equals(flags)) return false;
		flags = now;
		now.forEach(PatchouliAPI.get()::setConfigFlag);
		return true;
	}

	/** The page {@code last} in the contents of the latest load, else its category, else the first page. */
	private static void reopen(Book book, GuiBook last, boolean show) {
		BookContents contents = book.getContents();
		BookCategory category = null;
		BookEntry entry = null;
		if (last instanceof GuiBookEntry page) {
			category = contents.categories.get(page.getEntry().getCategory().getId());
			entry = contents.entries.get(page.getEntry().getId());
		} else if (last instanceof GuiBookCategory) {
			String name = last.getTitle().getString();
			category = contents.categories.values().stream().filter(c -> c.getName().getString().equals(name)).findFirst().orElse(null);
		}
		contents.guiStack.clear();
		GuiBook gui = new GuiBookLanding(book);
		if (category != null) {
			contents.guiStack.push(gui);
			gui = new GuiBookCategory(book, category);
		}
		if (entry != null) {
			contents.guiStack.push(gui);
			gui = new GuiBookEntry(book, entry, Math.min(last.getSpread(), (entry.getPages().size() - 1) / 2));
		}
		contents.currentGui = gui;
		if (show) Minecraft.getInstance().setScreen(gui);
	}
}
