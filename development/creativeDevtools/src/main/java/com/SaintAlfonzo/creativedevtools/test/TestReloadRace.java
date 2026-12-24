// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.test;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import org.apache.commons.lang3.mutable.MutableObject;

import java.lang.reflect.Field;

/**
 * {@code reloadrace} (SQ-CMP-77): the next datapack sync runs as if another /reload were loading its tags. KubeJS then
 * holds {@code RecipesEventJS.instance} and an empty {@code TagContext}, so every item tag reads as empty; in the game that
 * takes a second /reload whose tag load falls into a gap of a few milliseconds. Set before the sync's other listeners, put
 * back after them; one sync per call. Logs {@code verb=reloadrace forced=sync} and {@code verb=reloadrace restored=sync};
 * no restored line: a listener threw. KubeJS by reflection.
 */
final class TestReloadRace {

	private static boolean armed, listening, forced;
	private static Object instanceBefore, tagsBefore;

	private TestReloadRace() {
	}

	static final class Verbs {
		static void register() {
			TestCommand.add("reloadrace", TestReloadRace::arm);
		}
	}

	private static void arm(TestCtx c) {
		c.args.end();
		if (!listening) {
			MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, TestReloadRace::before);
			MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, TestReloadRace::after);
			listening = true;
		}
		armed = true;
		c.emit(c.line().kv("armed", true));
	}

	private static Field instance() throws ReflectiveOperationException {
		return Class.forName("dev.latvian.mods.kubejs.recipe.RecipesEventJS").getField("instance");
	}

	@SuppressWarnings("unchecked")
	private static MutableObject<Object> tags(Class<?> context) throws ReflectiveOperationException {
		return (MutableObject<Object>) context.getField("INSTANCE").get(null);
	}

	private static void before(OnDatapackSyncEvent e) {
		if (!armed || e.getPlayer() != null) return;
		armed = false;
		try {
			Field instance = instance();
			Class<?> context = Class.forName("dev.latvian.mods.kubejs.item.ingredient.TagContext");
			Object loading = instance.getType().getConstructor().newInstance();
			instanceBefore = instance.get(null);
			tagsBefore = tags(context).getValue();
			instance.set(null, loading);
			tags(context).setValue(context.getField("EMPTY").get(null));
			forced = true;
			TestCtx.LOGGER.info(new TestLine("reloadrace").kv("forced", "sync").toString());
		} catch (ReflectiveOperationException ex) {
			TestCtx.LOGGER.error("[cdevtest] verb=reloadrace error=\"{}\"", ex.toString());
		}
	}

	private static void after(OnDatapackSyncEvent e) {
		if (!forced) return;
		forced = false;
		try {
			instance().set(null, instanceBefore);
			tags(Class.forName("dev.latvian.mods.kubejs.item.ingredient.TagContext")).setValue(tagsBefore);
			TestCtx.LOGGER.info(new TestLine("reloadrace").kv("restored", "sync").toString());
		} catch (ReflectiveOperationException ex) {
			TestCtx.LOGGER.error("[cdevtest] verb=reloadrace error=\"{}\"", ex.toString());
		}
	}
}
