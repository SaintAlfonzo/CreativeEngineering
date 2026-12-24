// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.test;

import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler;
import blusunrize.immersiveengineering.common.blocks.generic.MultiblockPartBlockEntity;
import blusunrize.immersiveengineering.common.blocks.generic.PoweredMultiblockBlockEntity;
import blusunrize.immersiveengineering.common.util.inventory.IIEInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Immersive Engineering multiblock verbs of {@code /cdevtest} (CSW-84). Loaded only with the mod (see {@link Verbs}).
 * <ul>
 *   <li>{@code multiblock NAME X Y Z [slotN=ITEM ...] [tankN=FLUID@MB ...] [energy=N]}: the machine's own template built
 *       with its lowest corner at X Y Z and formed the way a hammer forms it, then filled.</li>
 *   <li>{@code mbfill X Y Z [slotN=..] [tankN=..] [energy=N]}: fills the machine any of whose blocks is at X Y Z, or only
 *       reads it.</li>
 * </ul>
 * Both print the master block's position, its slots, tanks, energy and whether it runs.
 */
final class TestIe {

	private static final int MAX_SLOT = 32, MAX_TANK = 4;

	private TestIe() {
	}

	/** Lambdas, not method references to other classes: this class (and the mod's) loads on the first call. */
	static final class Verbs {
		static void register() {
			TestCommand.add("multiblock", c -> {
				TestBrew.need("immersiveengineering");
				multiblock(c);
			});
			TestCommand.add("mbfill", c -> {
				TestBrew.need("immersiveengineering");
				mbfill(c);
			});
		}
	}

	private static String[] options() {
		List<String> known = new ArrayList<>(List.of("dim", "energy", "as"));
		for (int i = 0; i < MAX_SLOT; i++) known.add("slot" + i);
		for (int i = 0; i < MAX_TANK; i++) known.add("tank" + i);
		return known.toArray(new String[0]);
	}

	private static void multiblock(TestCtx c) throws Exception {
		ServerLevel level = c.level();
		String name = c.args.word("name");
		BlockPos base = c.pos("corner");
		c.args.end();
		c.args.checkOpts(options());
		MultiblockHandler.IMultiblock mb = null;
		List<String> names = new ArrayList<>();
		for (MultiblockHandler.IMultiblock m : MultiblockHandler.getMultiblocks()) {
			String id = m.getUniqueName().toString();
			names.add(id);
			if (id.equals(name) || id.endsWith("/" + name) || id.endsWith(":" + name)) mb = m;
		}
		if (mb == null) throw new TestArgs.Bad("no multiblock " + name + " of " + String.join(",", names));
		List<StructureTemplate.StructureBlockInfo> blocks = mb.getStructure(level);
		for (StructureTemplate.StructureBlockInfo b : blocks) TestCtx.loaded(level, base.offset(b.pos));
		// no neighbor updates while the parts go in, so none of them pops off or connects
		for (StructureTemplate.StructureBlockInfo b : blocks) {
			level.setBlock(base.offset(b.pos), b.state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
		ServerPlayer player = c.actor(level, base);
		// the template's own rotation: the hammer hits the side whose opposite is north (TemplateMultiblock)
		boolean formed = mb.createStructure(level, base.offset(mb.getTriggerOffset()), Direction.SOUTH, player);
		if (!formed) throw new TestArgs.Bad("not formed: " + mb.getUniqueName());
		MultiblockPartBlockEntity<?> master = null;
		int parts = 0;
		for (StructureTemplate.StructureBlockInfo b : blocks) {
			if (!(level.getBlockEntity(base.offset(b.pos)) instanceof MultiblockPartBlockEntity<?> part)) continue;
			parts++;
			if (!part.isDummy()) master = part;
		}
		c.emit(c.line().kv("name", mb.getUniqueName()).kv("formed", true).kv("blocks", blocks.size()).kv("parts", parts)
				.kv("size", mb.getSize(level).toShortString().replace(" ", "")));
		if (master == null) throw new TestArgs.Bad("no master block entity");
		fill(c, master);
	}

	private static void mbfill(TestCtx c) throws Exception {
		ServerLevel level = c.level();
		BlockPos pos = c.pos("pos");
		c.args.end();
		c.args.checkOpts(options());
		TestCtx.loaded(level, pos);
		if (!(level.getBlockEntity(pos) instanceof MultiblockPartBlockEntity<?> part) || !part.formed) throw new TestArgs.Bad("no formed multiblock there");
		MultiblockPartBlockEntity<?> master = part.master();
		if (master == null) throw new TestArgs.Bad("master not loaded");
		fill(c, master);
	}

	private static void fill(TestCtx c, MultiblockPartBlockEntity<?> master) throws Exception {
		NonNullList<ItemStack> inv = master instanceof IIEInventory ie ? ie.getInventory() : null;
		for (int i = 0; i < MAX_SLOT; i++) {
			String item = c.args.opt("slot" + i, null);
			if (item == null) continue;
			if (inv == null || i >= inv.size()) throw new TestArgs.Bad("no slot " + i);
			inv.set(i, TestCtx.stack(item));
		}
		List<FluidTank> tanks = tanks(master);
		for (int i = 0; i < MAX_TANK; i++) {
			String fluid = c.args.opt("tank" + i, null);
			if (fluid == null) continue;
			if (i >= tanks.size()) throw new TestArgs.Bad("no tank " + i);
			String[] p = fluid.split("@");
			if (p.length != 2 || !p[1].matches("\\d{1,9}") || !ForgeRegistries.FLUIDS.containsKey(TestCtx.id(p[0]))) throw new TestArgs.Bad("tank" + i + " needs FLUID@MB: " + fluid);
			FluidTank tank = tanks.get(i);
			tank.setFluid(new FluidStack(ForgeRegistries.FLUIDS.getValue(TestCtx.id(p[0])), Math.min(tank.getCapacity(), Integer.parseInt(p[1]))));
		}
		PoweredMultiblockBlockEntity<?, ?> powered = master instanceof PoweredMultiblockBlockEntity<?, ?> p ? p : null;
		if (c.args.has("energy")) {
			if (powered == null) throw new TestArgs.Bad("no energy storage");
			powered.energyStorage.setStoredEnergy(Math.min(powered.energyStorage.getMaxEnergyStored(), c.args.optInt("energy", 0, 0, Integer.MAX_VALUE)));
		}
		master.setChanged();
		List<String> items = new ArrayList<>(), fluids = new ArrayList<>();
		if (inv != null) for (int i = 0; i < inv.size(); i++) if (!inv.get(i).isEmpty()) items.add(i + ":" + TestCtx.describe(inv.get(i)));
		for (FluidTank t : tanks) fluids.add(t.isEmpty() ? "empty" : ForgeRegistries.FLUIDS.getKey(t.getFluid().getFluid()) + "@" + t.getFluidAmount());
		BlockPos m = master.getBlockPos();
		c.emit(c.line().kv("master", m.getX() + "," + m.getY() + "," + m.getZ())
				.kv("type", ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(master.getType())).kv("running", running(master))
				.kv("energy", powered == null ? "none" : String.valueOf(powered.energyStorage.getEnergyStored()))
				.kv("queue", powered == null ? "none" : String.valueOf(powered.processQueue.size()))
				.kv("items", items.isEmpty() ? "-" : String.join(",", items)).kv("tanks", fluids.isEmpty() ? "-" : String.join(",", fluids)));
	}

	/** The machine's own running answer, in the order Creative Atmosphere's MachineHeat asks. */
	private static Object running(BlockEntity be) throws ReflectiveOperationException {
		for (String name : new String[]{"shouldRenderAsActive", "getIsActive", "isActive"}) {
			try {
				Method m = be.getClass().getMethod(name);
				if (m.getReturnType() == boolean.class) return m.invoke(be);
			} catch (NoSuchMethodException next) {
				// the next name
			}
		}
		return "?";
	}

	/** The machine's FluidTank fields (single or array), in declaration order from the machine's class up. */
	private static List<FluidTank> tanks(BlockEntity be) throws ReflectiveOperationException {
		List<FluidTank> out = new ArrayList<>();
		for (Class<?> k = be.getClass(); k != null && k != BlockEntity.class; k = k.getSuperclass()) {
			for (Field f : k.getDeclaredFields()) {
				if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
				if (!FluidTank.class.isAssignableFrom(f.getType()) && !FluidTank[].class.isAssignableFrom(f.getType())) continue;
				f.setAccessible(true);
				Object v = f.get(be);
				if (v instanceof FluidTank t) out.add(t);
				else if (v instanceof FluidTank[] many) out.addAll(List.of(many));
			}
		}
		return out;
	}
}
