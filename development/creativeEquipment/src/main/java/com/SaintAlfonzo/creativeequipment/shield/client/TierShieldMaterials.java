package com.SaintAlfonzo.creativeequipment.shield.client;

import com.SaintAlfonzo.creativeequipment.CreativeEquipment;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.SaintAlfonzo.creativeequipment.shield.ShieldTier;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Per-tier replacements for {@code ModelBakery.SHIELD_BASE} / {@code NO_PATTERN_SHIELD} - vanilla
 * builds those two as {@code new Material(TextureAtlas.LOCATION_BLOCKS, "entity/shield_base[_nopattern]")},
 * i.e. plain sprites in the main block atlas (confirmed by decompiling {@code ModelBakery}'s
 * static init - {@code Sheets.SHIELD_SHEET} is just {@code TextureAtlas.LOCATION_BLOCKS} under
 * another name, not a separate shield-only sheet). {@link TierShieldRenderer} picks one of these
 * per tier instead of vanilla's pair, everything else about the render path (model, banner
 * pattern overlay, foil) stays vanilla's own.
 *
 * <p>Source PNGs: {@code assets/creativeequipment/textures/entity/shield/<tier>_shield_base[_nopattern].png}.
 */
@Mod.EventBusSubscriber(modid = CreativeEquipment.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TierShieldMaterials {

	public record Pair(Material base, Material noPattern) {}

	private static final Map<ShieldTier, Pair> BY_TIER = new EnumMap<>(ShieldTier.class);
	/** The copper shield's aged looks (shields #7, R88) by its {@code state}: exposed, weathered, oxidized. */
	private static final Map<String, Pair> AGED_COPPER = new LinkedHashMap<>();

	static {
		for (ShieldTier tier : ShieldTier.values()) {
			// IRON has no TierShieldItem of its own (it's the player's real Items.SHIELD - see
			// ShieldTier#of) so it has no renderer to feed and no texture pair here either.
			if (tier == ShieldTier.IRON) continue;
			BY_TIER.put(tier, pair(tier.id()));
		}
		for (String stage : List.of("exposed", "weathered", "oxidized")) {
			AGED_COPPER.put(stage, pair(stage + "_" + ShieldTier.COPPER.id()));
		}
	}

	private static Pair pair(String name) {
		return new Pair(sprite(name + "_shield_base"), sprite(name + "_shield_base_nopattern"));
	}

	private static Material sprite(String name) {
		return new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation(CreativeEquipment.NS, "entity/shield/" + name));
	}

	/** The pair of this tier; the copper shield's follows its stage. */
	public static Pair of(ShieldTier tier, ItemStack stack) {
		CompoundTag tag = tier == ShieldTier.COPPER ? stack.getTag() : null;
		Pair aged = tag == null ? null : AGED_COPPER.get(tag.getString("state"));
		return aged != null ? aged : BY_TIER.get(tier);
	}

	@SubscribeEvent
	public static void onTextureStitchPre(TextureStitchEvent.Pre event) {
		if (!event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) return;
		for (Map<?, Pair> pairs : List.of(BY_TIER, AGED_COPPER)) {
			for (Pair pair : pairs.values()) {
				event.addSprite(pair.base().texture());
				event.addSprite(pair.noPattern().texture());
			}
		}
	}
}
