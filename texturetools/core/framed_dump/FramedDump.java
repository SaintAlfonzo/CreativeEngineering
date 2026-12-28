// SPDX-License-Identifier: GPL-3.0-only
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Supplier;
import java.util.zip.ZipFile;
import com.google.gson.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.*;

/** Runs FramedBlocks' own model code outside the game and writes the quads of every block as JSON (argument 1). */
public class FramedDump {
	static final Direction[] DIRS = Direction.values();
	static final Map<String, TextureAtlasSprite> SPRITES = new HashMap<>();
	static final Map<TextureAtlasSprite, String> NAMES = new IdentityHashMap<>();
	static final List<ZipFile> ASSETS = new ArrayList<>();
	static final Map<ResourceLocation, BakedModel> STUBS = new HashMap<>();
	static final Map<ResourceLocation, BlockState> STATES = new HashMap<>();
	@SuppressWarnings("serial")
	static final Map<ResourceLocation, BakedModel> MODELS = new HashMap<>() {
		public BakedModel get(Object key) {
			BakedModel m = super.get(key);
			return m != null ? m : STUBS.computeIfAbsent((ResourceLocation) key, FramedDump::stub);
		}
	};

	static Object field(Object owner, Class<?> in, String name) throws Exception {
		Field f = in.getDeclaredField(name);
		f.setAccessible(true);
		return f.get(owner);
	}

	static JsonObject asset(String path) {
		try {
			for (ZipFile z : ASSETS) {
				var e = z.getEntry(path);
				if (e != null) return JsonParser.parseReader(new InputStreamReader(z.getInputStream(e), "UTF-8")).getAsJsonObject();
			}
			throw new FileNotFoundException(path);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	static TextureAtlasSprite sprite(String name) {
		return SPRITES.computeIfAbsent(name, n -> {
			try {
				Field u = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
				u.setAccessible(true);
				var s = (TextureAtlasSprite) ((sun.misc.Unsafe) u.get(null)).allocateInstance(TextureAtlasSprite.class);
				float[] values = {0, 1, 0, 1};
				String[] fields = {"f_118351_", "f_118352_", "f_118353_", "f_118354_"};
				for (int i = 0; i < 4; i++) {
					Field f = TextureAtlasSprite.class.getDeclaredField(fields[i]);
					var unsafe = (sun.misc.Unsafe) u.get(null);
					unsafe.putFloat(s, unsafe.objectFieldOffset(f), values[i]);
				}
				for (Field f : TextureAtlasSprite.class.getDeclaredFields()) {
					if (f.getType() == ResourceLocation.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
						var unsafe = (sun.misc.Unsafe) u.get(null);
						unsafe.putObject(s, unsafe.objectFieldOffset(f), new ResourceLocation(n));
					}
				}
				// a huge atlas size, else FaceBakery's edge shrink pulls every UV to the middle of the texture
				for (Field f : TextureAtlasSprite.class.getDeclaredFields()) {
					if (f.getType() == int.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
						var unsafe = (sun.misc.Unsafe) u.get(null);
						unsafe.putInt(s, unsafe.objectFieldOffset(f), 1 << 20);
					}
				}
				NAMES.put(s, n);
				return s;
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		});
	}

	static BlockModel blockModel(String ref) {
		var rl = new ResourceLocation(ref);
		JsonObject json = asset("assets/" + rl.m_135827_() + "/models/" + rl.m_135815_() + ".json");
		BlockModel model = BlockModel.m_111463_(json.toString());
		if (json.has("parent") && !json.get("parent").getAsString().startsWith("builtin/")) {
			try {
				Field f = BlockModel.class.getDeclaredField("f_111418_");
				f.setAccessible(true);
				f.set(model, blockModel(json.get("parent").getAsString()));
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
		return model;
	}

	static List<BakedQuad> bake(String ref, int x, int y, boolean uvlock) {
		BlockModel model = blockModel(ref);
		List<BakedQuad> quads = new ArrayList<>();
		var bakery = new FaceBakery();
		ModelState rotation = BlockModelRotation.m_119153_(x, y);
		if (uvlock) {
			var base = rotation;
			rotation = new ModelState() {
				public com.mojang.math.Transformation m_6189_() { return base.m_6189_(); }
				public boolean m_7538_() { return true; }
			};
		}
		for (BlockElement el : model.m_111436_()) {
			for (var face : el.f_111310_.entrySet()) {
				String texture = model.m_111480_(face.getValue().f_111356_).m_119203_().toString();
				// FaceBakery writes into the face's uv object, so every bake gets its own
				var old = face.getValue().f_111357_;
				var uv = new BlockFaceUV(old.f_111387_ == null ? null : old.f_111387_.clone(), old.f_111388_);
				var copy = new BlockElementFace(face.getValue().f_111354_, face.getValue().f_111355_, face.getValue().f_111356_, uv);
				quads.add(bakery.m_111600_(el.f_111308_, el.f_111309_, copy, sprite(texture), face.getKey(), rotation, el.f_111311_,
						el.f_111312_, new ResourceLocation(ref)));
			}
		}
		return quads;
	}

	/** The blockstate file's model for one state. */
	static List<BakedQuad> baseQuads(BlockState state) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.m_60734_());
		JsonObject file = asset("assets/" + id.m_135827_() + "/blockstates/" + id.m_135815_() + ".json");
		String wanted = BlockModelShaper.m_110895_(state).toString();
		Set<String> have = new HashSet<>(Arrays.asList(wanted.substring(wanted.indexOf('#') + 1).split(",")));
		if (!file.has("variants")) {
			// the framed cube is multipart: its frame by the alt property (no reinforcement)
			return bake("framedblocks:block/framed_cube" + (have.contains("alt=true") ? "_alt" : ""), 0, 0, false);
		}
		for (var v : file.getAsJsonObject("variants").entrySet()) {
			if (v.getKey().isEmpty() || have.containsAll(Arrays.asList(v.getKey().split(",")))) {
				JsonElement e = v.getValue();
				JsonObject o = (e.isJsonArray() ? e.getAsJsonArray().get(0) : e).getAsJsonObject();
				return bake(o.get("model").getAsString(), o.has("x") ? o.get("x").getAsInt() : 0,
						o.has("y") ? o.get("y").getAsInt() : 0, o.has("uvlock") && o.get("uvlock").getAsBoolean());
			}
		}
		return new ArrayList<>();
	}

	static BakedModel stub(ResourceLocation location) {
		return (BakedModel) Proxy.newProxyInstance(FramedDump.class.getClassLoader(), new Class<?>[]{BakedModel.class},
				(proxy, method, args) -> {
					if (method.getName().equals("hashCode")) return location.hashCode();
					if (method.getName().equals("equals")) return proxy == args[0];
					if (method.getName().equals("toString")) return location.toString();
					if (method.getName().equals("getRenderTypes")) return net.minecraftforge.client.ChunkRenderTypeSet.of(RenderType.m_110463_());
					if (method.getName().equals("getQuads") || method.getName().equals("m_213637_")) {
						BlockState state = args[0] != null ? (BlockState) args[0] : STATES.get(location);
						if (state == null) return new ArrayList<>();
						Direction side = (Direction) args[1];
						List<BakedQuad> out = new ArrayList<>();
						for (BakedQuad q : baseQuads(state)) if (q.m_111306_() == side || side == null) out.add(q);
						return out;
					}
					if (method.isDefault()) return InvocationHandler.invokeDefault(proxy, method, args);
					if (method.getReturnType() == boolean.class) return false;
					return null;
				});
	}

	static Method find(Class<?> type, String name, Class<?>... params) throws Exception {
		for (Class<?> c = type; c != null; c = c.getSuperclass()) {
			try {
				Method m = c.getDeclaredMethod(name, params);
				m.setAccessible(true);
				return m;
			} catch (NoSuchMethodException ignored) {
			}
		}
		throw new NoSuchMethodException(name);
	}

	static Method declaredIn(Class<?> type, String name, int params) {
		for (Method m : type.getDeclaredMethods()) {
			if (m.getName().equals(name) && m.getParameterCount() == params) {
				m.setAccessible(true);
				return m;
			}
		}
		throw new IllegalStateException(name);
	}

	/** What FramedBlockModel.makeQuads and getCamoQuads give for a frame without a block inside. */
	@SuppressWarnings("unchecked")
	static List<BakedQuad> quads(BlockState state, boolean alt) throws Exception {
		BakedModel model = MODELS.get(BlockModelShaper.m_110895_(state));
		if (model instanceof xfacthd.framedblocks.client.model.FramedDoubleBlockModel) {
			var pair = xfacthd.framedblocks.common.block.AbstractFramedDoubleBlock.getStatePair(state);
			List<BakedQuad> both = new ArrayList<>(quads((BlockState) pair.m_14418_(), alt));
			both.addAll(quads((BlockState) pair.m_14419_(), true));
			return both;
		}
		Class<?> base = xfacthd.framedblocks.api.model.FramedBlockModel.class;
		if (!base.isInstance(model)) return baseQuads(state);
		Map<Direction, List<BakedQuad>> map = new HashMap<>() {
			public List<BakedQuad> get(Object key) {
				return computeIfAbsent((Direction) key, k -> new ArrayList<>());
			}
		};
		var rand = RandomSource.m_216327_();
		boolean useBase = (boolean) field(model, base, "useBaseModel");
		List<BakedQuad> source = useBase ? baseQuads(state)
				: bake("framedblocks:block/framed_cube" + (alt ? "_alt" : ""), 0, 0, false);
		Object full = field(model, base, "fullFaceCache");
		Method isFull = find(full.getClass(), "isFullFace", Direction.class);
		boolean all = (boolean) field(model, base, "transformAllQuads");
		Method transform = find(base, "transformQuad", Map.class, BakedQuad.class, ModelData.class);
		for (BakedQuad q : source) {
			if (all || !(boolean) isFull.invoke(full, q.m_111306_())) transform.invoke(model, map, q, ModelData.EMPTY);
		}
		find(base, "postProcessQuads", Map.class).invoke(model, map);
		var data = new xfacthd.framedblocks.api.util.FramedBlockData.Immutable(
				net.minecraft.world.level.block.Blocks.f_50016_.m_49966_(), new boolean[6], alt);
		var layers = (net.minecraftforge.client.ChunkRenderTypeSet) find(base, "getAdditionalRenderTypes", RandomSource.class,
				ModelData.class).invoke(model, rand, ModelData.EMPTY);
		Method extra = find(base, "getAdditionalQuads", Map.class, BlockState.class, RandomSource.class, ModelData.class,
				RenderType.class);
		for (RenderType layer : layers) extra.invoke(model, map, state, rand, ModelData.EMPTY, layer);
		List<BakedQuad> out = new ArrayList<>();
		for (Direction side : DIRS) {
			if ((boolean) isFull.invoke(full, side)) {
				for (BakedQuad q : source) if (q.m_111306_() == side) out.add(q);
			}
			out.addAll(map.get(side));
		}
		out.addAll(map.get(null));
		return out;
	}

	static JsonArray json(List<BakedQuad> quads) {
		JsonArray list = new JsonArray();
		for (BakedQuad q : quads) {
			int[] v = q.m_111303_();
			JsonObject o = new JsonObject();
			JsonArray points = new JsonArray();
			for (int i = 0; i < 4; i++) {
				JsonArray p = new JsonArray();
				for (int k : new int[]{0, 1, 2, 4, 5}) p.add(Math.round(Float.intBitsToFloat(v[i * 8 + k]) * 1e5f) / 1e5f);
				points.add(p);
			}
			o.add("v", points);
			o.addProperty("texture", NAMES.get(q.m_173410_()));
			o.addProperty("shade", q.m_111307_());
			list.add(o);
		}
		return list;
	}

	/** The boxes of a state's outline in the game: a second reading of the shape to check the quads against. */
	static JsonArray boxes(BlockState state) {
		var shape = state.m_60651_(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.f_121853_,
				net.minecraft.world.phys.shapes.CollisionContext.m_82749_());
		JsonArray out = new JsonArray();
		for (var box : shape.m_83299_()) {
			JsonArray six = new JsonArray();
			for (double v : new double[]{box.f_82288_, box.f_82289_, box.f_82290_, box.f_82291_, box.f_82292_, box.f_82293_}) six.add(v);
			out.add(six);
		}
		return out;
	}

	public static void main(String[] args) throws Exception {
		for (int i = 1; i < args.length; i++) ASSETS.add(new ZipFile(args[i]));
		net.minecraft.SharedConstants.m_142977_();
		net.minecraft.server.Bootstrap.m_135870_();
		xfacthd.framedblocks.api.FramedBlocksAPI.INSTANCE.accept(new xfacthd.framedblocks.common.util.ApiImpl());
		xfacthd.framedblocks.api.util.client.ModelCache.lookup = s -> STUBS.computeIfAbsent(BlockModelShaper.m_110895_(s), FramedDump::stub);
		find(ForgeRegistry.class, "unfreeze").invoke(ForgeRegistries.BLOCKS);
		find(Registry.f_122824_.getClass(), "unfreeze").invoke(Registry.f_122824_);
		Object register = field(null, xfacthd.framedblocks.common.FBContent.class, "BLOCKS");
		var entries = (Map<?, ?>) field(register, DeferredRegister.class, "entries");
		var blocks = new LinkedHashMap<ResourceLocation, Block>();
		for (var e : entries.entrySet()) {
			var object = (RegistryObject<?>) e.getKey();
			Block block = (Block) ((Supplier<?>) e.getValue()).get();
			ForgeRegistries.BLOCKS.register(object.getId(), block);
			Field f = RegistryObject.class.getDeclaredField("value");
			f.setAccessible(true);
			f.set(object, block);
			blocks.put(object.getId(), block);
		}
		for (Block block : blocks.values()) {
			for (BlockState s : block.m_49965_().m_61056_()) STATES.put(BlockModelShaper.m_110895_(s), s);
		}
		xfacthd.framedblocks.common.block.AbstractFramedDoubleBlock.cacheStatePairs();
		var mods = net.minecraftforge.fml.ModList.of(List.of(), List.of());
		Field indexed = mods.getClass().getDeclaredField("indexedMods");
		indexed.setAccessible(true);
		indexed.set(mods, Map.of());
		var event = net.minecraftforge.client.event.ModelEvent.BakingCompleted.class.getDeclaredConstructors()[0];
		event.setAccessible(true);
		xfacthd.framedblocks.client.FBClient.onModelsLoaded(
				(net.minecraftforge.client.event.ModelEvent.BakingCompleted) event.newInstance(null, MODELS, null));
		JsonObject out = new JsonObject();
		for (var e : blocks.entrySet()) {
			JsonObject o = new JsonObject();
			try {
				BlockState state = e.getValue().m_49966_();
				o.addProperty("state", state.toString());
				String name = e.getKey().m_135815_();
				if (name.equals("framed_pane") || name.equals("framed_bars")) {
					// alone they are a bare post; join north and south, as their flat item pictures suggest
					for (var property : state.m_61147_()) {
						if (property instanceof net.minecraft.world.level.block.state.properties.BooleanProperty join
								&& (join.m_61708_().equals("north") || join.m_61708_().equals("south"))) {
							state = (BlockState) state.m_61124_(join, true);
						}
					}
					o.addProperty("state", state.toString());
				}
				JsonArray placed = json(quads(state, false));
				var half = net.minecraft.world.level.block.state.properties.BlockStateProperties.f_61401_;
				if (state.m_61138_(half)) { // doors: the upper half one block up
					var upper = (BlockState) state.m_61124_(half, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER);
					for (JsonElement q : json(quads(upper, false))) {
						for (JsonElement p : q.getAsJsonObject().getAsJsonArray("v")) {
							JsonArray v = p.getAsJsonArray();
							v.set(1, new JsonPrimitive(v.get(1).getAsDouble() + 1));
						}
						placed.add(q);
					}
				}
				o.add("default", placed);
				o.add("boxes", boxes(state));
				var inventory = new ModelResourceLocation(e.getKey(), "inventory");
				if (MODELS.containsKey(inventory)) {
					BakedModel item = MODELS.get(inventory);
					for (var m : MODELS.entrySet()) {
						if (m.getValue() == item && !m.getKey().equals(inventory) && STATES.containsKey(m.getKey())) {
							// states that share a model differ only in ignored properties
							Class<?> base = xfacthd.framedblocks.api.model.FramedBlockModel.class;
							BlockState source = base.isInstance(item) ? (BlockState) field(item, base, "state") : STATES.get(m.getKey());
							o.addProperty("item_state", source.toString());
							o.add("item", json(quads(source, false)));
							o.add("item_boxes", boxes(source));
							break;
						}
					}
				}
			} catch (Throwable t) {
				Throwable cause = t instanceof InvocationTargetException ? t.getCause() : t;
				var trace = new StringWriter();
				cause.printStackTrace(new PrintWriter(trace));
				o.addProperty("error", trace.toString().substring(0, Math.min(700, trace.getBuffer().length())));
			}
			out.add(e.getKey().m_135815_(), o);
		}
		try (var w = new FileWriter(args[0])) {
			new Gson().toJson(out, w);
		}
		System.out.println("dumped " + out.size());
		System.exit(0);
	}
}
