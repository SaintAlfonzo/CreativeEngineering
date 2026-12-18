// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.afk;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * The AFK test (row misc-gameplay #11, brief misc_2026-12-17 section 10; D113): a player idle for {@code [afk] idleMinutes}
 * gets a 3 x 3 item test ({@link AfkPuzzle}). While it is open mobs lose them and pick no new target, and the chunks around
 * them unload ({@code mixin/AfkSkipPlayerMixin}, {@code mixin/IPAfkChunkLoaderMixin}). Ignored for {@code ignoreSeconds} the
 * player is AFK: "[AFK]" in the tab list, counted as asleep while somebody really sleeps ({@code mixin/AfkSleepStatusMixin}),
 * no experience orbs and no fishing catch. A right answer, the {@code maxFailures}th wrong one, death, leaving or a hit by
 * a player ends it.
 *
 * <p>Bots and fake players (any subclass of ServerPlayer), creative and spectator players and clients without the channel are
 * never tested by themselves; {@code /afktest start} works on anybody. The right bits never leave the server; an answer
 * counts only for the open test's id, at most one per second.
 */
@Mod.EventBusSubscriber(modid = CreativeCompat.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AfkTests {

	private static final String VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeCompat.MOD_ID, "afk"), () -> VERSION, v -> true, v -> true);

	private static final long ANSWER_GAP_MS = 1000;
	private static final double MOB_RANGE = 64;

	public enum State { NONE, TESTING, AFK }

	private static final class Session {
		State state = State.TESTING;
		int id;
		AfkPuzzle puzzle;
		int failures;
		long started;
		long lastAnswer;
	}

	private static final class Activity {
		Vec3 pos = Vec3.ZERO;
		float yaw, pitch;
		long last = Util.getMillis();
	}

	private static final Map<UUID, Session> SESSIONS = new HashMap<>();
	private static final Map<UUID, Activity> ACTIVITY = new HashMap<>();
	private static final Map<UUID, AfkHold> HOLDS = new HashMap<>();
	private static final TicketType<ChunkPos> HOLD = TicketType.create("creativecompat_afk", Comparator.comparingLong(ChunkPos::toLong));
	private static final Random RANDOM = new Random();
	private static int nextId = 1;

	private AfkTests() {}

	// ---- messages ----------------------------------------------------------------------------------------------------

	/** To the client: a test (also the next one after a wrong answer). */
	public record Start(int id, String kind, List<ItemStack> items, int secondsLeft) {}

	/** To the server: the slots the player picked. */
	public record Answer(int id, int bits) {}

	/** To the client: the test is over. */
	public record End() {}

	public static void register() {
		CHANNEL.messageBuilder(Start.class, 0, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((m, buf) -> {
					buf.writeVarInt(m.id).writeUtf(m.kind).writeVarInt(m.secondsLeft);
					for (ItemStack stack : m.items) buf.writeItem(stack);
				})
				.decoder(buf -> {
					int id = buf.readVarInt();
					String kind = buf.readUtf(32);
					int seconds = buf.readVarInt();
					List<ItemStack> items = new ArrayList<>();
					for (int i = 0; i < AfkPuzzle.SIZE; i++) items.add(buf.readItem());
					return new Start(id, kind, items, seconds);
				})
				.consumerMainThread(AfkTests::onStartMessage)
				.add();
		CHANNEL.messageBuilder(Answer.class, 1, NetworkDirection.PLAY_TO_SERVER)
				.encoder((m, buf) -> buf.writeVarInt(m.id).writeVarInt(m.bits))
				.decoder(buf -> new Answer(buf.readVarInt(), buf.readVarInt()))
				.consumerMainThread((m, context) -> {
					ServerPlayer player = context.get().getSender();
					if (player != null) answer(player, m.id, m.bits);
				})
				.add();
		CHANNEL.messageBuilder(End.class, 2, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((m, buf) -> {})
				.decoder(buf -> new End())
				.consumerMainThread(AfkTests::onEndMessage)
				.add();
	}

	/** Client side only: the screen classes load only there. */
	private static void onStartMessage(Start m, Supplier<NetworkEvent.Context> context) {
		net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
				() -> () -> com.SaintAlfonzo.creativecompat.client.AfkScreen.show(m));
	}

	private static void onEndMessage(End m, Supplier<NetworkEvent.Context> context) {
		net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
				() -> com.SaintAlfonzo.creativecompat.client.AfkScreen::close);
	}

	// ---- state -------------------------------------------------------------------------------------------------------

	public static State state(Player player) {
		Session s = SESSIONS.get(player.getUUID());
		return s == null ? State.NONE : s.state;
	}

	/** A test is open (also once AFK). */
	public static boolean testing(Player player) {
		return SESSIONS.containsKey(player.getUUID());
	}

	public static boolean afk(Player player) {
		return state(player) == State.AFK;
	}

	public static void start(ServerPlayer player) {
		boolean was = testing(player);
		Session s = SESSIONS.computeIfAbsent(player.getUUID(), u -> new Session());
		s.state = State.TESTING;
		s.failures = 0;
		s.started = Util.getMillis();
		s.lastAnswer = 0;
		// a container with items on the cursor is closed by the server first, as on leaving
		if (player.containerMenu != player.inventoryMenu) player.closeContainer();
		dropTargets(player);
		send(player, s);
		if (!was) chunksChanged(player);
	}

	private static void send(ServerPlayer player, Session s) {
		s.id = nextId++;
		s.puzzle = AfkPuzzle.make(RANDOM);
		List<ItemStack> items = new ArrayList<>();
		for (String id : s.puzzle.items) items.add(new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(id))));
		int left = Math.max(0, CompatConfig.AFK.ignoreSeconds.get() - (int) ((Util.getMillis() - s.started) / 1000));
		if (CHANNEL.isRemotePresent(player.connection.getConnection())) {
			CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Start(s.id, s.puzzle.kind, items, left));
		}
	}

	/** From the client: counts only for the open test, at most one a second. */
	static void answer(ServerPlayer player, int id, int bits) {
		Session s = SESSIONS.get(player.getUUID());
		long now = Util.getMillis();
		if (s == null || s.id != id || now - s.lastAnswer < ANSWER_GAP_MS) return;
		s.lastAnswer = now;
		judge(player, s, s.puzzle.right(bits));
	}

	private static void judge(ServerPlayer player, Session s, boolean right) {
		if (right) {
			end(player);
			return;
		}
		s.failures++;
		if (s.failures >= CompatConfig.AFK.maxFailures.get()) end(player);
		else send(player, s);
	}

	public static void end(ServerPlayer player) {
		Session s = SESSIONS.remove(player.getUUID());
		if (s == null) return;
		ACTIVITY.computeIfAbsent(player.getUUID(), u -> new Activity()).last = Util.getMillis();
		if (CHANNEL.isRemotePresent(player.connection.getConnection())) CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new End());
		if (s.state == State.AFK) player.refreshTabListName();
		chunksChanged(player);
	}

	private static void markAfk(ServerPlayer player, Session s) {
		if (s.state == State.AFK) return;
		s.state = State.AFK;
		player.refreshTabListName();
	}

	/**
	 * The chunk tracking reads ChunkMap.skipPlayer again (AfkSkipPlayerMixin), and the 3 x 3 chunks around a player in the
	 * test get a ticket of their own. Skipping drops the player's own ticket, and Immersive Portals adds none for chunks it
	 * had already sent as directly loaded (its loader of IPAfkChunkLoaderMixin), so the player's chunk unloaded under
	 * them (SQ-AFK-03, r1221c).
	 */
	private static void chunksChanged(ServerPlayer player) {
		release(player.getUUID());
		if (skipChunks(player) && player.level instanceof ServerLevel level) hold(player, level);
		if (player.level instanceof ServerLevel level) level.getChunkSource().move(player);
	}

	private static void hold(ServerPlayer player, ServerLevel level) {
		ChunkPos pos = player.chunkPosition();
		level.getChunkSource().addRegionTicket(HOLD, pos, AfkHold.RADIUS, pos);
		HOLDS.put(player.getUUID(), new AfkHold(level, pos));
	}

	private static void release(UUID player) {
		AfkHold h = HOLDS.remove(player);
		if (h != null) h.level().getChunkSource().removeRegionTicket(HOLD, h.pos(), AfkHold.RADIUS, h.pos());
	}

	/** The held chunks follow a player in the test who is moved, or changes dimension. */
	private static void followHold(ServerPlayer player) {
		AfkHold h = HOLDS.get(player.getUUID());
		if (h != null && !h.at(player.level, player.chunkPosition())) chunksChanged(player);
	}

	private static void dropTargets(ServerPlayer player) {
		for (Mob mob : player.level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(MOB_RANGE), m -> m.getTarget() == player)) {
			mob.setTarget(null);
		}
	}

	/** The chunks of a player in the test are not tracked (config unloadChunks). */
	public static boolean skipChunks(ServerPlayer player) {
		return testing(player) && CompatConfig.SPEC.isLoaded() && CompatConfig.AFK.unloadChunks.get();
	}

	// ---- events ------------------------------------------------------------------------------------------------------

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % 20 != 0 || !CompatConfig.SPEC.isLoaded()) return;
		long now = Util.getMillis();
		long idle = CompatConfig.AFK.idleMinutes.get() * 60_000L, ignore = CompatConfig.AFK.ignoreSeconds.get() * 1000L;
		for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
			Activity a = ACTIVITY.computeIfAbsent(player.getUUID(), u -> new Activity());
			if (player.getYRot() != a.yaw || player.getXRot() != a.pitch || player.position().distanceToSqr(a.pos) > 0.01) {
				a.yaw = player.getYRot();
				a.pitch = player.getXRot();
				a.pos = player.position();
				a.last = now;
			}
			a.last = Math.max(a.last, player.getLastActionTime());
			Session s = SESSIONS.get(player.getUUID());
			if (s != null) {
				if (s.state == State.TESTING && now - s.started >= ignore) markAfk(player, s);
				followHold(player);
			} else if (idle > 0 && now - a.last >= idle && selfTested(player)) {
				start(player);
			}
		}
	}

	private static boolean selfTested(ServerPlayer player) {
		return player.getClass() == ServerPlayer.class && !player.isSpectator() && !player.isCreative()
				&& CHANNEL.isRemotePresent(player.connection.getConnection());
	}

	@SubscribeEvent
	public static void onTarget(LivingChangeTargetEvent event) {
		if (event.getNewTarget() instanceof Player player && testing(player)) event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onDeath(LivingDeathEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) end(player);
	}

	@SubscribeEvent
	public static void onHitByPlayer(AttackEntityEvent event) {
		if (event.getTarget() instanceof ServerPlayer target && event.getEntity() != target) end(target);
	}

	@SubscribeEvent
	public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		SESSIONS.remove(event.getEntity().getUUID());
		release(event.getEntity().getUUID());
		ACTIVITY.remove(event.getEntity().getUUID());
	}

	@SubscribeEvent
	public static void onStopped(ServerStoppedEvent event) {
		SESSIONS.clear();
		ACTIVITY.clear();
		HOLDS.clear();
	}

	@SubscribeEvent
	public static void onXp(PlayerXpEvent.PickupXp event) {
		if (afk(event.getEntity())) event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onFished(ItemFishedEvent event) {
		if (afk(event.getEntity())) event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onTabName(PlayerEvent.TabListNameFormat event) {
		if (!afk(event.getEntity())) return;
		Component name = event.getDisplayName() != null ? event.getDisplayName() : event.getEntity().getDisplayName();
		event.setDisplayName(name.copy().append(Component.translatable("afk.creativecompat.tab").withStyle(ChatFormatting.GRAY)));
	}

	// ---- command -----------------------------------------------------------------------------------------------------

	@SubscribeEvent
	public static void onCommands(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("afktest").requires(s -> s.hasPermission(2))
				.then(Commands.literal("start").then(Commands.argument("player", EntityArgument.player())
						.executes(c -> run(c, p -> start(p)))))
				.then(Commands.literal("status").then(Commands.argument("player", EntityArgument.player())
						.executes(c -> run(c, p -> {}))))
				.then(Commands.literal("timeout").then(Commands.argument("player", EntityArgument.player())
						.executes(c -> run(c, p -> {
							Session s = SESSIONS.get(p.getUUID());
							if (s != null) markAfk(p, s);
						}))))
				.then(Commands.literal("answer").then(Commands.argument("player", EntityArgument.player())
						.then(Commands.literal("right").executes(c -> run(c, p -> byCommand(p, true))))
						.then(Commands.literal("wrong").executes(c -> run(c, p -> byCommand(p, false)))))));
	}

	private static void byCommand(ServerPlayer player, boolean right) {
		Session s = SESSIONS.get(player.getUUID());
		if (s != null) judge(player, s, right);
	}

	private static int run(CommandContext<CommandSourceStack> c, java.util.function.Consumer<ServerPlayer> action) throws CommandSyntaxException {
		ServerPlayer player = EntityArgument.getPlayer(c, "player");
		action.accept(player);
		Session s = SESSIONS.get(player.getUUID());
		String line = String.format(Locale.ROOT, "[afktest] %s state=%s failures=%d", player.getGameProfile().getName(),
				s == null ? "none" : s.state.name().toLowerCase(Locale.ROOT), s == null ? 0 : s.failures);
		c.getSource().sendSuccess(Component.literal(line), false);
		return 1;
	}

	/** For the sleep count: is this player AFK (and not asleep or a spectator). */
	public static boolean countsAsleep(@Nullable Player player) {
		return player != null && !player.isSpectator() && !player.isSleeping() && afk(player);
	}
}
