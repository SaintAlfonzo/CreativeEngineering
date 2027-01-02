// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import com.SaintAlfonzo.creativepreview.shared.BuiltInPacks;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

/**
 * Creative Preview: sections of the world previews as dimensions, for looking at in a stripped instance
 * (feature_writeup/plan_rivers.md section 8). Commands: /cpreview list | go | pregen | status | stop | speed.
 */
@Mod(CreativePreview.ID)
public final class CreativePreview {
	public static final String ID = "creativepreview";
	static final Logger LOG = LogUtils.getLogger();

	public CreativePreview() {
		PreviewWorlds.load();
		IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
		bus.addListener((RegisterEvent e) -> e.register(Registry.CHUNK_GENERATOR_REGISTRY, new ResourceLocation(ID, "world"), () -> PreviewGenerator.CODEC));
		bus.addListener((AddPackFindersEvent e) -> BuiltInPacks.addMemory(e, PackType.SERVER_DATA, ID + "_worlds", "One dimension per world file", Pack.Position.TOP, PreviewWorlds::dimensions));
		MinecraftForge.EVENT_BUS.addListener(CreativePreview::commands);
		MinecraftForge.EVENT_BUS.addListener(CreativePreview::quiet);
		MinecraftForge.EVENT_BUS.addListener(CreativePreview::arrive);
	}

	/** No creatures, no weather, always noon, and no random growth: nothing may disturb the laid water. */
	private static void quiet(ServerStartedEvent event) {
		MinecraftServer s = event.getServer();
		if (PreviewWorlds.all().isEmpty()) return;
		GameRules r = s.getGameRules();
		for (GameRules.Key<GameRules.BooleanValue> k : java.util.List.of(GameRules.RULE_DOMOBSPAWNING, GameRules.RULE_DAYLIGHT, GameRules.RULE_WEATHER_CYCLE, GameRules.RULE_DOFIRETICK, GameRules.RULE_DO_PATROL_SPAWNING, GameRules.RULE_DO_TRADER_SPAWNING, GameRules.RULE_DOINSOMNIA)) r.getRule(k).set(false, s);
		r.getRule(GameRules.RULE_RANDOMTICKING).set(0, s);
		s.overworld().setDayTime(6000);
	}

	/**
	 * Who stands in the empty overworld waits there while a world is being generated, so that nothing else is loaded, and is
	 * brought to the first preview world once all are finished (RIV-154).
	 */
	private static void arrive(PlayerEvent.PlayerLoggedInEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer p) || p.level.dimension() != Level.OVERWORLD || PreviewWorlds.all().isEmpty()) return;
		p.setGameMode(GameType.SPECTATOR);
		java.util.List<PreviewWorld> open = PreviewWorlds.all().values().stream().filter(w -> !Pregen.finished(p.server, w)).toList();
		if (open.isEmpty()) go(p, PreviewWorlds.all().values().iterator().next());
		else {
			for (PreviewWorld w : open) p.displayClientMessage(Component.literal(Pregen.start(p.server, w.name)), false);
			p.displayClientMessage(Component.literal("Wait here, nothing else is loaded. When it is finished: /cpreview go " + open.get(0).name), false);
		}
		p.displayClientMessage(Component.literal("/cpreview go <world> | speed <1 to 40> | pregen <world> | status | stop | list"), false);
	}

	private static void go(ServerPlayer p, PreviewWorld w) {
		ServerLevel level = p.server.getLevel(PreviewWorlds.key(w.name));
		if (level == null) return;
		p.setGameMode(GameType.SPECTATOR);
		p.teleportTo(level, w.lookX + .5, Math.max(w.ground.at(w.lookX, w.lookZ), 62) + 45, w.lookZ + .5, p.getYRot(), 40);
		speed(p, 4);
	}

	private static void speed(ServerPlayer p, float times) {
		p.getAbilities().setFlyingSpeed(.05f * times);
		p.onUpdateAbilities();
	}

	private static RequiredArgumentBuilder<CommandSourceStack, String> world(com.mojang.brigadier.Command<CommandSourceStack> run) {
		return Commands.argument("world", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(PreviewWorlds.all().keySet(), b)).executes(c -> {
			if (PreviewWorlds.get(StringArgumentType.getString(c, "world")) != null) return run.run(c);
			c.getSource().sendFailure(Component.literal("Worlds: " + String.join(", ", PreviewWorlds.all().keySet())));
			return 0;
		});
	}

	private static int say(CommandContext<CommandSourceStack> c, String text) {
		c.getSource().sendSuccess(Component.literal(text), false);
		return 1;
	}

	private static void commands(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("cpreview")
				.then(Commands.literal("list").executes(c -> {
					for (PreviewWorld w : PreviewWorlds.all().values()) say(c, w.name + ": " + w.chunks + " chunks, x " + w.minX * 16 + " to " + (w.minX + w.sizeX) * 16 + ", z " + w.minZ * 16 + " to " + (w.minZ + w.sizeZ) * 16);
					return 1;
				}))
				.then(Commands.literal("go").then(world(c -> {
					go(c.getSource().getPlayerOrException(), PreviewWorlds.get(StringArgumentType.getString(c, "world")));
					return 1;
				})))
				.then(Commands.literal("pregen").then(world(c -> say(c, Pregen.start(c.getSource().getServer(), StringArgumentType.getString(c, "world"))))))
				.then(Commands.literal("status").executes(c -> say(c, Pregen.status())))
				.then(Commands.literal("stop").executes(c -> say(c, Pregen.stop())))
				.then(Commands.literal("speed").then(Commands.argument("times", FloatArgumentType.floatArg(1, 40)).executes(c -> {
					speed(c.getSource().getPlayerOrException(), FloatArgumentType.getFloat(c, "times"));
					return 1;
				}))));
	}
}
