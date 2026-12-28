// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat.jei;

import java.util.ArrayList;
import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.temperature.InsulationKinds;
import com.SaintAlfonzo.creativeatmosphere.temperature.InsulationKinds.Kind;
import com.SaintAlfonzo.creativeatmosphere.temperature.sewing.Sewing;
import com.mojang.blaze3d.vertex.PoseStack;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * JEI sewing table tab (row temperature #51; families doc 3e): one page per insulation kind and armor slot: the armor
 * that can take it (dragon armor and pieces made of the kind cannot), the insulators at their cost (2, 4 for a
 * chestplate), the insulated piece, the set bonus and its side, and what unsewing gives back (feathers: feather fluff).
 */
@JeiPlugin
public final class SewingJEI implements IModPlugin {

	private static final ResourceLocation UID = new ResourceLocation(CreativeAtmosphere.MOD_ID, "sewing");
	static final RecipeType<Page> TYPE = RecipeType.create(CreativeAtmosphere.MOD_ID, "sewing", Page.class);
	private static final ResourceLocation BG = new ResourceLocation("cold_sweat", "textures/gui/screen/sewing_gui.png");
	private static final ResourceLocation TABLE = new ResourceLocation("cold_sweat", "sewing_table");
	private static final int WIDTH = 160;

	/** One kind on one slot: armor that takes it, insulators at the cost, the sewn pieces in armor order. */
	record Page(Kind kind, int slot, List<ItemStack> armor, List<ItemStack> insulators, List<ItemStack> sewn,
			ItemStack returned) {}

	@Override
	public ResourceLocation getPluginUid() {
		return UID;
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration reg) {
		var gui = reg.getJeiHelpers().getGuiHelper();
		IDrawable slots = gui.createDrawable(BG, 30, 16, 120, 50);
		IDrawable bg = gui.createBlankDrawable(WIDTH, 50 + 4 + 5 * 10);
		Item table = ForgeRegistries.ITEMS.getValue(TABLE);
		IDrawable icon = reg.getJeiHelpers().getGuiHelper().createDrawableIngredient(VanillaTypes.ITEM_STACK,
				new ItemStack(table == null ? net.minecraft.world.item.Items.LEATHER : table));
		reg.addRecipeCategories(new Category(bg, slots, icon));
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration reg) {
		Item table = ForgeRegistries.ITEMS.getValue(TABLE);
		if (table != null) reg.addRecipeCatalyst(new ItemStack(table), TYPE);
	}

	@Override
	public void registerRecipes(IRecipeRegistration reg) {
		List<List<ItemStack>> armorBySlot = new ArrayList<>();
		for (int i = 0; i < 4; i++) armorBySlot.add(new ArrayList<>());
		for (Item item : ForgeRegistries.ITEMS) {
			ItemStack s = new ItemStack(item);
			if (Sewing.insulatable(s)) armorBySlot.get(Sewing.slotIndex(s)).add(s);
		}
		List<Page> pages = new ArrayList<>();
		for (Kind kind : Sewing.kinds().values()) {
			List<ItemStack> ins = insulators(kind);
			if (ins.isEmpty()) continue;
			for (int slot = 0; slot < 4; slot++) {
				int cost = InsulationKinds.cost(slot);
				List<ItemStack> costed = new ArrayList<>();
				for (ItemStack s : ins) {
					ItemStack c = s.copy();
					c.setCount(cost);
					costed.add(c);
				}
				List<ItemStack> armor = new ArrayList<>(), sewn = new ArrayList<>();
				for (ItemStack a : armorBySlot.get(slot)) {
					ItemStack out = Sewing.sew(a, costed.get(0));
					if (out.isEmpty()) continue;
					armor.add(a);
					sewn.add(out);
				}
				if (!armor.isEmpty()) pages.add(new Page(kind, slot, armor, costed, sewn, Sewing.returned(sewn.get(0))));
			}
		}
		reg.addRecipes(TYPE, pages);
	}

	/** The items a kind's matchers name: ids, #tags, namespace:prefix*. */
	static List<ItemStack> insulators(Kind kind) {
		List<ItemStack> out = new ArrayList<>();
		for (String m : kind.insulators()) {
			if (m.startsWith("#")) {
				ResourceLocation rl = ResourceLocation.tryParse(m.substring(1));
				if (rl == null) continue;
				for (var h : Registry.ITEM.getTagOrEmpty(TagKey.create(Registry.ITEM_REGISTRY, rl))) add(out, h.value());
			} else {
				for (Item item : ForgeRegistries.ITEMS) {
					ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
					if (id != null && InsulationKinds.idMatches(id.toString(), m)) add(out, item);
				}
			}
		}
		return out;
	}

	private static void add(List<ItemStack> out, Item item) {
		for (ItemStack s : out) if (s.is(item)) return;
		out.add(new ItemStack(item));
	}

	static final class Category implements IRecipeCategory<Page> {

		private final IDrawable bg, slots, icon;

		Category(IDrawable bg, IDrawable slots, IDrawable icon) {
			this.bg = bg;
			this.slots = slots;
			this.icon = icon;
		}

		@Override
		public RecipeType<Page> getRecipeType() {
			return TYPE;
		}

		@Override
		public Component getTitle() {
			return Component.translatable("creativeatmosphere.jei.sewing");
		}

		@Override
		public IDrawable getBackground() {
			return bg;
		}

		@Override
		public IDrawable getIcon() {
			return icon;
		}

		@Override
		public void setRecipe(IRecipeLayoutBuilder b, Page page, IFocusGroup focuses) {
			// slot places of sewing_gui minus the drawn offset (30, 16)
			IRecipeSlotBuilder armor = b.addSlot(RecipeIngredientRole.INPUT, 13, 10).addItemStacks(page.armor());
			b.addSlot(RecipeIngredientRole.INPUT, 13, 37).addItemStacks(page.insulators());
			IRecipeSlotBuilder out = b.addSlot(RecipeIngredientRole.OUTPUT, 91, 23).addItemStacks(page.sewn());
			b.createFocusLink(armor, out);
		}

		@Override
		public void draw(Page page, IRecipeSlotsView view, PoseStack pose, double mouseX, double mouseY) {
			slots.draw(pose);
			var font = Minecraft.getInstance().font;
			Kind k = page.kind();
			String lv = String.format(java.util.Locale.ROOT, "%.2f", k.levels());
			String piece = String.format(java.util.Locale.ROOT, "%.2f", k.levels() / 4);
			List<Component> lines = new ArrayList<>();
			lines.add(Component.translatable("creativeatmosphere.jei.sewing.side." + k.side().name().toLowerCase(java.util.Locale.ROOT), lv, piece));
			ItemStack r = page.returned();
			lines.add(!k.returns().isEmpty() && !r.isEmpty()
					? Component.translatable("creativeatmosphere.jei.sewing.returns", r.getHoverName())
					: Component.translatable("creativeatmosphere.jei.sewing.split"));
			lines.add(Component.translatable("creativeatmosphere.jei.sewing.rules").withStyle(ChatFormatting.DARK_GRAY));
			int y = 54;
			for (Component c : lines) {
				for (var seq : font.split(c, WIDTH)) {
					font.draw(pose, seq, 0, y, 0xFF404040);
					y += 10;
				}
			}
		}
	}
}
