// SPDX-License-Identifier: GPL-3.0-only
package yuushyatest;

import com.yuushya.modelling.gui.widget.StyledMultilineTextField;
import com.yuushya.modelling.gui.widget.StyledMultilineTextField.Whence;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/** The Text Block screen's text field: editing between styled runs, wrapping and cursor positions. */
public class TextFieldTest {
	static int failed;
	static List<Component> sent;

	static void eq(String what, Object want, Object got) {
		boolean ok = want.equals(got);
		if (!ok) failed++;
		System.out.println((ok ? "ok " : "FAIL ") + what + (ok ? "" : ": want " + want + ", got " + got));
	}

	static Component run(String text, Style style) {
		return Component.literal(text).setStyle(style);
	}

	/** Every character is 6 wide, bold ones 7. */
	static StyledMultilineTextField field(int width, Component... runs) {
		sent = null;
		StyledMultilineTextField f = new StyledMultilineTextField(new StringSplitter((c, s) -> s.isBold() ? 7 : 6), width, c -> sent = c);
		f.setValue(List.of(runs));
		return f;
	}

	static String runs(StyledMultilineTextField f) {
		List<String> out = new ArrayList<>();
		for (Component c : f.getComponents()) {
			Style s = c.getStyle();
			out.add(c.getString().replace("\n", "/") + (s.isBold() ? "*" : "") + (s.getColor() == null ? "" : "#" + s.getColor().getValue()));
		}
		return String.join("|", out);
	}

	static String lines(StyledMultilineTextField f) {
		List<String> out = new ArrayList<>();
		f.iterateLines().forEach(v -> out.add(f.getPlainText().substring(v.beginIndex(), v.endIndex())));
		return String.join("|", out);
	}

	static void select(StyledMultilineTextField f, int from, int to) {
		f.setSelecting(false);
		f.seekCursor(Whence.ABSOLUTE, from);
		f.setSelecting(true);
		f.seekCursor(Whence.ABSOLUTE, to);
		f.setSelecting(false);
	}

	public static void main(String[] args) {
		Style red = Style.EMPTY.withColor(5), bold = Style.EMPTY.withBold(true);

		StyledMultilineTextField f = field(600, run("ab", red), run("cd", bold));
		eq("setValue does not report an edit", true, sent == null);
		f.seekCursor(Whence.ABSOLUTE, 2);
		f.insertText("X");
		eq("typing between runs stays there and continues the left run", "abX#5|cd*", runs(f));
		eq("cursor after the typed text", 3, f.cursor());
		eq("edit reported", true, sent != null && sent.size() == 2);
		f.seekCursor(Whence.ABSOLUTE, 0);
		f.insertText("Y");
		eq("typing at the start", "YabX#5|cd*", runs(f));
		select(f, 3, 5);
		f.insertText("");
		eq("deleting across runs", "Yab#5|d*", runs(f));
		f.seekCursor(Whence.END, 0);
		f.insertText("\n");
		eq("newline keeps the run's style", "Yab#5|d/*", runs(f));
		eq("a trailing newline opens a line", "Yabd|", lines(f));
		eq("cursor is on the new line", 1, f.getLineAtCursor());

		f = field(600, run("abcd", red));
		select(f, 1, 3);
		f.applyStyleToSelection(s -> s.withBold(true));
		eq("style change keeps the color", "a#5|bc*#5|d#5", runs(f));
		eq("selection kept", "bc", f.getSelectedText());
		f.applyStyleToSelection(s -> s.withBold(null));
		eq("equal runs merge again", "abcd#5", runs(f));
		select(f, 0, 4);
		f.insertText("");
		eq("deleting everything is reported as an empty text", true, sent != null && sent.isEmpty());
		eq("empty text has one line", 1, f.getLineCount());
		f.insertText("z");
		eq("typing into an empty text", "z", runs(f));

		f = field(27, run("aaaa", bold));
		eq("bold text wraps at its own width", "aaa|a", lines(f));
		f = field(27, run("aaaa", Style.EMPTY));
		eq("plain text of the same length does not", "aaaa", lines(f));
		f = field(30, run("aaa bbb", Style.EMPTY), run("\n\nc", red));
		eq("wrap at a space, then newlines", "aaa|bbb||c", lines(f));
		for (int i = 0; i <= f.getPlainText().length(); i++) {
			f.seekCursor(Whence.ABSOLUTE, i);
			if (f.getLineAtCursor() < 0) eq("cursor " + i + " is on a line", true, false);
		}
		for (String s : new String[] {"aaaaa ", "aaaaa  ", "aaaaa \n", " ", "\n", "aaaaaaaaaaaa", "a  \n b"}) {
			f = field(30, run(s, Style.EMPTY));
			boolean ok = true;
			for (int i = 0; i <= s.length(); i++) {
				f.seekCursor(Whence.ABSOLUTE, i);
				ok &= f.getLineAtCursor() >= 0;
			}
			eq("every cursor position has a line: '" + s.replace("\n", "/") + "'", true, ok);
		}
		f = field(600, run("aa", bold), run("bb", Style.EMPTY));
		f.seekCursorToPoint(14.5, 0);
		eq("click after two bold characters", 2, f.cursor());
		f = field(600, run("one two", Style.EMPTY));
		eq("previous word from the end", 4, f.getPreviousWord().beginIndex());
		f.setCharacterLimit(8);
		f.insertText("xyz");
		eq("character limit", "one twox", runs(f));
		// mod-integration #114: a color picked with nothing selected styles the next typed text, which the run continues.
		f = field(600, run("ab", red));
		f.applyStyleToNextText(s -> s.withColor(7));
		eq("a pick with nothing selected changes no text", "ab#5", runs(f));
		f.insertText("X");
		f.insertText("Y");
		eq("the next typed text takes the picked color, the run continues it", "ab#5|XY#7", runs(f));
		f.applyStyleToNextText(s -> s.withColor(9));
		f.setValue(List.of(run("cd", Style.EMPTY)));
		f.insertText("Z");
		eq("switching the text drops a waiting pick", "cdZ", runs(f));
		System.out.println(failed == 0 ? "ALL OK" : failed + " FAILED");
	}
}
