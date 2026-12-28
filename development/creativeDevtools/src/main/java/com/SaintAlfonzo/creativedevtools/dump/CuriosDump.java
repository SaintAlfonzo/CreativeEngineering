// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.dump;

import com.SaintAlfonzo.creativedevtools.CreativeDevtools;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.common.slottype.SlotTypeManager;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * {@code /dumpcurios}: every Curios slot type with its size, priority, flags, icon, the mods that register it and the
 * items that fit, to {@code kubejs/exported/curios_slots.csv} (creative-compat-publish #50, feature_writeup/curios_slots.md).
 * Items come from {@code getCurioTags}, the {@code curios:<slot>} item tags plus mixins such as Simple Hats' head rule. A
 * slot id that only a tag names is listed with {@code registered} false: its items show a slot that does not exist.
 * {@code #curios:curio} items fit every slot, so they count for {@code curio} only. The chat line names the slots with no item.
 */
@Mod.EventBusSubscriber(modid = CreativeDevtools.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CuriosDump {
	private static final Logger LOGGER = LogUtils.getLogger();

	private CuriosDump() {}

	@SubscribeEvent
	public static void onRegisterCommands(RegisterCommandsEvent event) {
		if (!ModList.get().isLoaded("curios")) return;
		event.getDispatcher().register(Commands.literal("dumpcurios")
				.requires(src -> src.hasPermission(2))
				.executes(ctx -> {
					try {
						ctx.getSource().sendSuccess(Component.literal("[dumpcurios] " + Reader.dump()
								+ " -> kubejs/exported/curios_slots.csv").withStyle(ChatFormatting.GREEN), false);
						return 1;
					} catch (IOException e) {
						LOGGER.error("[dumpcurios] write failed", e);
						ctx.getSource().sendFailure(Component.literal("[dumpcurios] write failed: " + e));
						return 0;
					}
				}));
	}

	/** The Curios half, loaded on first use. */
	private static final class Reader {

		static String dump() throws IOException {
			Map<String, Set<String>> items = new TreeMap<>();
			for (Item item : ForgeRegistries.ITEMS) {
				String id = String.valueOf(ForgeRegistries.ITEMS.getKey(item));
				if (id.equals("minecraft:air")) continue;
				for (String slot : CuriosApi.getCuriosHelper().getCurioTags(item))
					items.computeIfAbsent(slot, k -> new TreeSet<>()).add(id);
			}
			Map<String, Set<String>> mods = SlotTypeManager.getIdsToMods();
			StringBuilder out = new StringBuilder("slot,registered,size,priority,visible,cosmetic,icon,mods,items,item_ids\n");
			List<String> empty = new ArrayList<>();
			Set<String> listed = new TreeSet<>();
			for (ISlotType type : new TreeSet<>(CuriosApi.getSlotHelper().getSlotTypes())) {
				String id = type.getIdentifier();
				Set<String> fits = items.getOrDefault(id, Set.of());
				if (fits.isEmpty()) empty.add(id);
				listed.add(id);
				row(out, id, true, type.getSize(), type.getPriority(), type.isVisible(), type.hasCosmetic(), type.getIcon(),
						String.join(" ", new TreeSet<>(mods.getOrDefault(id, Set.of()))), fits.size(), String.join(" ", fits));
			}
			for (Map.Entry<String, Set<String>> e : items.entrySet()) {
				if (listed.contains(e.getKey())) continue;
				row(out, e.getKey(), false, "", "", "", "", "", "", e.getValue().size(), String.join(" ", e.getValue()));
			}
			Path file = FMLPaths.GAMEDIR.get().resolve("kubejs/exported/curios_slots.csv");
			String text = out.toString();
			DumpWriter.writeText(file, () -> text);
			String summary = listed.size() + " slots, no item: " + (empty.isEmpty() ? "none" : String.join(", ", empty));
			LOGGER.info("[dumpcurios] {}", summary);
			return summary;
		}

		/** No field holds a comma or quote: ids, numbers, booleans and space-separated id lists. */
		private static void row(StringBuilder out, Object... fields) {
			for (int i = 0; i < fields.length; i++) out.append(i == 0 ? "" : ",").append(fields[i]);
			out.append('\n');
		}
	}
}
