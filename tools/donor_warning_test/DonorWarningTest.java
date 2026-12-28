// SPDX-License-Identifier: GPL-3.0-only
import ce.shared.DonorJars;
import ce.shared.DonorWarning;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** The missing-donor chat line and its once-per-player rule (feature_writeup/agent_notes/missing-upstream-warning.md). */
public class DonorWarningTest {
	static int bad, total;

	static void check(boolean ok, String what) {
		total++;
		System.out.println((ok ? "ok " : "FAIL ") + what);
		if (!ok) bad++;
	}

	public static void main(String[] args) {
		DonorJars.Jar jar = new DonorJars.Jar("some-mod-1.0.jar", "00", DonorJars.Fetch.DIRECT, "https://example.invalid/some-mod-1.0.jar", "test");
		DonorWarning warning = new DonorWarning("message.test.donor_missing", "upstream", jar);

		Component line = warning.line("your game");
		check(line.getContents() instanceof TranslatableContents, "the line is translatable");
		TranslatableContents tc = (TranslatableContents) line.getContents();
		check("message.test.donor_missing".equals(tc.getKey()), "lang key");
		Object[] a = tc.getArgs();
		check(a.length == 4, "four arguments");
		check("your game".equals(a[0]) && "some-mod-1.0.jar".equals(a[1]) && "upstream".equals(a[2]), "where, file, folder");
		check(line.getStyle().getColor() != null && line.getStyle().getColor().equals(net.minecraft.network.chat.TextColor.fromLegacyFormat(ChatFormatting.YELLOW)), "line is yellow");
		Component link = (Component) a[3];
		check("https://example.invalid/some-mod-1.0.jar".equals(link.getString()), "link text is the address");
		check(link.getStyle().isUnderlined(), "link underlined");
		check(link.getStyle().getColor().equals(net.minecraft.network.chat.TextColor.fromLegacyFormat(ChatFormatting.AQUA)), "link aqua");
		ClickEvent click = link.getStyle().getClickEvent();
		check(click != null && click.getAction() == ClickEvent.Action.OPEN_URL && click.getValue().equals(jar.url()), "link opens the address");
		check(DonorWarning.line("message.test.donor_missing", "your game", "upstream", jar).equals(line), "static and instance builders agree");

		List<Component> sent = new ArrayList<>();
		UUID p1 = UUID.randomUUID(), p2 = UUID.randomUUID();
		check(warning.tell(p1, "the server", sent::add), "first tell sends");
		check(!warning.tell(p1, "the server", sent::add), "second tell for the same player does not");
		check(warning.tell(p2, "the server", sent::add), "another player gets it");
		check(sent.size() == 2, "two lines sent in all");
		warning.reset();
		check(warning.tell(p1, "your game", sent::add), "after reset the player is told again");
		check("the server".equals(DonorWarning.where(true)) && "your game".equals(DonorWarning.where(false)), "where()");

		System.out.println(bad == 0 ? "ALL " + total + " OK" : bad + " FAILED");
		if (bad != 0) System.exit(1);
	}
}
