// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation.client;

import com.SaintAlfonzo.creativeoxidation.CreativeOxidation;
import com.SaintAlfonzo.creativeoxidation.OxidationClientConfig;
import com.SaintAlfonzo.creativeoxidation.OxidationCreativeTab;
import com.SaintAlfonzo.creativeoxidation.OxidationItemData;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import cy.jdkdigital.everythingcopper.common.item.ICopperItem;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.IItemDecorator;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.fml.ModList;

/**
 * A small honeycomb in the top left corner of every waxed item, in every slot (R70, R83, interface #31). Waxed items:
 * ids that say so ({@link #isWaxedId}), staged items with the wax key, Everything Copper gear (and the copper shield,
 * an {@code ICopperItem} too) with {@code waxed}.
 *
 * <p>The waxing table ({@code HoneycombItem.WAXABLES}) is not read: this event comes before common setup, and asking the
 * table that early would freeze it before Create adds its shingles and tiles. Every entry of it has a waxed id.
 */
final class WaxIcon {
	private static final ResourceLocation TEXTURE = new ResourceLocation(CreativeOxidation.MOD_ID, "textures/gui/wax_icon.png");
	private static final int SIZE = 8;
	/** The height vanilla draws item counts at: above the item model. */
	private static final int Z = 200;
	/** Waxed paper and the waxed wire are materials, not a waxed version of a block. */
	private static final Set<String> NOT_WAXED = Set.of("oldguns:waxed_paper", "gates:waxed_redstone_wire");

	private WaxIcon() {
	}

	static void register(RegisterItemDecorationsEvent event) {
		IItemDecorator always = (font, stack, x, y, blitOffset) -> draw(x, y, blitOffset);
		IItemDecorator staged = (font, stack, x, y, blitOffset) -> stack.hasTag()
				&& OxidationItemData.read(stack).filter(OxidationItemData.StoredState::waxed).isPresent() && draw(x, y, blitOffset);
		Set<Item> targets = Set.copyOf(OxidationCreativeTab.targetItems());
		boolean everythingCopper = ModList.get().isLoaded("everythingcopper");
		for (Item item : Registry.ITEM) {
			if (isWaxedId(Registry.ITEM.getKey(item))) event.register(item, always);
			else if (targets.contains(item)) event.register(item, staged);
			else if (everythingCopper && Copper.isGear(item)) event.register(item, Copper.DECORATOR);
		}
	}

	/** {@code waxed_copper_block}, {@code short_ec_waxed_copper_door}. */
	static boolean isWaxedId(ResourceLocation id) {
		String path = id.getPath();
		return (path.startsWith("waxed_") || path.contains("_waxed_")) && !NOT_WAXED.contains(id.toString());
	}

	private static boolean draw(int x, int y, float blitOffset) {
		if (!OxidationClientConfig.waxIcon()) return false;
		PoseStack pose = new PoseStack();
		pose.translate(0, 0, blitOffset + Z);
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.setShaderTexture(0, TEXTURE);
		GuiComponent.blit(pose, x, y, 0, 0, SIZE, SIZE, SIZE, SIZE);
		return true;
	}

	/** Everything Copper's types, loaded only with the mod. */
	private static final class Copper {
		static final IItemDecorator DECORATOR = new IItemDecorator() {
			@Override
			public boolean render(Font font, ItemStack stack, int x, int y, float blitOffset) {
				return ICopperItem.isWaxed(stack) && draw(x, y, blitOffset);
			}
		};

		static boolean isGear(Item item) {
			return item instanceof ICopperItem;
		}
	}
}
