// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.common.slottype.SlotTypeManager;

/**
 * The one place the Creative mods register Curios slots, and the audit of every mod's slots
 * (feature_writeup/curios_slots.md 5). Curios 5.1.x takes slots only by IMC and merges every mod's request for one slot:
 * the largest size, the lowest priority, the last icon. So a request can lose without a word; the audit compares what was
 * asked with what Curios built, once per server start, and only logs. Rules: {@link CurioSlotRules}. Only loaded when
 * Curios is.
 */
public final class CurioSlots {

	private static final Logger LOGGER = LogUtils.getLogger();
	/** Every request made through {@link #register}. Mods send their messages in parallel. */
	private static final List<CurioSlotRules.Request> REQUESTS = new ArrayList<>();

	private CurioSlots() {
	}

	/** Asks Curios for a slot type; call from the mod's InterModEnqueueEvent. */
	public static void register(SlotTypeMessage slot) {
		Integer priority = slot.getPriority();
		synchronized (REQUESTS) {
			REQUESTS.add(new CurioSlotRules.Request(ModLoadingContext.get().getActiveNamespace(), slot.getIdentifier(),
					slot.getSize(), priority, slot.getIcon() == null ? null : slot.getIcon().toString()));
		}
		InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE, () -> slot);
	}

	/** Forge bus: the slot types are built and the item tags are loaded by now. */
	public static void onServerStarted(ServerStartedEvent event) {
		try {
			audit();
		} catch (RuntimeException e) {
			LOGGER.error("[curios-audit] stopped", e);
		}
	}

	private static void audit() {
		Map<String, CurioSlotRules.Slot> slots = new TreeMap<>();
		Map<String, Set<String>> mods = SlotTypeManager.getIdsToMods();
		for (ISlotType type : CuriosApi.getSlotHelper().getSlotTypes()) {
			String id = type.getIdentifier();
			slots.put(id, new CurioSlotRules.Slot(id, type.getSize(), type.getPriority(), String.valueOf(type.getIcon()),
					List.copyOf(mods.getOrDefault(id, Set.of()))));
		}
		Map<String, List<String>> items = new TreeMap<>();
		List<String> homeless = new ArrayList<>();
		for (Item item : ForgeRegistries.ITEMS) {
			if (item == Items.AIR) continue;
			String id = String.valueOf(ForgeRegistries.ITEMS.getKey(item));
			Set<String> fits = CuriosApi.getCuriosHelper().getCurioTags(item);
			for (String slot : fits) items.computeIfAbsent(slot, k -> new ArrayList<>()).add(id);
			if (fits.isEmpty() && CuriosApi.getCuriosHelper().getCurio(new ItemStack(item)).isPresent()) homeless.add(id);
		}
		List<CurioSlotRules.Request> requests;
		synchronized (REQUESTS) {
			requests = List.copyOf(REQUESTS);
		}
		List<String> findings = CurioSlotRules.audit(requests, slots, items, homeless);
		LOGGER.info("[curios-audit] {} slots, {} asked for by the Creative mods, {} finding(s)", slots.size(), requests.size(),
				findings.size());
		findings.forEach(line -> LOGGER.warn("[curios-audit] {}", line));
	}
}
