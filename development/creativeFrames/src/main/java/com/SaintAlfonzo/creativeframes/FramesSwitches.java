// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One switch per mixin, default on, in the {@code [mixins]} table of creativeframes-common.toml. Read twice:
 * {@link FramesMixinPlugin} parses the file as text at mixin time (before Forge loads any config) and skips a mixin whose
 * key is false, {@link FramesConfig} declares the same keys so Forge writes them with their comments. With a switch off the
 * other mod behaves as it does alone. A change applies on the next game start. Plain Java only: the plugin loads this class
 * before the game does.
 */
public final class FramesSwitches {

	/** What a mixin needs and does: the mods that must be loaded in their tested range, and the comment of its key. */
	public record Row(List<String> mods, String comment) {}

	/** Mixin simple name -> row; the order is the file's order. */
	public static final Map<String, Row> MIXINS = new LinkedHashMap<>();

	static {
		put("TemplateOldFramesMixin", "Old framed blocks in structures and schematics convert as they are read.", "framedblocks", "copycats", "create");
		put("ContraptionOldFramesMixin", "Old framed blocks on moving contraptions convert as they are read.", "framedblocks", "copycats", "create");
		put("CopycatRulesMixin", "Copycat blocks always drop, burn like their inner block, and can be reinforced and glow.", "framedblocks", "copycats", "create");
		put("MultiCopycatRulesMixin", "The same for copycat blocks with several inner blocks.", "framedblocks", "copycats", "create");
		put("CreateCopycatRulesMixin", "The same for Create's copycat step and panel.", "framedblocks", "copycats", "create");
		put("FramedHarvestMixin", "Framed iron doors, trapdoors and special pressure plates drop when broken by hand.", "framedblocks");
		put("CopycatLockMixin", "The Framed Key locks the shape of copycat fences, walls, panes and stairs.", "framedblocks", "copycats", "create");
		put("CreateWrenchClickMixin", "Other wrenches and the Engineer's Hammer follow the tool rules on copycat blocks.", "copycats", "create");
		put("FramedBlockToolsMixin", "Engineer's Hammer and Screwdriver work on framed blocks.", "framedblocks");
		put("FramedLeftClickToolsMixin", "Left click with the new tools: chest latch, water in plates, item frame background, see-through side.", "framedblocks");
		put("FramedDeformToolsMixin", "Left click with the Engineer's Hammer: collapse a block, move a prism corner.", "framedblocks");
		put("FramedSplitLineMixin", "The Engineer's Hammer collapses a collapsible block and does not turn its split line.", "framedblocks");
		put("FramedCamoClickMixin", "A click with a copycat block on an empty framed block places it.", "framedblocks", "copycats", "create");
		put("InnerPrismShapeMixin", "The box of the framed inner prism has its notch where the block shows it.", "framedblocks");
		put("BlueprintCountMixin", "The Framed Blueprint takes the right number of inner blocks when two parts hold the same one.", "framedblocks");
		put("LayerPlacementMixin", "The Layer goes on floors and ceilings, the Horizontal Layer on walls.", "copycats", "create");
		put("VillagerDoorMixin", "Villagers open and close the Short Framed Door.");
		put("TallDoorFillMixin", "A block in the other hand fills all three parts of a tall framed door.", "framedblocks", "dramaticdoors");
		put("TallDoorDropsMixin", "A tall framed door drops itself and the blocks inside when broken.", "framedblocks", "dramaticdoors");
		put("TallDoorPreviewMixin", "The placement preview of a tall framed door shows its top part.", "framedblocks", "dramaticdoors");
		put("SlopeShapeMixin", "Copycat slopes are solid as high as they are drawn.", "copycats", "create");
		put("SlopeRowMixin", "A row of upside-down copycat slopes goes on upside down.", "copycats", "create");
		put("PrintFramedMixin", "The Schematicannon prints the inner blocks of all framed blocks.", "framedblocks", "create");
		put("PrintLookMixin", "The Schematicannon prints sign text, plant, framed item, target color and collapsed corners.", "framedblocks", "create");
		put("PrintPartsMixin", "The Schematicannon prints the inner blocks of upper door parts, and glow, walk-through and reinforcement of copycat blocks.", "framedblocks", "copycats", "create");
		put("PrintCostMixin", "The Schematicannon asks for what the line above adds. Switch both together.", "framedblocks", "copycats", "create");
		put("PrintTallDoorMixin", "The Schematicannon prints a tall framed door as one door.", "framedblocks", "create");
		put("PlacementPreviewMixin", "The placement preview shows the second piece of a double block in its place.", "framedblocks", "copycats", "create");
		put("RowPreviewMixin", "Only one placement preview shows at a time.", "framedblocks", "copycats", "create");
		put("SawRecipeMixin", "The Framing Saw makes blocks of other mods too. Must be the same on server and client.", "framedblocks");
		put("SawOrderMixin", "The Framing Saw lists its shapes in the order of JEI. Must be the same on server and client.", "framedblocks");
		put("SawScreenMixin", "The empty Framing Saw shows the Framed Block as input.", "framedblocks");
		put("SawJeiMixin", "The Framing Saw's JEI page shows the Framed Block as input and no hidden block.", "framedblocks");
		put("CopycatGlowMixin", "Copycat blocks made to glow light up at once.", "copycats", "create");
		put("OverlayToolsMixin", "Hints at the crosshair show for the new tools.", "framedblocks");
		put("OverlayItemToolsMixin", "The rest of these hints.", "framedblocks");
	}

	private FramesSwitches() {}

	private static void put(String mixin, String comment, String... mods) {
		MIXINS.put(mixin, new Row(List.of(mods), comment));
	}

	/** The toml key of a mixin: its simple name without {@code Mixin}, first letter lower case. */
	public static String key(String mixin) {
		String base = mixin.endsWith("Mixin") ? mixin.substring(0, mixin.length() - 5) : mixin;
		return Character.toLowerCase(base.charAt(0)) + base.substring(1);
	}

	/** The mixins whose key is {@code false} in {@code file}; empty when the file or the table is missing. */
	public static Set<String> off(Path file) {
		try {
			return Files.isRegularFile(file) ? off(Files.readAllLines(file, StandardCharsets.UTF_8), MIXINS.keySet()) : Set.of();
		} catch (IOException e) {
			return Set.of();
		}
	}

	/** The names in {@code mixins} whose key is {@code false} in the {@code [mixins]} table of these toml lines. */
	public static Set<String> off(List<String> lines, Set<String> mixins) {
		Map<String, String> byKey = new LinkedHashMap<>();
		mixins.forEach(m -> byKey.put(key(m), m));
		Set<String> off = new HashSet<>();
		boolean in = false;
		for (String raw : lines) {
			String line = raw.strip();
			if (line.startsWith("[")) {
				in = line.equals("[mixins]");
				continue;
			}
			int eq = line.indexOf('=');
			if (!in || eq < 0 || line.startsWith("#")) continue;
			String value = line.substring(eq + 1).strip();
			int hash = value.indexOf('#');
			if (hash >= 0) value = value.substring(0, hash).strip();
			String mixin = byKey.get(line.substring(0, eq).strip());
			if (mixin != null && value.equals("false")) off.add(mixin);
		}
		return off;
	}
}
