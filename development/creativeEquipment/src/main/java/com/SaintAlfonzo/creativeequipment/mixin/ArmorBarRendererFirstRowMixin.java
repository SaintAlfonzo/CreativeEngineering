package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.compat.ArmorOverflowRenderer;
import com.SaintAlfonzo.creativeequipment.compat.EffectArmorPoints;

import com.mojang.datafixers.util.Pair;
import com.redlimerl.detailab.api.render.CustomArmorBar;
import com.redlimerl.detailab.render.ArmorBarRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * Detail Armor Bar's own row shows the first 20 armor points. Its {@code ArmorBarRenderer#render} shows the last 20-point
 * group instead (25 armor: a row of 5) and counts the full groups in small tick marks beside the bar. With the list cut
 * to 20 both are gone; {@link ArmorOverflowRenderer} draws the points above 20 in rows over this one.
 */
@Mixin(value = ArmorBarRenderer.class, remap = false)
public abstract class ArmorBarRendererFirstRowMixin {

	@Redirect(method = "render", at = @At(value = "INVOKE",
			target = "Lcom/redlimerl/detailab/render/ArmorBarRenderer;getArmorPoints(Lnet/minecraft/world/entity/player/Player;)Ljava/util/List;"))
	private List<Pair<ItemStack, CustomArmorBar>> creativeequipment$firstRow(Player player) {
		List<Pair<ItemStack, CustomArmorBar>> points = EffectArmorPoints.of(player);
		return points.size() > ArmorOverflowRenderer.ROW_SIZE ? points.subList(0, ArmorOverflowRenderer.ROW_SIZE) : points;
	}
}
