package com.SaintAlfonzo.creativeatmosphere.mixin;

import club.iananderson.seasonhud.impl.season.CurrentFertility;
import club.iananderson.seasonhud.impl.season.CurrentSeason;
import com.SaintAlfonzo.creativeatmosphere.seasons.SeasonTypes;
import net.minecraft.client.Minecraft;
import com.SaintAlfonzo.creativeatmosphere.CalendarConfig;
import com.SaintAlfonzo.creativeatmosphere.time.TimeSettings;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * SeasonHUD's season name reads "Arid" or "Frozen" in those biomes (lang desc.seasonhud.season.arid /
 * .frozen). The fertility warning, when SeasonHUD shows one in place of the name, still wins.
 * Icon, color and day count: {@link SeasonHudHelperMixin}. With {@code [time] hudTimeOfDay} the HUD line ends with
 * the time of day, "Mid Spring (Day 3/24) 7:30 pm" (feature_writeup/time.md 3.7, decision T6), where the sky has a
 * day at all.
 */
@Mixin(value = CurrentSeason.class, remap = false)
public class SeasonHudCurrentSeasonMixin {

	@Shadow(remap = false) @Final private Minecraft mc;
	@Shadow(remap = false) @Final private Player player;

	@Inject(method = {"getHudText", "getHudTextNoFormat", "journeymapText"}, at = @At("RETURN"), remap = false)
	private void creativeengineering$timeOfDay(CallbackInfoReturnable<MutableComponent> cir) {
		if (player == null || !TimeSettings.active() || !CalendarConfig.TIME.hudTimeOfDay.get() || player.level.dimensionType().hasFixedTime()) return;
		cir.getReturnValue().append(Component.literal(" " + TimeSettings.clock(player.level.getDayTime())));
	}

	@Inject(method = "getTranslation(Z)Lnet/minecraft/network/chat/Component;", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativeengineering$yearRoundName(boolean showSubSeason, CallbackInfoReturnable<Component> cir) {
		if (player == null || CurrentFertility.getInstance(mc).shouldOverwriteSeason()) return;
		if (SeasonTypes.fungalAt(player.level, player.getOnPos())) {
			cir.setReturnValue(Component.translatable("desc.seasonhud.season.fungal"));
			return;
		}
		SeasonTypes.Type type = SeasonTypes.yearRoundTypeAt(player.level, player.getOnPos());
		if (type != null) {
			cir.setReturnValue(Component.translatable(type == SeasonTypes.Type.ARID
					? "desc.seasonhud.season.arid" : "desc.seasonhud.season.frozen"));
		}
	}

	/**
	 * Fungal season icon (seasons #4): the icon argument of "desc.seasonhud.hud.icon" becomes the mushroom glyph of
	 * Creative Atmosphere's own font ({@link #FUNGAL_FONT}, char U+EA07 -> textures/season/fungal.png). A component
	 * argument keeps its own font under SeasonHUD's icon style.
	 */
	@ModifyArg(method = "getHudText", remap = false, require = 0,
			at = @At(value = "INVOKE", ordinal = 0, remap = false,
					target = "Lclub/iananderson/seasonhud/Common;translatedText(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"),
			index = 1)
	private Object[] creativeengineering$fungalIcon(Object[] args) {
		if (player == null || args.length != 1 || !SeasonTypes.fungalAt(player.level, player.getOnPos())) return args;
		return new Object[]{Component.literal(FUNGAL_ICON).withStyle(Style.EMPTY.withFont(FUNGAL_FONT))};
	}

	private static final String FUNGAL_ICON = "\uEA07";
	private static final ResourceLocation FUNGAL_FONT = new ResourceLocation("creativeatmosphere", "season_icons");
}
