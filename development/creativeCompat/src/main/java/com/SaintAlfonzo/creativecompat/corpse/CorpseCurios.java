package com.SaintAlfonzo.creativecompat.corpse;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import top.theillusivec4.curios.common.CuriosHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Curio origin in corpses (feature_writeup/plan_corpses.md 3.6 items 1 and 4, ruling 32). Curios drops a dead
 * player's curios at NORMAL priority of {@link LivingDropsEvent} and the Corpse mod collects every unmatched drop into
 * its Additional Items at LOWEST, so the slot is lost. A HIGHEST listener snapshots each curio stack with its slot id,
 * index and cosmetic flag; a LOW listener tags the matching drops {@link CorpseSections#CURIO} {Slot, Index,
 * Cosmetic, Hidden (render toggled off)}. Drops already there at HIGHEST came from the inventory and are never tagged: a
 * ring carried beside an identical worn one used to take its tag (creative-compat-publish #36). Transfer Items puts each
 * tagged curio back into that exact slot when it is empty (before the Corpse mod and Corpse Curios Compat run;
 * mixin/CorpseTransferMessageMixin), else into a free slot of the same type; a shift-click on the corpse screen does the
 * same for one curio (mixin/CorpseContainerBaseMixin). Only a curio no slot of its type can take goes to the inventory.
 * {@code [corpses] debugCurios} logs each step.
 * Only this class touches the Curios API; callers check {@link CorpseSections#CURIOS} first, so the class is never
 * loaded without Curios.
 */
public final class CorpseCurios {
	private record Entry(String slot, int index, boolean cosmetic, boolean hidden, ItemStack stack) {}

	/** The curios worn at death, and the drops that were there before Curios added them (by identity). */
	private record Snapshot(List<Entry> entries, Set<ItemEntity> carried) {}

	private static final Map<LivingEntity, Snapshot> SNAPSHOTS = new WeakHashMap<>();

	/** The old Face slot, split into Eyes and Mouth (#58); corpses from before keep the old id. */
	private static final String FACE = "face", EYES = "eyes", MOUTH = "mouth";
	private static final TagKey<Item> MOUTH_ITEMS = ItemTags.create(new ResourceLocation("curios", MOUTH));

	private static final Logger LOGGER = LogUtils.getLogger();

	private CorpseCurios() {}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, LivingDropsEvent.class, CorpseCurios::snapshot);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, false, LivingDropsEvent.class, CorpseCurios::tag);
	}

	private static void snapshot(LivingDropsEvent event) {
		if (!(event.getEntity() instanceof Player player) || player.level.isClientSide) return;
		List<Entry> out = new ArrayList<>();
		CuriosApi.getCuriosHelper().getCuriosHandler(player).ifPresent(handler -> {
			for (Map.Entry<String, ICurioStacksHandler> e : handler.getCurios().entrySet()) {
				add(out, e.getKey(), false, e.getValue().getStacks(), e.getValue());
				add(out, e.getKey(), true, e.getValue().getCosmeticStacks(), e.getValue());
			}
		});
		if (out.isEmpty()) return;
		Set<ItemEntity> carried = Collections.newSetFromMap(new IdentityHashMap<>());
		carried.addAll(event.getDrops());
		SNAPSHOTS.put(player, new Snapshot(out, carried));
		for (Entry e : out) debug("worn at death", player, e.slot(), e.index(), e.cosmetic(), e.stack());
	}

	private static void add(List<Entry> out, String slot, boolean cosmetic, IDynamicStackHandler stacks, ICurioStacksHandler type) {
		for (int i = 0; i < stacks.getSlots(); i++) {
			ItemStack s = stacks.getStackInSlot(i);
			// the player's render toggle for this slot index (Curios' eye button), so the corpse model hides it too
			boolean hidden = i < type.getRenders().size() && !type.getRenders().get(i);
			if (!s.isEmpty()) out.add(new Entry(slot, i, cosmetic, hidden, s.copy()));
		}
	}

	private static void tag(LivingDropsEvent event) {
		Snapshot snapshot = SNAPSHOTS.remove(event.getEntity());
		if (snapshot == null) return;
		List<ItemEntity> drops = new ArrayList<>(event.getDrops());
		drops.removeIf(snapshot.carried()::contains);
		boolean[] used = new boolean[drops.size()];
		for (Entry e : snapshot.entries()) {
			boolean tagged = false;
			for (int i = 0; i < drops.size(); i++) {
				ItemStack d = drops.get(i).getItem();
				if (used[i] || CorpseSections.isCurio(d) || !ItemStack.matches(d, e.stack())) continue;
				used[i] = true;
				CompoundTag t = new CompoundTag();
				t.putString("Slot", e.slot());
				t.putInt("Index", e.index());
				t.putBoolean("Cosmetic", e.cosmetic());
				if (e.hidden()) t.putBoolean("Hidden", true);
				d.getOrCreateTag().put(CorpseSections.CURIO, t);
				tagged = true;
				break;
			}
			debug(tagged ? "tagged in the corpse" : "NOT FOUND among the drops", event.getEntity(), e.slot(), e.index(), e.cosmetic(), e.stack());
		}
	}

	/**
	 * Transfer Items, first step: each tagged curio in the corpse goes back to its own slot, then what is left to a free
	 * slot of the same type. A curio that opens slots (a belt) opens them at once, so the curios worn in those slots fit
	 * in the same click; the passes repeat until nothing more fits.
	 */
	public static void returnToSlots(ServerPlayer player, List<ItemStack> additional) {
		ICuriosItemHandler handler = CuriosApi.getCuriosHelper().getCuriosHandler(player).resolve().orElse(null);
		if (handler == null) return;
		for (boolean ownSlot : new boolean[] {true, false}) {
			boolean placed = true;
			while (placed) {
				placed = false;
				for (int i = 0; i < additional.size(); i++) {
					ItemStack s = additional.get(i);
					if (s.isEmpty() || !CorpseSections.isCurio(s) || !place(player, handler, s, ownSlot)) continue;
					additional.set(i, ItemStack.EMPTY);
					placed = true;
				}
			}
		}
		for (ItemStack s : additional) {
			if (s.isEmpty() || !CorpseSections.isCurio(s)) continue;
			CompoundTag t = s.getTag().getCompound(CorpseSections.CURIO);
			debug("no free slot, left to the inventory", player, t.getString("Slot"), t.getInt("Index"), t.getBoolean("Cosmetic"), s);
		}
	}

	/** One tagged curio to its own slot, else a free slot of its type; the caller removes it from the corpse when true. */
	public static boolean returnOne(Player player, ItemStack tagged) {
		ICuriosItemHandler handler = CuriosApi.getCuriosHelper().getCuriosHandler(player).resolve().orElse(null);
		return handler != null && (place(player, handler, tagged, true) || place(player, handler, tagged, false));
	}

	private static boolean place(Player player, ICuriosItemHandler handler, ItemStack tagged, boolean ownSlot) {
		CompoundTag t = tagged.getTag().getCompound(CorpseSections.CURIO);
		String slot = t.getString("Slot");
		boolean cosmetic = t.getBoolean("Cosmetic");
		if (slot.equals(FACE) && !handler.getCurios().containsKey(FACE)) slot = tagged.is(MOUTH_ITEMS) ? MOUTH : EYES;
		ICurioStacksHandler type = handler.getCurios().get(slot);
		if (type == null) return false;
		int size = type.getSlots(); // applies pending slot modifiers
		IDynamicStackHandler stacks = cosmetic ? type.getCosmeticStacks() : type.getStacks();
		int index = ownSlot ? t.getInt("Index") : 0;
		if (!ownSlot) {
			while (index < size && !stacks.getStackInSlot(index).isEmpty()) index++;
		}
		if (index < 0 || index >= Math.min(size, stacks.getSlots()) || !stacks.getStackInSlot(index).isEmpty()) return false;
		ItemStack worn = CorpseSections.strip(tagged.copy());
		stacks.setStackInSlot(index, worn);
		if (!cosmetic) openSlots(player, handler, slot, index, worn);
		debug(ownSlot ? "returned to its slot" : "returned to a free slot", player, slot, index, cosmetic, worn);
		return true;
	}

	/**
	 * The slot modifiers of a curio just put on, applied now. Curios applies them on the player's next tick, too late for
	 * the other curios of the same click; it then adds the same modifiers by the same ids, which changes nothing.
	 */
	private static void openSlots(Player player, ICuriosItemHandler handler, String slot, int index, ItemStack worn) {
		SlotContext context = new SlotContext(slot, player, index, false, true);
		Multimap<String, AttributeModifier> slots = HashMultimap.create();
		CuriosApi.getCuriosHelper().getAttributeModifiers(context, UUID.nameUUIDFromBytes((slot + index).getBytes()), worn)
				.forEach((attribute, modifier) -> {
					if (attribute instanceof CuriosHelper.SlotAttributeWrapper opened) slots.put(opened.identifier, modifier);
				});
		if (!slots.isEmpty()) handler.addTransientSlotModifiers(slots);
	}

	private static void debug(String step, LivingEntity player, String slot, int index, boolean cosmetic, ItemStack stack) {
		if (!CompatConfig.SPEC.isLoaded() || !CompatConfig.CORPSES.debugCurios.get()) return;
		LOGGER.info("[corpse curios] {}: {} {}{} {} {}", player.getScoreboardName(), slot, index, cosmetic ? " cosmetic" : "", step, stack);
	}

	/** Transfer Items, last step: no section tag stays on a stack that went into a curio slot. */
	public static void sweep(Player player) {
		CuriosApi.getCuriosHelper().getCuriosHandler(player).ifPresent(handler -> {
			for (ICurioStacksHandler type : handler.getCurios().values()) {
				strip(type.getStacks());
				strip(type.getCosmeticStacks());
			}
		});
	}

	private static void strip(IDynamicStackHandler stacks) {
		for (int i = 0; i < stacks.getSlots(); i++) {
			ItemStack s = stacks.getStackInSlot(i);
			if (!s.isEmpty() && (CorpseSections.isCurio(s) || CorpseSections.isCosmetic(s))) {
				stacks.setStackInSlot(i, CorpseSections.strip(s.copy()));
			}
		}
	}
}
