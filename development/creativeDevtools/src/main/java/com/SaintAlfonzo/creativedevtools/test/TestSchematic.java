// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.test;

import com.simibubi.create.content.schematics.SchematicItem;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Create schematics without a client (SQ-OXD-18). Files are {@code schematics/uploaded/cdevtest/NAME.nbt}, where the server
 * looks up a schematic item of owner "cdevtest".
 * <ul>
 *   <li>{@code schematic save NAME X1 Y1 Z1 X2 Y2 Z2}: the box saved as the Schematic and Quill saves it (air left out).</li>
 *   <li>{@code schematic print NAME X Y Z anchor=x,y,z [gunpowder=64]}: a deployed schematic of the file and gunpowder put
 *       into the Schematicannon at X Y Z; the box's lowest corner is printed at the anchor. The cannon loads it on its
 *       next ticks and then waits, so {@code play} comes a second later.</li>
 *   <li>{@code schematic play X Y Z}: the cannon started, as the screen's Play button does.</li>
 *   <li>{@code schematic status X Y Z}: the cannon's state, message, placed blocks and the item it misses.</li>
 * </ul>
 */
final class TestSchematic {

	private static final String OWNER = "cdevtest";
	/** SchematicannonInventory slots. */
	private static final int SCHEMATIC = 0, GUNPOWDER = 4;

	private TestSchematic() {
	}

	/** Registered apart from the verb's body, so Create's classes load on the first call. */
	static final class Verbs {
		static void register() {
			TestCommand.add("schematic", c -> {
				TestBrew.need("create");
				schematic(c);
			});
		}
	}

	private static void schematic(TestCtx c) throws Exception {
		String what = c.args.word("save, print, play or status");
		switch (what) {
			case "save" -> save(c);
			case "print" -> print(c);
			case "play" -> {
				ServerLevel level = c.level();
				BlockPos pos = c.pos("pos");
				c.args.end();
				c.args.checkOpts("dim");
				play(c, cannon(level, pos));
			}
			case "status" -> {
				ServerLevel level = c.level();
				BlockPos pos = c.pos("pos");
				c.args.end();
				c.args.checkOpts("dim");
				status(c, cannon(level, pos));
			}
			default -> throw new TestArgs.Bad("save, print, play or status, not " + what);
		}
	}

	private static String name(TestCtx c) {
		String name = c.args.word("name");
		if (!name.matches("[a-z0-9_]+")) throw new TestArgs.Bad("name must be a-z, 0-9 and _");
		return name + ".nbt";
	}

	private static void save(TestCtx c) throws Exception {
		ServerLevel level = c.level();
		String file = name(c);
		int[] a = c.args.xyz("corner 1"), b = c.args.xyz("corner 2");
		c.args.end();
		c.args.checkOpts("dim");
		if (TestArgs.volume(a, b) > 32_768) throw new TestArgs.Bad("box over 32768 blocks");
		BlockPos from = new BlockPos(Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2]));
		BlockPos to = new BlockPos(Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.max(a[2], b[2]));
		for (int x = from.getX() >> 4; x <= to.getX() >> 4; x++) {
			for (int z = from.getZ() >> 4; z <= to.getZ() >> 4; z++) TestCtx.loaded(level, new BlockPos(x << 4, from.getY(), z << 4));
		}
		StructureTemplate t = new StructureTemplate();
		t.fillFromWorld(level, from, to.subtract(from).offset(1, 1, 1), true, Blocks.AIR);
		CompoundTag tag = t.save(new CompoundTag());
		Path dir = Path.of("schematics", "uploaded", OWNER);
		Files.createDirectories(dir);
		NbtIo.writeCompressed(tag, dir.resolve(file).toFile());
		c.emit(c.line().kv("file", OWNER + "/" + file).kv("size", t.getSize().toShortString().replace(" ", ""))
				.kv("blocks", tag.getList("blocks", 10).size()).kv("palette", tag.getList("palette", 10)));
	}

	private static SchematicannonBlockEntity cannon(ServerLevel level, BlockPos pos) {
		TestCtx.loaded(level, pos);
		if (level.getBlockEntity(pos) instanceof SchematicannonBlockEntity be) return be;
		throw new TestArgs.Bad("no Schematicannon there");
	}

	private static void print(TestCtx c) {
		ServerLevel level = c.level();
		String file = name(c);
		BlockPos pos = c.pos("cannon");
		c.args.end();
		c.args.checkOpts("dim", "anchor", "gunpowder");
		double[] at = c.args.optTriple("anchor");
		if (at == null) throw new TestArgs.Bad("anchor=x,y,z needed");
		int powder = c.args.optInt("gunpowder", 64, 0, 64);
		SchematicannonBlockEntity be = cannon(level, pos);
		if (!Files.isRegularFile(Path.of("schematics", "uploaded", OWNER, file))) throw new TestArgs.Bad("no file " + file + " (schematic save first)");
		ItemStack item = SchematicItem.create(file, OWNER);
		item.getOrCreateTag().putBoolean("Deployed", true);
		item.getOrCreateTag().put("Anchor", NbtUtils.writeBlockPos(new BlockPos(at[0], at[1], at[2])));
		be.inventory.setStackInSlot(SCHEMATIC, item);
		if (powder > 0) be.inventory.setStackInSlot(GUNPOWDER, new ItemStack(Items.GUNPOWDER, powder));
		c.emit(c.line().kv("schematic", item.getTag()));
		status(c, be);
	}

	/** What the screen's Play button sends (ConfigureSchematicannonPacket). */
	private static void play(TestCtx c, SchematicannonBlockEntity be) {
		be.state = SchematicannonBlockEntity.State.RUNNING;
		be.statusMsg = "running";
		be.sendUpdate = true;
		status(c, be);
	}

	private static void status(TestCtx c, SchematicannonBlockEntity be) {
		c.emit(c.line().kv("state", be.state).kv("status", be.statusMsg).kv("placed", be.blocksPlaced).kv("to_place", be.blocksToPlace)
				.kv("missing", be.missingItem == null ? "-" : TestCtx.describe(be.missingItem)).kv("inventories", be.attachedInventories.size())
				.kv("creative_crate", be.hasCreativeCrate));
	}
}
