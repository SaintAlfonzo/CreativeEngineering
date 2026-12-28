// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativeframes.stack.Doubles;
import com.SaintAlfonzo.creativeframes.stack.Lines;
import com.SaintAlfonzo.creativeframes.table.FrameTable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryObject;
import xfacthd.framedblocks.api.FramedBlocksAPI;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.common.block.AbstractFramedDoubleBlock;
import xfacthd.framedblocks.common.util.ApiImpl;

/**
 * Rows and double blocks against every state of FramedBlocks' real blocks, registered in a plain JVM (run by ../framed_shapes_test.py).
 * SRG names: m_60651_ = getShape, m_83299_ = toAabbs, m_61143_ = getValue, m_61147_ = getProperties, m_61708_ = getName,
 * m_60734_ = getBlock, m_49965_ = getStateDefinition, m_61056_ = getPossibleStates.
 */
public class ShapeRulesTest {
	static int ok, failed;
	static final int N = 32;

	static void check(String what, boolean good, String why) {
		if (good) ok++;
		else if (++failed <= 40) System.out.println("FAIL " + what + ": " + why);
	}

	static Method find(Class<?> c, String n) {
		for (; c != null; c = c.getSuperclass()) for (Method m : c.getDeclaredMethods()) if (m.getName().equals(n) && m.getParameterCount() == 0) {
			m.setAccessible(true);
			return m;
		}
		throw new IllegalStateException(n);
	}

	static Object field(Object o, Class<?> in, String n) throws ReflectiveOperationException {
		Field f = in.getDeclaredField(n);
		f.setAccessible(true);
		return f.get(o);
	}

	static String id(BlockState s) {
		return ForgeRegistries.BLOCKS.getKey(s.m_60734_()).toString();
	}

	static String text(BlockState s) {
		Set<String> l = new TreeSet<>();
		for (var p : s.m_61147_()) if (!Set.of("solid", "glowing", "waterlogged", "yslope", "locked").contains(p.m_61708_())) l.add(p.m_61708_() + "=" + s.m_61143_(p));
		return id(s).substring(id(s).indexOf(':') + 1) + l;
	}

	static void register() throws ReflectiveOperationException {
		net.minecraft.SharedConstants.m_142977_();
		net.minecraft.server.Bootstrap.m_135870_();
		FramedBlocksAPI.INSTANCE.accept(new ApiImpl());
		find(ForgeRegistry.class, "unfreeze").invoke(ForgeRegistries.BLOCKS);
		find(Registry.f_122824_.getClass(), "unfreeze").invoke(Registry.f_122824_);
		var entries = (Map<?, ?>) field(field(null, FBContent.class, "BLOCKS"), DeferredRegister.class, "entries");
		for (var e : entries.entrySet()) {
			var object = (RegistryObject<?>) e.getKey();
			Block block = (Block) ((Supplier<?>) e.getValue()).get();
			ForgeRegistries.BLOCKS.register(object.getId(), block);
			Field f = RegistryObject.class.getDeclaredField("value");
			f.setAccessible(true);
			f.set(object, block);
		}
		AbstractFramedDoubleBlock.cacheStatePairs();
	}

	/** Axes along which the shape is the same over its whole length, measured on a grid. A half shape leaves its gap in the row. */
	static Set<Axis> same(BlockState s) {
		if (s.m_60734_() instanceof AbstractFramedDoubleBlock) {
			var pair = AbstractFramedDoubleBlock.getStatePair(s);
			Set<Axis> both = same(pair.m_14418_());
			both.retainAll(same(pair.m_14419_()));
			return both;
		}
		boolean[][][] in = new boolean[N][N][N];
		for (AABB b : s.m_60651_(EmptyBlockGetter.INSTANCE, BlockPos.f_121853_, CollisionContext.m_82749_()).m_83299_())
			for (int x = 0; x < N; x++) for (int y = 0; y < N; y++) for (int z = 0; z < N; z++) {
				double px = (x + 0.5) / N, py = (y + 0.5) / N, pz = (z + 0.5) / N;
				if (px > b.f_82288_ && px < b.f_82291_ && py > b.f_82289_ && py < b.f_82292_ && pz > b.f_82290_ && pz < b.f_82293_) in[x][y][z] = true;
			}
		int x0 = N, y0 = N, z0 = N, x1 = -1, y1 = -1, z1 = -1;
		for (int x = 0; x < N; x++) for (int y = 0; y < N; y++) for (int z = 0; z < N; z++) if (in[x][y][z]) {
			x0 = Math.min(x0, x);
			y0 = Math.min(y0, y);
			z0 = Math.min(z0, z);
			x1 = Math.max(x1, x);
			y1 = Math.max(y1, y);
			z1 = Math.max(z1, z);
		}
		Set<Axis> out = EnumSet.allOf(Axis.class);
		for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) {
			if (in[x][y][z] != in[x0][y][z]) out.remove(Axis.X);
			if (in[x][y][z] != in[x][y0][z]) out.remove(Axis.Y);
			if (in[x][y][z] != in[x][y][z0]) out.remove(Axis.Z);
		}
		return out;
	}

	private static final Set<String> SLOPED_STAIRS = Set.of("framedblocks:framed_sloped_stairs", "framedblocks:framed_vertical_sloped_stairs");

	/** The level axis at a right angle to the block's facing, read from the state's text. */
	private static Axis across(BlockState s) {
		return text(s).matches(".*\\bfacing(_hor)?=(north|south)\\b.*") ? Axis.X : Axis.Z;
	}

	public static void main(String[] args) throws Exception {
		boolean verbose = args.length > 0;
		register();
		int rows = 0;
		for (FrameTable.Row row : FrameTable.get().rows()) {
			if (!row.line()) continue;
			rows++;
			List<String> ids = new ArrayList<>(row.also());
			ids.addAll(row.siblings());
			ids.add(row.block());
			for (String id : ids) {
				Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
				check(id, block != null && id(block.m_49966_()).equals(id), "not registered");
				Map<String, String> seen = new TreeMap<>();
				for (BlockState s : block.m_49965_().m_61056_()) {
					Set<Axis> axes = Lines.axes(s), same = same(s);
					boolean joins = Set.of("framedblocks:framed_bars", "framedblocks:framed_lattice_block").contains(id), prism = id.contains("sloped_prism");
					String key = axes + (axes.equals(same) ? "" : " shape says " + same);
					seen.merge(key, text(s), (a, b) -> a);
					if (id.equals("framedblocks:framed_lattice_block") && axes.isEmpty()) continue;   // a lone knot has no direction
					if (SLOPED_STAIRS.contains(id)) {   // no axis has equal slices: on purpose to both sides of the facing
						check(text(s), axes.equals(Set.of(across(s))), "row along " + axes + ", want " + across(s) + ", across the facing");
						continue;
					}
					check(text(s), !axes.isEmpty(), "no axis");
					if (!joins && !prism) check(text(s), same.containsAll(axes), "row along " + axes + ", but the shape is the same only along " + same);
				}
				if (verbose) seen.forEach((k, v) -> System.out.println("info " + id.substring(id.indexOf(':') + 1) + " " + k + " e.g. " + v));
			}
		}
		check("line rows", rows == 33, rows + " rows");

		Doubles d = Doubles.get();
		Set<String> kinds = new TreeSet<>();
		for (var e : d.entries()) {
			kinds.add(id(e.state()));
			var pair = AbstractFramedDoubleBlock.getStatePair(e.state());
			check(text(e.state()), pair.m_14418_() == e.first() && pair.m_14419_() == e.second(), "pieces differ from FramedBlocks' pair");
		}
		if (verbose) System.out.println("info doubles " + kinds.size() + " blocks, " + d.entries().size() + " states");
		check("double blocks", kinds.size() == 36, kinds.size() + " found: " + kinds);
		System.out.println(failed == 0 ? "ALL " + ok + " OK" : failed + " FAILED");
		System.exit(0);
	}
}
