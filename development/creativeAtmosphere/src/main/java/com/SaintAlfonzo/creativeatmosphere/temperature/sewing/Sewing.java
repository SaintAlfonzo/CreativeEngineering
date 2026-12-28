// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.sewing;

import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.Clothing;
import com.SaintAlfonzo.creativeatmosphere.temperature.ClothingRules.Family;
import com.SaintAlfonzo.creativeatmosphere.temperature.InsulationKinds;
import com.SaintAlfonzo.creativeatmosphere.temperature.InsulationKinds.Kind;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempTooltip;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempTooltips;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Insulation kinds on armor (row temperature #55; plan_cold_sweat.md section 9, CS-113, CS-114, CS-132) and the sewing
 * table that sews them like an anvil (row temperature #56): Cold Sweat's sewing table block opens {@link SewingMenu}
 * instead of its own menu. A sewn piece keeps {@code CreativeInsulation: {kind, item}}; its kind's side and set bonus
 * are {@link InsulationKinds}, read by {@link Clothing}. Cold Sweat's own insulation points are no longer sewn or read
 * (its curios still are, ColdSweatBridge).
 */
public final class Sewing {

	private Sewing() {}

	public static final String TAG = "CreativeInsulation";
	private static final ResourceLocation TABLE = new ResourceLocation("cold_sweat", "sewing_table");

	public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, CreativeAtmosphere.MOD_ID);
	public static final RegistryObject<MenuType<SewingMenu>> MENU = MENUS.register("sewing_table",
			() -> IForgeMenuType.create((id, inv, buf) -> new SewingMenu(id, inv, ContainerLevelAccess.NULL)));

	private static volatile List<? extends String> kindSource;
	private static volatile Map<String, Kind> kinds = Map.of();

	public static void register(IEventBus modBus) {
		MENUS.register(modBus);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, Sewing::onRightClickBlock);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, Sewing::onTooltip);
	}

	/** The configured kinds ({@code [temperature.clothing] insulationKinds}), parsed once per change. */
	public static Map<String, Kind> kinds() {
		List<? extends String> src = AtmosphereConfig.TEMPERATURE.insulationKinds.get();
		if (src != kindSource) {
			kinds = InsulationKinds.parse(src);
			kindSource = src;
		}
		return kinds;
	}

	static boolean matches(ItemStack stack, String matcher) {
		if (matcher.startsWith("#")) {
			ResourceLocation rl = ResourceLocation.tryParse(matcher.substring(1));
			return rl != null && stack.is(TagKey.create(Registry.ITEM_REGISTRY, rl));
		}
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
		return id != null && InsulationKinds.idMatches(id.toString(), matcher);
	}

	static boolean anyMatch(ItemStack stack, List<String> matchers) {
		for (String m : matchers) if (matches(stack, m)) return true;
		return false;
	}

	/** The kind an insulator item sews as, or null. */
	@Nullable
	public static Kind kindOfInsulator(ItemStack stack) {
		if (stack.isEmpty()) return null;
		for (Kind k : kinds().values()) if (anyMatch(stack, k.insulators())) return k;
		return null;
	}

	/** The kind sewn into an armor piece, or null. */
	@Nullable
	public static Kind insulation(ItemStack armor) {
		CompoundTag tag = armor.getTagElement(TAG);
		return tag == null ? null : kinds().get(tag.getString("kind"));
	}

	/** The item that was sewn in (for tooltips and unsewing). */
	public static ItemStack sewnItem(ItemStack armor) {
		CompoundTag tag = armor.getTagElement(TAG);
		Item item = tag == null ? null : ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(tag.getString("item")));
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	/** Head 0, chest 1, legs 2, feet 3; -1 for anything that is not armor. */
	public static int slotIndex(ItemStack stack) {
		if (!(stack.getItem() instanceof ArmorItem)) return -1;
		EquipmentSlot s = stack.getEquipmentSlot();
		if (s == null) s = ((ArmorItem) stack.getItem()).getSlot();
		return switch (s) {
			case HEAD -> 0;
			case CHEST -> 1;
			case LEGS -> 2;
			case FEET -> 3;
			default -> -1;
		};
	}

	/** Armor that can take insulation: one armor piece, not insulated yet, not dragon armor. */
	public static boolean insulatable(ItemStack armor) {
		return armor.getCount() == 1 && slotIndex(armor) >= 0 && armor.getTagElement(TAG) == null
				&& Clothing.familyOf(armor) != Family.DRAGON;
	}

	/** A piece made of the kind's material cannot take it (CS-114). */
	public static boolean madeOf(ItemStack armor, Kind kind) {
		return anyMatch(armor, kind.madeOf());
	}

	/** Items one piece costs: 2, 4 for a chestplate. */
	public static int cost(ItemStack armor) {
		return InsulationKinds.cost(slotIndex(armor));
	}

	/** The insulated piece {@code armor} plus {@code insulator} make, or EMPTY when they cannot. */
	public static ItemStack sew(ItemStack armor, ItemStack insulator) {
		if (!insulatable(armor)) return ItemStack.EMPTY;
		Kind kind = kindOfInsulator(insulator);
		if (kind == null || madeOf(armor, kind) || insulator.getCount() < cost(armor)) return ItemStack.EMPTY;
		ItemStack out = armor.copy();
		CompoundTag tag = out.getOrCreateTagElement(TAG);
		tag.putString("kind", kind.id());
		tag.putString("item", String.valueOf(ForgeRegistries.ITEMS.getKey(insulator.getItem())));
		return out;
	}

	/** The plain piece of an insulated one. */
	public static ItemStack plain(ItemStack insulated) {
		ItemStack out = insulated.copy();
		out.removeTagKey(TAG);
		return out;
	}

	/** What unsewing gives back: the sewn item at the piece's cost, or the kind's return item (feathers: fluff, CS-113). */
	public static ItemStack returned(ItemStack insulated) {
		Kind kind = insulation(insulated);
		ItemStack item = sewnItem(insulated);
		if (kind != null && !kind.returns().isEmpty()) {
			Item r = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(kind.returns()));
			if (r != null) item = new ItemStack(r);
		}
		if (!item.isEmpty()) item.setCount(cost(insulated));
		return item;
	}

	private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.getEntity().isSecondaryUseActive() && !event.getEntity().getMainHandItem().isEmpty()) return;
		var state = event.getLevel().getBlockState(event.getPos());
		if (!TABLE.equals(ForgeRegistries.BLOCKS.getKey(state.getBlock()))) return;
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
		if (event.getEntity() instanceof ServerPlayer sp) {
			ContainerLevelAccess access = ContainerLevelAccess.create(event.getLevel(), event.getPos());
			NetworkHooks.openScreen(sp, new SimpleMenuProvider((id, inv, p) -> new SewingMenu(id, inv, access),
					Component.translatable(state.getBlock().getDescriptionId())));
		}
	}

	/** An insulated piece names its insulation and its share of the set bonus (row temperature #57). */
	private static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (stack.getTagElement(TAG) == null) return;
		ItemStack sewn = sewnItem(stack);
		Kind kind = insulation(stack);
		Component name = sewn.isEmpty() ? Component.literal(kind == null ? "?" : kind.id()) : sewn.getHoverName();
		int at = Math.min(1, event.getToolTip().size());
		event.getToolTip().add(at, Component.translatable(kind != null && kind.side() == InsulationKinds.Side.IMMUNE
				? "creativeatmosphere.insulation.sewn_immune" : "creativeatmosphere.insulation.sewn", name)
				.withStyle(ChatFormatting.GRAY));
		// its share of the kind's set bonus (row temperature #57)
		if (kind != null && kind.side() != InsulationKinds.Side.IMMUNE && WorldTemperature.enabled()) {
			try {
				// the effect on its own indented line under "Insulated with X" (CS-135)
				event.getToolTip().add(at + 1, Component.translatable(TempTooltips.PREFIX + "indent",
						TempTooltip.component(TempTooltips.insulation(kind, slotIndex(stack), TempTooltip.style(),
								TempTooltip.unit(), WorldTemperature.params()))).withStyle(ChatFormatting.GRAY));
			} catch (IllegalStateException notLoaded) {
				// config not loaded yet
			}
		}
	}
}
