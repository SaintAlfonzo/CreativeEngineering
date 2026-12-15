// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.WoodPanel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Attributes tab's lines (L2 Library's AttributeScreen) in a color that reads on the wood panel; the mod draws them
 * black (creative-compat-publish #44). Hovering a line shows what the attribute does; Shift shows the mod's numbers and
 * every modifier (#47). The mod always showed the numbers, so Shift only took its own hint away on an attribute without
 * modifiers. Descriptions: lang {@code creativecompat.attribute.desc.<namespace>.<path>}; without one the tooltip is the
 * name and the hint. SRG: m_6305_ = render, m_92889_ = Font.draw(PoseStack, Component, float, float, int).
 */
@Pseudo
@Mixin(targets = "dev.xkmc.l2library.base.tabs.contents.AttributeScreen", remap = false)
public abstract class L2AttributeScreenMixin {

	@ModifyArg(method = "m_6305_", index = 4, remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/client/gui/Font;m_92889_(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/network/chat/Component;FFI)I"))
	private int creativecompat$lineColor(int black) {
		return WoodPanel.TEXT_COLOR;
	}

	@Inject(method = "getAttributeDetail", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
	private void creativecompat$describe(Attribute attribute, CallbackInfoReturnable<List<Component>> cir) {
		List<Component> full = cir.getReturnValue();
		if (full.isEmpty() || Screen.hasShiftDown()) return;
		List<Component> lines = new ArrayList<>();
		lines.add(full.get(0));
		ResourceLocation id = ForgeRegistries.ATTRIBUTES.getKey(attribute);
		String key = id == null ? "" : "creativecompat.attribute.desc." + id.getNamespace() + "." + id.getPath();
		if (I18n.exists(key)) lines.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
		lines.add(Component.translatable("menu.tabs.attribute.detail").withStyle(ChatFormatting.DARK_GRAY));
		cir.setReturnValue(lines);
	}
}
