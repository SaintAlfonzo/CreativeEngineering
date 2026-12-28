package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativecommon.effect.SteadyRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig.SpeedFormat;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/**
 * WTHIT plugin: a "Run Speed" line in the look-at overlay, the walk speed that block gives
 * ({@link RunSpeed}), tuned by AtmosphereConfig {@code [surface.wthit]}. Pass-through blocks get Walk Through,
 * Fall Through and Neighbors lines instead ({@link PassThroughFormat}, switch {@code passThrough}). Client-only, declared in
 * {@code waila_plugins.json} (loaded only when BlockRunner is present). No server data: frames
 * sync their camo to clients already. A viewer with Steady ({@link SteadyRules}) sees no value below 1.00.
 */
public final class WthitRunSpeed implements IWailaClientPlugin, IBlockComponentProvider {

	private static final ResourceLocation LINE = new ResourceLocation(CreativeAtmosphere.MOD_ID, "run_speed");

	private static boolean listening;

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.body(this, Block.class);
		if (!listening) {
			listening = true;
			// tier names are cached per block; a tag reload (join, /reload) can move blocks between tiers
			MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TagsUpdatedEvent.class,
					event -> RunSpeed.clearTierCache());
		}
	}

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		AtmosphereConfig.Surface.Wthit cfg = AtmosphereConfig.SURFACE.wthit;
		if (!cfg.enabled.get()) {
			return;
		}
		if (cfg.passThrough.get() && passThrough(tooltip, accessor, cfg)) {
			return;
		}
		RunSpeed.Info info = RunSpeed.at(accessor.getLevel(), accessor.getPosition(), accessor.getBlockState(),
				accessor.getPlayer());
		double factor = info == null ? 1.0 : forViewer(info.factor(), accessor.getPlayer());
		if (info == null
				|| cfg.hideUntyped.get() && !info.typed()
				|| cfg.hideNormal.get() && RunSpeed.isNormal(factor)) {
			return;
		}
		MutableComponent line = Component.translatable("creativeengineering.wthit.run_speed",
				RunSpeed.format(factor, cfg.format.get()));
		if (cfg.showTier.get()) {
			List<Component> parts = new ArrayList<>();
			if (info.tier() != null) {
				parts.add(Component.translatable("creativeengineering.surface.tier." + info.tier().key()));
			}
			if (info.source() == RunSpeed.Source.NATIVE || info.source() == RunSpeed.Source.IN_BLOCK) {
				parts.add(Component.translatable("creativeengineering.wthit.run_speed.source."
						+ info.source().name().toLowerCase(Locale.ROOT)));
			}
			for (RunSpeed.Note note : info.notes()) {
				parts.add(Component.translatable("creativeengineering.wthit.run_speed."
						+ note.name().toLowerCase(Locale.ROOT)));
			}
			if (!parts.isEmpty()) {
				MutableComponent detail = Component.literal(" (");
				for (int i = 0; i < parts.size(); i++) {
					if (i > 0) {
						detail.append(", ");
					}
					detail.append(parts.get(i));
				}
				line.append(detail.append(")").withStyle(ChatFormatting.GRAY));
			}
		}
		tooltip.setLine(LINE, line);
	}

	/** What {@code factor} is for the viewer: Steady keeps speed gains only. */
	private static double forViewer(double factor, Player viewer) {
		return factor < 1.0 && viewer != null && SteadyRules.isSteady(viewer) ? 1.0 : factor;
	}

	private static final ResourceLocation WALK = new ResourceLocation(CreativeAtmosphere.MOD_ID, "pass_walk");
	private static final ResourceLocation FALL = new ResourceLocation(CreativeAtmosphere.MOD_ID, "pass_fall");
	private static final ResourceLocation NEIGHBOURS = new ResourceLocation(CreativeAtmosphere.MOD_ID, "pass_neighbours");
	private static final String KEY = "creativecompat.wthit.pass_through.";

	/**
	 * Pass-through lines (plan_passthrough.md 6, {@link PassThroughFormat}) for a block in a non-inert tier, with the
	 * server's values. True when the block is in such a tier: it then gets these lines or none (below its growth rule,
	 * the viewer exempt or the owner of a SecurityCraft web), never the Run Speed line. Counts neighbors once per
	 * overlay refresh, against the looked-at block.
	 */
	private static boolean passThrough(ITooltip tooltip, IBlockAccessor accessor, AtmosphereConfig.Surface.Wthit cfg) {
		PassValues values = PassValues.of(true);
		if (!values.enabled) return false;
		BlockState state = accessor.getBlockState();
		PassTier tier = PassThrough.tierOf(state);
		if (tier == null) return false;
		PassTier.Values v = values.tier(tier);
		Level level = accessor.getLevel();
		BlockPos pos = accessor.getPosition();
		Player player = accessor.getPlayer();
		// a tier that changes nothing (short grass): still walk-through, so the plain Walk Through line
		if (v.inert()) return plainWalk(tooltip, accessor, cfg, v, 0, 0);
		// snow layers seen in leather boots: the player stands on top, so the surface Run Speed line (snow tier)
		if (tier.layered() && player != null && SnowLayers.viewedFromTop(state, player, values)) return false;
		PassRule.Cell cell = PassThrough.cellAt(level, pos, state, values);
		if (cell == null && tier.layered()) {
			// leaf layers below minLayers: walked through without slowing
			if (PassThrough.openLayers(state)) {
				int[] l = PassThrough.layers(state);
				return plainWalk(tooltip, accessor, cfg, v, l[0], l[1]);
			}
			// snow too high (acts whole) or too low to walk through: the normal Run Speed line
			return false;
		}
		if (player != null && (PassThrough.exempt(player, tier, v, state) || PassOwner.ownerPasses(level, pos, state, player))) {
			return true;
		}
		if (cell == null) return true;
		int[] layers = tier.layered() ? PassThrough.layers(state) : new int[]{0, 0};
		// nothing here slows a steady viewer: the soil alone
		if (player != null && SteadyRules.isSteady(player)) return plainWalk(tooltip, accessor, cfg, v, layers[0], layers[1]);
		if (PassThrough.snowPile(state)) {
			// a snow pile: its whole layers (plan_cold_sweat.md 6.2 SN-H15)
			SnowPiles.Pile pile = SnowPiles.at(level, pos);
			if (pile != null) layers = new int[]{pile.layers(), PassThroughFormat.PILE};
		}

		RunSpeed.Soil soil = RunSpeed.soil(level, pos, player);
		double soilFactor = soil != null ? soil.info().factor() : 1.0;
		SpeedFormat format = cfg.format.get();
		for (PassThroughFormat.Line l : PassThroughFormat.lines(cell, v, soilFactor, cfg.hideNormal.get(),
				layers[0], layers[1])) {
			switch (l.kind()) {
				case WALK -> walkLine(tooltip, l, soil, cfg);
				case FALL -> {
					MutableComponent line = Component.translatable(KEY + "fall", l.stopped()
							? Component.translatable(KEY + "stopped").withStyle(ChatFormatting.RED)
							: RunSpeed.format(l.value(), format));
					notes(line, l);
					tooltip.setLine(FALL, line);
				}
				case NEIGHBOURS -> tooltip.setLine(NEIGHBOURS,
						Component.translatable(KEY + "neighbours", (int) l.value(), l.of()));
			}
		}
		return true;
	}

	/**
	 * The Walk Through line of a walk-through block that does not slow you ({@link PassThroughFormat#plainWalk}):
	 * the soil's speed, 1.00 on plain ground. Always true (the block gets this line, never the Run Speed line).
	 */
	private static boolean plainWalk(ITooltip tooltip, IBlockAccessor accessor, AtmosphereConfig.Surface.Wthit cfg,
									 PassTier.Values v, int layers, int layersMax) {
		RunSpeed.Soil soil = RunSpeed.soil(accessor.getLevel(), accessor.getPosition(), accessor.getPlayer());
		double soilFactor = soil != null ? forViewer(soil.info().factor(), accessor.getPlayer()) : 1.0;
		walkLine(tooltip, PassThroughFormat.plainWalk(v, soilFactor, layers, layersMax), soil, cfg);
		return true;
	}

	/** "Walk Through: 0.75× (notes) on Farmland (Tilled)". */
	private static void walkLine(ITooltip tooltip, PassThroughFormat.Line l, RunSpeed.Soil soil,
								 AtmosphereConfig.Surface.Wthit cfg) {
		MutableComponent line = Component.translatable(KEY + "walk", RunSpeed.format(l.value(), cfg.format.get()));
		notes(line, l);
		if (l.soil() && soil != null) {
			MutableComponent on = Component.translatable(KEY + "on_soil", soil.state().getBlock().getName());
			if (cfg.showTier.get() && soil.info().tier() != null) {
				on.append(" (").append(Component.translatable(
						"creativeengineering.surface.tier." + soil.info().tier().key())).append(")");
			}
			line.append(Component.literal(" ").append(on).withStyle(ChatFormatting.GRAY));
		}
		tooltip.setLine(WALK, line);
	}

	/** " (Dense neighbors, while moving through, 3 of 8 layers)" in gray, when any applies. */
	private static void notes(MutableComponent line, PassThroughFormat.Line l) {
		boolean layers = l.kind() == PassThroughFormat.Kind.WALK && l.of() != 0;
		if (!l.dense() && !l.whileMoving() && !layers) return;
		MutableComponent d = Component.literal(" (");
		boolean first = true;
		if (l.dense()) {
			d.append(Component.translatable(KEY + "dense"));
			first = false;
		}
		if (l.whileMoving()) {
			if (!first) d.append(", ");
			d.append(Component.translatable(KEY + "while_moving"));
			first = false;
		}
		if (layers) {
			if (!first) d.append(", ");
			d.append(l.of() == PassThroughFormat.PILE ? Component.translatable(KEY + "pile_layers", l.layers())
					: Component.translatable(KEY + "layers", l.layers(), l.of()));
		}
		line.append(d.append(")").withStyle(ChatFormatting.GRAY));
	}
}
