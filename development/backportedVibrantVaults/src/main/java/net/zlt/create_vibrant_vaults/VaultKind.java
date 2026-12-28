// SPDX-License-Identifier: GPL-3.0-only
// Written for the Forge 1.19.2 port of Create: Vibrant Vaults 0.2.0 (backportedVibrantVaults). Replaces upstream's
// per-color classes (101 blocks, block entities, items and CT behaviours, plus AllSpriteShifts) with one list of kinds.
// Ids and texture paths are upstream's (MIT, NOTICE-upstream-MIT.txt). No Minecraft classes, so the headless test
// (tools/vibrant_vaults_test) runs it without the game.
package net.zlt.create_vibrant_vaults;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One of the 101 blocks: a shape (item vault, shipping container, basic shipping container), a dye color or none
 * (undyed), lying or upright. The undyed lying item vault is Create's own {@code create:item_vault}, so it is not a
 * kind. Each kind is its own block and its own block entity type: Create's ConnectivityHandler only joins parts of one
 * block entity type, so kinds never join across type, color or orientation.
 */
public record VaultKind(Shape shape, String color, boolean vertical) {
	/** The three looks. {@code id} is upstream's path part, {@code name} its English name. */
	public enum Shape {
		ITEM_VAULT("item_vault", "Item Vault"),
		SHIPPING_CONTAINER("shipping_container", "Shipping Container"),
		BASIC_SHIPPING_CONTAINER("basic_shipping_container", "Basic Shipping Container");

		public final String id;
		public final String name;

		Shape(String id, String name) {
			this.id = id;
			this.name = name;
		}

		/** Containers get the "Acts as a Create vault" tooltip (R94). */
		public boolean isContainer() {
			return this != ITEM_VAULT;
		}
	}

	/** The 16 dye colors in vanilla's order (DyeColor ids), the creative tab and JEI order within a shape. */
	public static final List<String> COLORS = List.of("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
			"gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");

	/** Face sprites of a lying block (12 files per look with the three sizes) and of an upright one (6 files). */
	public static final List<String> HORIZONTAL_FACES = List.of("top", "front", "side", "bottom");
	public static final List<String> VERTICAL_FACES = List.of("top", "side");
	public static final List<String> SIZES = List.of("small", "medium", "large");

	/**
	 * Every kind in registration order (one creative tab group per shape and orientation, D136): for each shape the lying
	 * ones, then the upright ones; in each, the undyed one first, then the 16 colors.
	 */
	public static final List<VaultKind> ALL;

	static {
		List<VaultKind> all = new ArrayList<>();
		for (Shape shape : Shape.values()) {
			for (boolean vertical : new boolean[] {false, true}) {
				if (vertical || shape != Shape.ITEM_VAULT)
					all.add(new VaultKind(shape, null, vertical));
				for (String color : COLORS)
					all.add(new VaultKind(shape, color, vertical));
			}
		}
		ALL = Collections.unmodifiableList(all);
	}

	/** Upstream's block, item and block entity id path, for example {@code red_vertical_shipping_container}. */
	public String id() {
		return (color == null ? "" : color + "_") + (vertical ? "vertical_" : "") + shape.id;
	}

	/** Texture folder under {@code textures/}, for example {@code block/vertical_shipping_container/red}. */
	public String textureFolder() {
		return "block/" + (vertical ? "vertical_" : "") + shape.id + "/" + (color == null ? "base" : color);
	}

	/** Sprite path under {@code textures/} (without .png) of one face and size, as upstream's AllSpriteShifts. */
	public String sprite(String face, String size) {
		return textureFolder() + "/vault_" + face + "_" + size;
	}

	public List<String> faces() {
		return vertical ? VERTICAL_FACES : HORIZONTAL_FACES;
	}

	/**
	 * The same shape and color in the other orientation, which a wrench on a side face turns it into. Null for the upright
	 * undyed item vault: its lying form is Create's {@code create:item_vault}.
	 */
	public VaultKind turned() {
		if (!vertical && shape == Shape.ITEM_VAULT && color == null)
			throw new IllegalStateException("create:item_vault is not a kind");
		if (vertical && shape == Shape.ITEM_VAULT && color == null)
			return null;
		return new VaultKind(shape, color, !vertical);
	}

	/** Upstream's English name, for example "Red Vertical Shipping Container". */
	public String englishName() {
		StringBuilder sb = new StringBuilder();
		if (color != null) {
			for (String word : color.split("_"))
				sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(' ');
		}
		if (vertical)
			sb.append("Vertical ");
		return sb.append(shape.name).toString();
	}
}
