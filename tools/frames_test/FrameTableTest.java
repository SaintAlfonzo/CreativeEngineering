// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativeframes.FramesSwitches;
import com.SaintAlfonzo.creativeframes.table.FrameTable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The block table of Creative Frames against the numbers of the plan, and the mixin switch reader. */
public class FrameTableTest {
	static int ok, failed;

	static void check(String what, Object want, Object got) {
		if (want.equals(got)) ok++;
		else {
			failed++;
			System.out.println("FAIL " + what + ": want " + want + ", got " + got);
		}
	}

	public static void main(String[] args) {
		FrameTable t = FrameTable.get();
		check("rows", 182, t.rows().size());
		check("shown", 179L, t.rows().stream().filter(FrameTable.Row::shown).count());
		check("doubles", 35L, t.rows().stream().filter(r -> r.kind().equals("double")).count());
		check("old ids", 32, t.converts().size());
		check("hidden items", 35, t.hidden().size());
		check("siblings", 11L, t.rows().stream().mapToLong(r -> r.siblings().size()).sum());
		check("new ids", 24L, t.rows().stream().filter(r -> r.id().startsWith("creativeframes:") && !r.id().endsWith("horizontal_layer")).count());
		check("empty ones draw the framed model", 13L, t.rows().stream().filter(r -> "framed".equals(r.empty())).count());
		check("cube", "copycats:copycat_block", t.converts().get("framedblocks:framed_cube"));
		check("iron door goes the other way", "framedblocks:framed_iron_door", t.converts().get("copycats:copycat_iron_door"));
		check("gate", "creativeframes:short_framed_door", t.converts().get("framedblocks:framed_gate_door"));
		check("wall torch is never converted", false, t.converts().containsKey("framedblocks:framed_wall_torch"));
		Set<String> ends = new HashSet<>(t.converts().values());
		check("no conversion chain", true, ends.stream().noneMatch(t.converts()::containsKey));
		check("layer item places the layer", "copycats:copycat_layer",
				t.rows().stream().filter(r -> r.id().equals("creativeframes:horizontal_layer")).findFirst().orElseThrow().block());
		check("nothing shown is hidden", true, t.rows().stream().filter(FrameTable.Row::shown).noneMatch(r -> t.hidden().contains(r.id())));

		check("switch key", "sawResult", FramesSwitches.key("SawResultMixin"));
		check("switch off", Set.of("AMixin"), FramesSwitches.off(
				List.of("a = false", "[mixins]", "\t#c", "\ta = false # x", "\tb = true", "[other]", "b = false"), Set.of("AMixin", "BMixin")));
		System.out.println(failed == 0 ? "ALL " + ok + " OK" : failed + " FAILED");
	}
}
