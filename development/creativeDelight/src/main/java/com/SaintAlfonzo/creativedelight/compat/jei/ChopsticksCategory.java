// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.jei;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.mojang.blaze3d.vertex.PoseStack;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * "Chopsticks" (kitchen #42): every food of {@code #creativedelight:chopstick_foods} whose effects chopsticks lengthen, with
 * each effect's time without and with them. The bonus itself is Roll Delight's logic/Chopsticks; its factor is read from
 * that member's config by path, and the effects it skips (instant ones, Health Boost) are left out here too. A chopstick
 * food with no such effect gains nothing and gets no page.
 */
@ParametersAreNonnullByDefault
public class ChopsticksCategory implements IRecipeCategory<ChopsticksCategory.Display> {

	public static final RecipeType<Display> TYPE =
			new RecipeType<>(new ResourceLocation(CreativeDelight.MOD_ID, "chopsticks"), Display.class);
	static final ResourceLocation CHOPSTICKS = new ResourceLocation("roll_delight", "chopsticks");

	private static final TagKey<Item> FOODS = ItemTags.create(new ResourceLocation(CreativeDelight.MOD_ID, "chopstick_foods"));
	private static final int TEXT_COLOR = 0xFF404040;
	private static final int WIDTH = 176, LINE = 10, LINES = 4;
	/** Two rows for the sentence on top, which is wider than the page. */
	private static final int HOW_LINES = 2, TOP = 4 + HOW_LINES * LINE, HEIGHT = TOP + LINES * LINE;

	/** One food and its lengthened effects. */
	public record Display(ItemStack food, List<Component> lines) {
	}

	private final IDrawable background;
	private final IDrawable icon;
	private final IDrawableStatic slot;

	public ChopsticksCategory(IGuiHelper gui) {
		background = gui.createBlankDrawable(WIDTH, HEIGHT);
		icon = gui.createDrawableIngredient(VanillaTypes.ITEM_STACK, chopsticks());
		slot = gui.getSlotDrawable();
	}

	static ItemStack chopsticks() {
		Item item = ForgeRegistries.ITEMS.getValue(CHOPSTICKS);
		return new ItemStack(item == null || item == Items.AIR ? Items.STICK : item);
	}

	/** The member's {@code lengthenFactor}, or its default. */
	private static float factor() {
		ModConfig config = ConfigTracker.INSTANCE.fileMap().get("roll_delight-common.toml");
		CommentedConfig data = config == null ? null : config.getConfigData();
		return data != null && data.get("chopsticks.lengthenFactor") instanceof Number n ? n.floatValue() : 1.5F;
	}

	public static List<Display> collect() {
		List<Display> out = new ArrayList<>();
		float factor = factor();
		var tags = ForgeRegistries.ITEMS.tags();
		if (tags == null || factor <= 1 || !ForgeRegistries.ITEMS.containsKey(CHOPSTICKS)) return out;
		for (Item item : tags.getTag(FOODS)) {
			ItemStack stack = new ItemStack(item);
			FoodProperties food = stack.getFoodProperties(null);
			if (food == null) continue;
			List<Component> lines = new ArrayList<>();
			for (var chance : food.getEffects()) {
				MobEffectInstance effect = chance.getFirst();
				if (effect == null || effect.getEffect().isInstantenous() || effect.getEffect() == MobEffects.HEALTH_BOOST) continue;
				Component name = Component.translatable(effect.getDescriptionId());
				if (effect.getAmplifier() > 0) {
					name = Component.translatable("potion.withAmplifier", name, Component.translatable("potion.potency." + effect.getAmplifier()));
				}
				lines.add(Component.translatable("creativedelight.jei.chopsticks.effect", name,
						MobEffectUtil.formatDuration(effect, 1), MobEffectUtil.formatDuration(effect, factor)));
			}
			if (!lines.isEmpty()) out.add(new Display(stack, lines));
		}
		return out;
	}

	@Override
	public RecipeType<Display> getRecipeType() {
		return TYPE;
	}

	@Override
	public Component getTitle() {
		return Component.translatable("creativedelight.jei.chopsticks");
	}

	@Override
	public IDrawable getBackground() {
		return background;
	}

	@Override
	public IDrawable getIcon() {
		return icon;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, Display recipe, IFocusGroup focuses) {
		builder.addSlot(RecipeIngredientRole.CATALYST, 1, TOP).addItemStack(chopsticks()).setBackground(slot, -1, -1);
		builder.addSlot(RecipeIngredientRole.INPUT, 21, TOP).addItemStack(recipe.food()).setBackground(slot, -1, -1);
	}

	@Override
	public void draw(Display recipe, IRecipeSlotsView view, PoseStack pose, double mouseX, double mouseY) {
		var font = Minecraft.getInstance().font;
		var how = font.split(Component.translatable("creativedelight.jei.chopsticks.how"), WIDTH - 2);
		for (int i = 0; i < how.size() && i < HOW_LINES; i++) {
			font.draw(pose, how.get(i), 1, 1 + i * LINE, TEXT_COLOR);
		}
		for (int i = 0; i < recipe.lines().size() && i < LINES; i++) {
			font.draw(pose, recipe.lines().get(i), 44, TOP + i * LINE, TEXT_COLOR);
		}
	}
}
