// SPDX-License-Identifier: GPL-3.0-only
package dyeing;

import com.google.common.collect.Multimap;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLModContainer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryManager;
import net.minecraftforge.registries.RegistryObject;
import sun.misc.Unsafe;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The game's registries with real mods' blocks in them, and a server level of one real chunk; no server, no disk. */
public final class Game {

	static final Unsafe U;

	static {
		try {
			Field f = Unsafe.class.getDeclaredField("theUnsafe");
			f.setAccessible(true);
			U = (Unsafe) f.get(null);
		} catch (ReflectiveOperationException e) {
			throw new ExceptionInInitializerError(e);
		}
	}

	private Game() {}

	static java.nio.file.Path dir;

	static int checks, fails;

	static void check(boolean ok, String what) {
		checks++;
		if (ok) return;
		fails++;
		System.out.println("FAIL " + what);
	}

	static void eq(Object got, Object want, String what) {
		check(java.util.Objects.equals(got, want), what + ": got " + got + ", want " + want);
	}

	// ── reflection ──

	static Field field(Class<?> type, String name) {
		for (Class<?> c = type; c != null; c = c.getSuperclass()) {
			try {
				Field f = c.getDeclaredField(name);
				f.setAccessible(true);
				return f;
			} catch (NoSuchFieldException ignored) {
			}
		}
		throw new IllegalStateException(type + " has no field " + name);
	}

	static void set(Object on, Class<?> type, String name, Object value) {
		Field f = field(type, name);
		boolean fixed = Modifier.isStatic(f.getModifiers());
		if (fixed) {
			try {
				Class.forName(f.getDeclaringClass().getName(), true, Game.class.getClassLoader());
			} catch (ClassNotFoundException e) {
				throw new IllegalStateException(e);
			}
		}
		Object base = fixed ? U.staticFieldBase(f) : on;
		long at = fixed ? U.staticFieldOffset(f) : U.objectFieldOffset(f);
		if (f.getType() == boolean.class) U.putBoolean(base, at, (Boolean) value);
		else if (f.getType() == double.class) U.putDouble(base, at, (Double) value);
		else U.putObject(base, at, value);
	}

	static Object get(Object on, Class<?> type, String name) {
		try {
			return field(type, name).get(on);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	@SuppressWarnings("unchecked")
	static <T> T bare(Class<T> type) {
		try {
			return (T) U.allocateInstance(type);
		} catch (InstantiationException e) {
			throw new IllegalStateException(e);
		}
	}

	// ── mods ──

	private static final List<DeferredRegister<?>> WAITING = new ArrayList<>();
	private static final Map<String, ModContainer> LOADED = new LinkedHashMap<>();
	/** Registry listeners of mods that do not use DeferredRegister. */
	private static final List<Consumer<RegisterEvent>> LISTENERS = new ArrayList<>();

	/** @param dir an empty folder for the configs the mods write; copies of the pack's own may lie in dir/config */
	static void boot(java.nio.file.Path dir, String... mods) throws ReflectiveOperationException {
		Game.dir = dir.resolve("data");
		set(null, net.minecraftforge.fml.loading.FMLLoader.class, "gamePath", dir);
		set(net.minecraftforge.fml.loading.FMLPaths.GAMEDIR, net.minecraftforge.fml.loading.FMLPaths.class, "absolutePath", dir);
		set(net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR, net.minecraftforge.fml.loading.FMLPaths.class, "absolutePath", dir.resolve("config"));
		SharedConstants.tryDetectVersion();
		ModList list = bare(ModList.class);
		set(list, ModList.class, "indexedMods", LOADED);
		set(list, ModList.class, "mods", new ArrayList<>());
		set(list, ModList.class, "sortedList", new ArrayList<>());
		set(list, ModList.class, "modFiles", new ArrayList<>());
		set(null, ModList.class, "INSTANCE", list);
		Object fml = get(null, net.minecraftforge.fml.loading.FMLConfig.class, "INSTANCE");
		var values = com.electronwill.nightconfig.core.file.CommentedFileConfig.of(dir.resolve("config/fml.toml").toFile());
		values.set("defaultConfigPath", "defaultconfigs");
		set(fml, net.minecraftforge.fml.loading.FMLConfig.class, "configData", values);
		// events have no listener list without the mod loader's class changes, so nobody listens here
		set(null, net.minecraftforge.common.MinecraftForge.class, "EVENT_BUS", bus());
		for (String mod : mods) LOADED.put(mod, container(mod));
		Bootstrap.bootStrap();
		// dropped items are entities, which ask how many fluid types there are
		set(null, net.minecraftforge.fluids.FluidType.class, "SIZE", net.minecraftforge.common.util.Lazy.of(() -> 8));
		for (var type : List.of(net.minecraftforge.common.ForgeMod.EMPTY_TYPE, net.minecraftforge.common.ForgeMod.WATER_TYPE,
				net.minecraftforge.common.ForgeMod.LAVA_TYPE)) {
			set(type, RegistryObject.class, "value", new net.minecraftforge.fluids.FluidType(net.minecraftforge.fluids.FluidType.Properties.create()));
		}
		for (Registry<?> r : Registry.REGISTRY) {
			if (r instanceof MappedRegistry<?> m) m.unfreeze();
		}
		for (Object r : ((Map<?, ?>) get(RegistryManager.ACTIVE, RegistryManager.class, "registries")).values()) {
			((ForgeRegistry<?>) r).unfreeze();
		}
	}

	private static ModContainer container(String mod) throws ReflectiveOperationException {
		FMLModContainer c = bare(FMLModContainer.class);
		set(c, ModContainer.class, "modId", mod);
		set(c, ModContainer.class, "namespace", mod);
		set(c, ModContainer.class, "configs", new java.util.EnumMap<>(net.minecraftforge.fml.config.ModConfig.Type.class));
		set(c, ModContainer.class, "extensionPoints", new HashMap<>());
		set(c, ModContainer.class, "configHandler", java.util.Optional.empty());
		set(c, FMLModContainer.class, "eventBus", bus());
		Constructor<FMLJavaModLoadingContext> make = FMLJavaModLoadingContext.class.getDeclaredConstructor(FMLModContainer.class);
		make.setAccessible(true);
		FMLJavaModLoadingContext context = make.newInstance(c);
		set(c, ModContainer.class, "contextExtension", (Supplier<Object>) () -> context);
		return c;
	}

	/** A bus that only takes note of the registers put on it. */
	private static IEventBus bus() {
		InvocationHandler notes = (proxy, method, args) -> {
			if (method.getName().equals("register") && args[0].getClass().getName().endsWith("DeferredRegister$EventDispatcher")) {
				WAITING.add((DeferredRegister<?>) get(args[0], args[0].getClass(), "register"));
			}
			return method.getReturnType() == boolean.class ? (Object) false : null;
		};
		return (IEventBus) Proxy.newProxyInstance(Game.class.getClassLoader(), new Class<?>[]{IEventBus.class}, notes);
	}

	interface Loading {
		void run() throws Throwable;
	}

	/** Runs {@code body} as {@code mod} being constructed; {@link #fill} makes what it registered. */
	static void load(String mod, Loading body) throws Throwable {
		ModLoadingContext.get().setActiveContainer(LOADED.get(mod));
		FMLJavaModLoadingContext context = (FMLJavaModLoadingContext) ((Supplier<?>) get(LOADED.get(mod), ModContainer.class, "contextExtension")).get();
		set(ModLoadingContext.get(), ModLoadingContext.class, "languageExtension", context);
		body.run();
	}

	static void init(String... classes) throws ClassNotFoundException {
		for (String c : classes) Class.forName(c, true, Game.class.getClassLoader());
	}

	/** What the game does at registration, in its order: blocks, then all else with items and block entity types first. */
	static void fill() throws ReflectiveOperationException {
		List<ResourceLocation> order = new ArrayList<>(List.of(new ResourceLocation("block"), new ResourceLocation("fluid"), new ResourceLocation("item"),
				new ResourceLocation("sound_event"), new ResourceLocation("block_entity_type")));
		for (DeferredRegister<?> d : WAITING) if (!order.contains(d.getRegistryName())) order.add(d.getRegistryName());
		for (ResourceLocation key : order) {
			for (DeferredRegister<?> d : List.copyOf(WAITING)) {
				if (!d.getRegistryName().equals(key)) continue;
				Map<?, ?> entries = (Map<?, ?>) get(d, DeferredRegister.class, "entries");
				for (Map.Entry<?, ?> e : List.copyOf(entries.entrySet())) register(key, (RegistryObject<?>) e.getKey(), (Supplier<?>) e.getValue());
			}
			for (Object r : REGISTRATES) registrate(r, key);
		}
		WAITING.clear();
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	static void register(ResourceLocation registry, RegistryObject<?> object, Supplier<?> maker) throws ReflectiveOperationException {
		IForgeRegistry forge = RegistryManager.ACTIVE.getRegistry(registry);
		Registry vanilla = Registry.REGISTRY.get(registry);
		if (forge == null && vanilla == null) return;
		Object made;
		try {
			made = maker.get();
			if (forge != null) forge.register(object.getId(), made);
			else Registry.register(vanilla, object.getId(), made);
		} catch (Throwable t) {
			MISSING.add(object.getId() + ": " + t);
			return;
		}
		if (forge != null) {
			Method m = RegistryObject.class.getDeclaredMethod("updateReference", IForgeRegistry.class);
			m.setAccessible(true);
			m.invoke(object, forge);
		} else {
			set(object, RegistryObject.class, "value", made);
			set(object, RegistryObject.class, "holder", vanilla.getHolder(ResourceKey.create(vanilla.key(), object.getId())).orElse(null));
		}
	}

	private static final List<Object> REGISTRATES = new ArrayList<>();

	static void registrate(Object registrate) {
		REGISTRATES.add(registrate);
	}

	@SuppressWarnings("unchecked")
	private static void registrate(Object registrate, ResourceLocation key) throws ReflectiveOperationException {
		var all = (com.google.common.collect.Table<String, ResourceKey<?>, Object>) get(registrate, registrate.getClass(), "registrations");
		IForgeRegistry<?> registry = RegistryManager.ACTIVE.getRegistry(key);
		for (Map.Entry<String, Object> e : all.column(ResourceKey.createRegistryKey(key)).entrySet()) {
			Method m = e.getValue().getClass().getDeclaredMethod("register", IForgeRegistry.class);
			m.setAccessible(true);
			try {
				m.invoke(e.getValue(), registry);
			} catch (java.lang.reflect.InvocationTargetException t) {
				MISSING.add(e.getKey() + ": " + t.getCause());
			}
		}
	}

	/** What a mod could not register without the game. */
	static final List<String> MISSING = new ArrayList<>();

	static Block block(String id) {
		ResourceLocation key = new ResourceLocation(id);
		if (!ForgeRegistries.BLOCKS.containsKey(key)) throw new IllegalStateException("no block " + id);
		return ForgeRegistries.BLOCKS.getValue(key);
	}

	static void tags(Map<TagKey<Block>, List<Block>> tags) throws ReflectiveOperationException {
		Map<TagKey<Block>, List<Holder<Block>>> named = new HashMap<>();
		Map<Block, List<TagKey<Block>>> of = new HashMap<>();
		tags.forEach((tag, blocks) -> {
			named.put(tag, blocks.stream().map(b -> (Holder<Block>) b.builtInRegistryHolder()).toList());
			blocks.forEach(b -> of.computeIfAbsent(b, k -> new ArrayList<>()).add(tag));
		});
		Registry.BLOCK.resetTags();
		Registry.BLOCK.bindTags(named);
		Method m = Holder.Reference.class.getDeclaredMethod("bindTags", Collection.class);
		m.setAccessible(true);
		for (Block b : Registry.BLOCK) m.invoke(b.builtInRegistryHolder(), of.getOrDefault(b, List.of()));
	}

	// ── the level ──

	static World world(boolean client) {
		World w = bare(World.class);
		w.start(client);
		return w;
	}

	/** One real chunk at 0, 0; the block changing code is the game's own. */
	public static class World extends ServerLevel {

		LevelChunk chunk;
		RegistryAccess access;
		Holder<DimensionType> kind;
		Chunks chunks;
		LevelTicks<Block> ticks;
		LevelTicks<net.minecraft.world.level.material.Fluid> fluidTicks;
		RandomSource dice;
		/** Every entity put in the level: dropped items above all. */
		List<Entity> spawned;
		/** Changed positions, sent to clients and told to the neighbors. */
		List<BlockPos> sent, told;
		List<SoundEvent> sounds;

		/** A place this level does not let change. */
		BlockPos refuse;

		World() {
			super(null, null, null, null, null, null, null, false, 0, List.of(), false);
		}

		void start(boolean client) {
			access = RegistryAccess.BUILTIN.get();
			kind = BuiltinRegistries.DIMENSION_TYPE.getHolderOrThrow(BuiltinDimensionTypes.OVERWORLD);
			dice = RandomSource.create(1);
			spawned = new ArrayList<>();
			sent = new ArrayList<>();
			told = new ArrayList<>();
			sounds = new ArrayList<>();
			Supplier<ProfilerFiller> profiler = () -> InactiveProfiler.INSTANCE;
			set(this, Level.class, "isClientSide", client);
			set(this, Level.class, "thread", Thread.currentThread());
			set(this, Level.class, "profiler", profiler);
			set(this, Level.class, "random", dice);
			set(this, Level.class, "capturedBlockSnapshots", new ArrayList<>());
			set(this, Level.class, "blockEntityTickers", new ArrayList<TickingBlockEntity>());
			set(this, Level.class, "pendingBlockEntityTickers", new ArrayList<TickingBlockEntity>());
			set(this, Level.class, "pendingFreshBlockEntities", new java.util.HashSet<>());
			set(this, Level.class, "freshBlockEntities", new java.util.HashSet<>());
			set(this, Level.class, "levelData", bare(net.minecraft.world.level.storage.PrimaryLevelData.class));
			set(this, Level.class, "dimension", Level.OVERWORLD);
			set(this, Level.class, "neighborUpdater", new net.minecraft.world.level.redstone.InstantNeighborUpdater(this));
			set(this, ServerLevel.class, "navigatingMobs", new it.unimi.dsi.fastutil.objects.ObjectOpenHashSet<>());
			ticks = new LevelTicks<>(c -> true, profiler);
			fluidTicks = new LevelTicks<>(c -> true, profiler);
			chunks = bare(Chunks.class);
			chunks.light = bare(Light.class);
			chunk = new LevelChunk(this, new ChunkPos(0, 0));
			chunk.setFullStatus(() -> net.minecraft.server.level.ChunkHolder.FullChunkStatus.TICKING);
			chunk.registerTickContainerInLevel(this);
			chunk.setLoaded(true);
		}

		@Override
		public boolean setBlock(BlockPos pos, BlockState state, int flags, int depth) {
			return !pos.equals(refuse) && super.setBlock(pos, state, flags, depth);
		}

		/** Nobody's spawn protection or claim. */
		@Override
		public boolean mayInteract(Player player, BlockPos pos) {
			return !closed;
		}

		boolean closed;

		/** Null: no recipes. */
		net.minecraft.world.item.crafting.RecipeManager recipes;

		@Override
		public ChunkAccess getChunk(int x, int z, ChunkStatus status, boolean load) {
			return chunk;
		}

		@Override
		public LevelChunk getChunk(int x, int z) {
			return chunk;
		}

		@Override
		public boolean hasChunk(int x, int z) {
			return true;
		}

		@Override
		public ServerChunkCache getChunkSource() {
			return chunks;
		}

		@Override
		public RegistryAccess registryAccess() {
			return access;
		}

		@Override
		public DimensionType dimensionType() {
			return kind.value();
		}

		@Override
		public Holder<DimensionType> dimensionTypeRegistration() {
			return kind;
		}

		@Override
		public LevelTicks<Block> getBlockTicks() {
			return ticks;
		}

		@Override
		public LevelTicks<net.minecraft.world.level.material.Fluid> getFluidTicks() {
			return fluidTicks;
		}

		@Override
		public long nextSubTickCount() {
			return 1;
		}

		@Override
		public long getGameTime() {
			return 100;
		}

		@Override
		public long getDayTime() {
			return 100;
		}

		@Override
		public RandomSource getRandom() {
			return dice;
		}

		@Override
		public boolean addFreshEntity(Entity entity) {
			spawned.add(entity);
			return true;
		}

		@Override
		public void sendBlockUpdated(BlockPos pos, BlockState old, BlockState now, int flags) {
			sent.add(pos.immutable());
		}

		@Override
		public void blockUpdated(BlockPos pos, Block block) {
			told.add(pos.immutable());
			super.blockUpdated(pos, block);
		}

		@Override
		public void gameEvent(GameEvent event, Vec3 pos, GameEvent.Context context) {
		}

		@Override
		public void playSound(Player player, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch) {
			sounds.add(sound);
		}

		@Override
		public void playSeededSound(Player player, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, long seed) {
			sounds.add(sound);
		}

		@Override
		public void levelEvent(Player player, int type, BlockPos pos, int data) {
		}

		@Override
		public void onBlockStateChange(BlockPos pos, BlockState old, BlockState now) {
		}

		/** Null until {@link #serve}: most blocks ask nothing of a server. */
		MinecraftServer server;
		net.minecraft.world.level.storage.DimensionDataStorage saved;

		@Override
		public MinecraftServer getServer() {
			return server;
		}

		@Override
		public net.minecraft.world.level.storage.DimensionDataStorage getDataStorage() {
			return saved;
		}

		/** Gives the level a server of its own and an empty saved data store, for mods that keep lists there. */
		void serve(java.nio.file.Path dir) {
			saved = new net.minecraft.world.level.storage.DimensionDataStorage(dir.toFile(), null);
			server = bare(net.minecraft.server.dedicated.DedicatedServer.class);
			set(server, MinecraftServer.class, "levels", new HashMap<>(Map.of(Level.OVERWORLD, this)));
			set(null, net.minecraftforge.server.ServerLifecycleHooks.class, "currentServer", server);
		}

		@Override
		public net.minecraft.world.level.GameRules getGameRules() {
			return RULES;
		}

		@Override
		public Holder<net.minecraft.world.level.biome.Biome> getBiome(BlockPos pos) {
			return BuiltinRegistries.BIOME.getHolderOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
		}

		@Override
		public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
			return recipes != null ? recipes : new net.minecraft.world.item.crafting.RecipeManager(net.minecraftforge.common.crafting.conditions.ICondition.IContext.EMPTY);
		}

		@Override
		public String toString() {
			return "test world";
		}

		/** Items lying around. */
		List<String> dropped() {
			return spawned.stream().map(e -> e instanceof ItemEntity i ? i.getItem().toString() : e.toString()).toList();
		}

		/** Puts the parts down without their placing code. */
		void lay(BlockPos pos, BlockState state) {
			setBlock(pos, state, 2 | 16);
		}
	}

	static final net.minecraft.world.level.GameRules RULES = new net.minecraft.world.level.GameRules();

	static class Chunks extends ServerChunkCache {
		Light light;

		Chunks() {
			super(null, null, null, null, null, null, 0, 0, false, null, null, null);
		}

		@Override
		public net.minecraft.server.level.ThreadedLevelLightEngine getLightEngine() {
			return light;
		}

		@Override
		public boolean hasChunk(int x, int z) {
			return true;
		}

		@Override
		public void blockChanged(BlockPos pos) {
		}
	}

	static class Light extends net.minecraft.server.level.ThreadedLevelLightEngine {
		Light() {
			super(null, null, false, null, null);
		}

		@Override
		public void checkBlock(BlockPos pos) {
		}

		@Override
		public void updateSectionStatus(SectionPos pos, boolean empty) {
		}
	}
}
