// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere;

import com.SaintAlfonzo.creativeatmosphere.seasons.SeasonAnswers;
import com.SaintAlfonzo.creativeatmosphere.time.SeasonClock;
import com.SaintAlfonzo.creativeatmosphere.time.TimeCommand;
import com.SaintAlfonzo.creativeatmosphere.time.TimePresets;
import com.SaintAlfonzo.creativeatmosphere.time.TimePush;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * The calendar (feature_writeup/creative_calendar.md), Creative Calendar's jar until the merge: day and night length,
 * seasons, season types by biome and crop seasons. Season types, crop seasons and their tooltips subscribe themselves;
 * the Calendar tooltip is time/TimeClient. The command stays {@code /ccaltime}, the lang keys {@code creativeengineering.},
 * the season clock's level data {@code creativeengineering_season_clock}.
 */
final class CalendarPart {

	private CalendarPart() {}

	static void init(IEventBus modEventBus) {
		// [time] master (feature_writeup/time.md): pushes into Serene Seasons / SeasonHUD at server start and on every
		// toml save (the Vinery port reads time/WineTime itself), the sun-driven season counter, and /ccaltime.
		modEventBus.addListener(TimePush::onConfigReload);
		modEventBus.addListener(TimePresets::onConfigLoading);
		MinecraftForge.EVENT_BUS.register(TimePush.class);
		MinecraftForge.EVENT_BUS.register(SeasonClock.class);
		MinecraftForge.EVENT_BUS.register(TimeCommand.class);
		// Serene Seasons' per-biome answers kept until a tag or config reload (seasons/SeasonAnswers, perf.md 19)
		SeasonAnswers.register(modEventBus);
	}
}
